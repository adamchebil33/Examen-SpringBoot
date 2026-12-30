import * as api from '../api.js';
import { bouton, date, el, entete, message, vide } from '../dom.js';

export async function afficherNotifications(id, rafraichir) {
    return listeNotifications({
        titre: 'Notifications',
        liste: (await api.notifications.liste()).reverse(), // les plus récentes en premier
        texteVide: 'Aucune notification. Elles sont créées quand une réparation est terminée.',
        marquerLue: api.notifications.marquerLue,
        rafraichir
    });
}

/** Liste utilisée par la page de l'administrateur et par celle du client. */
export function listeNotifications({ titre, liste, texteVide, marquerLue, rafraichir }) {
    async function marquer(notification) {
        try {
            await marquerLue(notification.id);
            rafraichir();
        } catch (e) {
            message(e.message, true);
        }
    }

    return el('div', {},
        entete(titre, bouton('Actualiser', rafraichir)),
        liste.length === 0
            ? vide(texteVide)
            : el('ul', { class: 'notifications' }, liste.map(n => el('li', { class: n.lue ? 'lue' : '' },
                el('div', {},
                    el('p', {}, n.message),
                    el('small', {}, date(n.dateNotification) + ' · ', el('a', { href: '#/reparations/' + n.reparationId }, `Réparation n° ${n.reparationId}`))),
                n.lue ? el('small', {}, 'Lue') : bouton('Marquer comme lue', () => marquer(n))))));
}
