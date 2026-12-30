package com.app.notification.service;

import com.app.notification.entities.Notification;
import com.app.notification.event.ReparationEvent;
import com.app.notification.repository.NotificationRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ServiceNotification implements IServiceNotification {

    private final NotificationRepository notificationRepository;

    // crée la notification du client à partir du message reçu de RabbitMQ
    @Override
    public Notification addNotification(ReparationEvent event) {
        Notification notification = new Notification();
        notification.setReparationId(event.getReparationId());
        notification.setClientId(event.getClientId());
        notification.setEmailClient(event.getEmailClient());
        notification.setMessage("Bonjour " + event.getNomClient()
                + ", la réparation de votre appareil " + event.getAppareil()
                + " est terminée. Montant à payer : " + event.getCoutTotal() + " DT.");
        notification.setDateNotification(LocalDateTime.now());
        notification.setLue(false);
        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    @Override
    public List<Notification> getNotificationsByClient(int clientId) {
        return notificationRepository.findAllByClientIdOrderByIdDesc(clientId);
    }

    @Override
    public List<Notification> getNotificationsByEmailClient(String email) {
        return notificationRepository.findAllByEmailClientOrderByIdDesc(email);
    }

    // retourne null si la notification n'existe pas
    @Override
    public Notification marquerLue(int id) {
        Optional<Notification> notification = notificationRepository.findById(id);
        if (notification.isEmpty())
            return null;
        notification.get().setLue(true);
        return notificationRepository.save(notification.get());
    }

    // retourne null si la notification n'existe pas ou n'appartient pas au client connecté
    @Override
    public Notification marquerMaNotificationLue(int id, String email) {
        for (Notification notification : getNotificationsByEmailClient(email))
            if (notification.getId() == id)
                return marquerLue(id);
        return null;
    }
}
