package com.app.reparation.service;

import com.app.reparation.clients.AppareilRestClient;
import com.app.reparation.clients.PieceRestClient;
import com.app.reparation.config.RabbitConfig;
import com.app.reparation.entities.LignePiece;
import com.app.reparation.entities.Reparation;
import com.app.reparation.event.ReparationEvent;
import com.app.reparation.model.Appareil;
import com.app.reparation.model.Piece;
import com.app.reparation.repository.LignePieceRepository;
import com.app.reparation.repository.ReparationRepository;
import lombok.AllArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Logique métier des réparations.
 * Le token reçu par le contrôleur est transmis aux microservices appelés avec OpenFeign.
 */
@Service
@AllArgsConstructor
public class ServiceReparation implements IServiceReparation {

    private final ReparationRepository reparationRepository;
    private final LignePieceRepository lignePieceRepository;
    private final AppareilRestClient appareilRestClient;
    private final PieceRestClient pieceRestClient;
    private final RabbitTemplate rabbitTemplate;

    // retourne null si l'appareil n'existe pas dans appareil-service
    @Override
    public Reparation addReparation(Reparation reparation, String token) {
        // appel synchrone vers appareil-service
        Appareil appareil = appareilRestClient.getAppareilById(token, reparation.getAppareilId());
        if (appareil == null)
            return null;

        // une nouvelle réparation est toujours en cours, quelles que soient les valeurs reçues
        reparation.setId(0);
        reparation.setEtat("EN_COURS");
        reparation.setDateDepot(LocalDateTime.now());
        reparation.setDateFin(null);
        reparation.setCoutTotal(0);
        Reparation nouvelle = reparationRepository.save(reparation);
        nouvelle.setAppareil(appareil);
        return nouvelle;
    }

    // la pagination limite aussi le nombre d'appels vers appareil-service
    @Override
    public Page<Reparation> getAllReparations(int page, int size, String token) {
        Page<Reparation> reparations = reparationRepository.findAll(PageRequest.of(page, size, Sort.by("id").ascending()));
        reparations.forEach(r -> chargerAppareil(r, token));
        return reparations;
    }

    @Override
    public Reparation getReparationById(int id, String token) {
        Optional<Reparation> reparation = reparationRepository.findById(id);
        if (reparation.isEmpty())
            return null;
        chargerAppareil(reparation.get(), token);
        return reparation.get();
    }

    @Override
    public List<Reparation> getReparationsByAppareil(int appareilId) {
        return reparationRepository.findAllByAppareilId(appareilId);
    }

    /**
     * Le stock est diminué dans piece-service avant d'enregistrer la ligne.
     * Retourne null si la réparation n'existe pas ou est terminée, ou si piece-service refuse
     * la sortie (pièce inexistante, quantité invalide ou stock insuffisant).
     */
    @Override
    public LignePiece addPieceToReparation(int reparationId, int pieceId, int quantite, String token) {
        // on vérifie la réparation en premier pour ne pas diminuer le stock inutilement
        Optional<Reparation> reparation = reparationRepository.findById(reparationId);
        if (reparation.isEmpty() || reparation.get().getEtat().equals("TERMINEE"))
            return null;

        // appel synchrone vers piece-service
        Piece piece = pieceRestClient.retirerStock(token, pieceId, quantite);
        if (piece == null)
            return null;

        LignePiece ligne = new LignePiece();
        ligne.setPieceId(piece.getId());
        ligne.setNomPiece(piece.getNom());
        ligne.setPrixUnitaire(piece.getPrix());
        ligne.setQuantite(quantite);
        ligne.setReparation(reparation.get());
        return lignePieceRepository.save(ligne);
    }

    @Override
    public List<LignePiece> getLignes(int reparationId) {
        return lignePieceRepository.findAllByReparationId(reparationId);
    }

    /**
     * Termine la réparation puis envoie un message à notification-service à travers RabbitMQ.
     * Si l'envoi échoue (RabbitMQ arrêté), la transaction est annulée : la réparation reste en cours
     * et on peut réessayer, le client ne rate donc pas sa notification.
     * Retourne null si la réparation n'existe pas ou est déjà terminée, ou si la main d'oeuvre est négative.
     */
    @Override
    @Transactional
    public Reparation terminerReparation(int reparationId, double mainOeuvre, String token) {
        Optional<Reparation> reparation = reparationRepository.findById(reparationId);
        if (reparation.isEmpty() || reparation.get().getEtat().equals("TERMINEE") || mainOeuvre < 0)
            return null;

        // appel synchrone : le message doit contenir le client et l'appareil
        Appareil appareil = appareilRestClient.getAppareilById(token, reparation.get().getAppareilId());

        // coût total = main d'oeuvre + prix des pièces utilisées
        double total = mainOeuvre;
        for (LignePiece ligne : lignePieceRepository.findAllByReparationId(reparationId))
            total += ligne.getPrixUnitaire() * ligne.getQuantite();

        reparation.get().setCoutTotal(total);
        reparation.get().setEtat("TERMINEE");
        reparation.get().setDateFin(LocalDateTime.now());
        Reparation terminee = reparationRepository.save(reparation.get());
        terminee.setAppareil(appareil);

        // envoi asynchrone : on n'attend pas que notification-service traite le message
        ReparationEvent event = new ReparationEvent(terminee.getId(),
                appareil.getClientId(),
                appareil.getNomClient(),
                appareil.getEmailClient(),
                appareil.getMarque() + " " + appareil.getModele(),
                terminee.getCoutTotal(),
                terminee.getDateFin());
        rabbitTemplate.convertAndSend(
                RabbitConfig.REPARATIONS_EXCHANGE,
                RabbitConfig.ROUTING_KEY_REPARATION_TERMINEE,
                event);
        return terminee;
    }

    // réparations du client connecté : un seul appel vers appareil-service pour tous ses appareils
    @Override
    public List<Reparation> getMesReparations(String token) {
        List<Appareil> appareils = appareilRestClient.getMesAppareils(token);
        List<Integer> ids = appareils.stream().map(Appareil::getId).toList();
        List<Reparation> reparations = reparationRepository.findAllByAppareilIdInOrderByIdDesc(ids);
        for (Reparation reparation : reparations)
            for (Appareil appareil : appareils)
                if (appareil.getId() == reparation.getAppareilId())
                    reparation.setAppareil(appareil);
        return reparations;
    }

    // retourne null si la réparation n'existe pas ou n'appartient pas au client connecté
    @Override
    public List<LignePiece> getMesLignes(int reparationId, String token) {
        for (Reparation reparation : getMesReparations(token))
            if (reparation.getId() == reparationId)
                return lignePieceRepository.findAllByReparationId(reparationId);
        return null;
    }

    // récupère le détail de l'appareil depuis appareil-service
    private void chargerAppareil(Reparation reparation, String token) {
        reparation.setAppareil(appareilRestClient.getAppareilById(token, reparation.getAppareilId()));
    }
}
