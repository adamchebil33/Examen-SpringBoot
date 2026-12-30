// Pages d'un client (rôle USER) : il voit seulement ses réparations, ses appareils et ses notifications.
import * as api from '../api.js';
import { bouton, date, el, entete, tableau, vide } from '../dom.js';
import { ficheReparation, ticket } from './reparations.js';
import { listeNotifications } from './notifications.js';

// l'atelier enregistre le client avec son email : c'est lui qui relie le compte à ses appareils
const aucunAppareil = () => vide(`Aucun appareil n'est enregistré avec l'email ${api.utilisateur()?.email}. `
    + "Si vous avez déposé un appareil, vérifiez avec l'atelier l'email qu'il a noté.");

/** Réparations du client à gauche, détail de la réparation choisie à droite. */
export async function afficherMesReparations(id, rafraichir) {
    const reparations = await api.espaceClient.reparations();
    const choisie = reparations.find(r => r.id === id);
    let fiche = null;
    if (choisie) fiche = ficheReparation(choisie, await api.espaceClient.lignes(id));
    else if (id) fiche = vide("Cette réparation n'existe pas.", el('a', { href: '#/reparations' }, 'Voir mes réparations'));

    return el('div', {},
        entete('Mes réparations', bouton('Actualiser', rafraichir)),
        reparations.length === 0 && !id ? await aucuneReparation() : el('div', { class: id ? 'deux-colonnes' : '' },
            el('section', { 'aria-label': 'Liste de mes réparations' },
                el('div', { class: 'tickets' }, reparations.map(r => ticket(r, id, 'Déposé le ' + date(r.dateDepot))))),
            fiche));
}

async function aucuneReparation() {
    const appareils = await api.espaceClient.appareils();
    return appareils.length === 0 ? aucunAppareil() : vide('Aucune réparation pour vos appareils.');
}

export async function afficherMesAppareils() {
    const appareils = await api.espaceClient.appareils();
    return el('div', {},
        entete('Mes appareils'),
        appareils.length === 0 ? aucunAppareil() : tableau([
            ['Appareil', a => `${a.marque} ${a.modele}`],
            ['Type', a => a.type],
            ['N° de série', a => a.numeroSerie],
            ['Accessoires déposés', a => a.accessoires.length ? a.accessoires.join(', ') : 'Aucun']
        ], appareils));
}

export async function afficherMesNotifications(id, rafraichir) {
    return listeNotifications({
        titre: 'Mes notifications',
        liste: await api.espaceClient.notifications(),
        texteVide: "Aucune notification. Vous en recevrez une quand la réparation d'un de vos appareils sera terminée.",
        marquerLue: api.espaceClient.marquerLue,
        rafraichir
    });
}
