import * as api from '../api.js';
import { bouton, date, el, entete, message, vide } from '../dom.js';

export async function afficherNotifications(id, rafraichir) {
    const liste = (await api.notifications.liste()).reverse(); // les plus récentes en premier

    async function marquerLue(notification) {
        try {
            await api.notifications.marquerLue(notification.id);
            rafraichir();
        } catch (e) {
            message(e.message, true);
        }
    }

    return el('div', {},
        entete('Notifications', bouton('Actualiser', rafraichir)),
        liste.length === 0
            ? vide('Aucune notification. Elles sont créées quand une réparation est terminée.')
            : el('ul', { class: 'notifications' }, liste.map(n => el('li', { class: n.lue ? 'lue' : '' },
                el('div', {},
                    el('p', {}, n.message),
                    el('small', {}, date(n.dateNotification) + ' · ', el('a', { href: '#/reparations/' + n.reparationId }, `Réparation n° ${n.reparationId}`))),
                n.lue ? el('small', {}, 'Lue') : api.estAdmin() ? bouton('Marquer comme lue', () => marquerLue(n)) : null))));
}
