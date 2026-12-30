// Point de départ : affiche la connexion ou l'application, et choisit la page selon l'adresse (#/reparations/3).
import * as api from './api.js';
import { bouton, el, message, vide } from './dom.js';
import { afficherConnexion } from './vues/connexion.js';
import { afficherReparations } from './vues/reparations.js';
import { afficherAppareils } from './vues/appareils.js';
import { afficherClients } from './vues/clients.js';
import { afficherPieces } from './vues/pieces.js';
import { afficherNotifications } from './vues/notifications.js';
import { afficherUtilisateurs } from './vues/utilisateurs.js';
import { afficherMesAppareils, afficherMesNotifications, afficherMesReparations } from './vues/espaceClient.js';

// chaque rôle a ses pages ; la vraie protection est faite dans les microservices (@PreAuthorize et email du JWT)
const PAGES_ADMIN = {
    reparations: ['Réparations', afficherReparations],
    appareils: ['Appareils', afficherAppareils],
    clients: ['Clients', afficherClients],
    pieces: ['Pièces', afficherPieces],
    notifications: ['Notifications', afficherNotifications],
    utilisateurs: ['Utilisateurs', afficherUtilisateurs]
};

const PAGES_CLIENT = {
    reparations: ['Mes réparations', afficherMesReparations],
    appareils: ['Mes appareils', afficherMesAppareils],
    notifications: ['Mes notifications', afficherMesNotifications]
};

const application = document.getElementById('application');
let numeroAffichage = 0;

function lireAdresse(pages) {
    const [page, id] = location.hash.replace('#/', '').split('/');
    return { page: pages[page] ? page : 'reparations', id: id ? Number(id) : null };
}

async function afficher() {
    const numero = ++numeroAffichage;
    const utilisateur = api.utilisateur();
    if (!utilisateur) {
        application.replaceChildren(afficherConnexion(afficher));
        document.title = 'Connexion | Atelier de réparation';
        return;
    }

    const pages = utilisateur.admin ? PAGES_ADMIN : PAGES_CLIENT;
    const { page, id } = lireAdresse(pages);
    let contenu;
    try {
        contenu = await pages[page][1](id, afficher);
    } catch (e) {
        if (e.statut === 401) return; // déjà traité par session-expiree
        contenu = vide(e.message, bouton('Réessayer', afficher));
    }
    // l'utilisateur a changé de page pendant le chargement : on ignore ce résultat
    if (numero !== numeroAffichage) return;

    const compteur = el('span', { class: 'compteur', hidden: true });
    application.replaceChildren(barre(utilisateur, pages, page, compteur), el('main', {}, contenu));
    // sur un petit écran, le menu défile : l'onglet actif doit rester visible
    application.querySelector('[aria-current=page]').scrollIntoView({ block: 'nearest', inline: 'center' });
    document.title = pages[page][0] + ' | Atelier de réparation';
    compterNonLues(compteur, utilisateur.admin);
}

function barre(utilisateur, pages, pageActive, compteur) {
    const liens = Object.entries(pages)
        .map(([page, [titre]]) => el('a', { href: '#/' + page, 'aria-current': page === pageActive ? 'page' : null },
            titre, page === 'notifications' ? compteur : null));
    return el('header', { class: 'barre' },
        el('div', { class: 'barre-haut' },
            el('a', { class: 'marque', href: '#/reparations' }, 'Atelier de réparation'),
            el('div', { class: 'session' },
                el('span', {}, el('strong', {}, utilisateur.nom), utilisateur.admin ? ' · administrateur' : ' · client'),
                bouton('Se déconnecter', () => { api.deconnecter(); afficher(); }, 'discret'))),
        el('nav', { 'aria-label': 'Navigation principale' }, liens));
}

// nombre de notifications non lues, affiché dans le menu
async function compterNonLues(compteur, admin) {
    try {
        const nombre = (admin ? await api.notifications.liste() : await api.espaceClient.notifications()).filter(n => !n.lue).length;
        compteur.textContent = nombre;
        compteur.hidden = nombre === 0;
    } catch {
        // notification-service arrêté : le reste de l'application continue à fonctionner
    }
}

window.addEventListener('hashchange', afficher);
window.addEventListener('session-expiree', () => {
    message('Votre session a expiré. Reconnectez-vous.', true);
    document.querySelectorAll('dialog').forEach(d => d.close());
    afficher();
});
afficher();
