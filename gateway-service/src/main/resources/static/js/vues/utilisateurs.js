import * as api from '../api.js';
import { el, entete, formulaire, message } from '../dom.js';

/** Gestion des rôles, réservée à ADMIN. */
export async function afficherUtilisateurs() {
    return el('div', {},
        entete('Utilisateurs'),
        el('div', { class: 'blocs' },
            el('section', { class: 'bloc' }, el('h2', {}, 'Donner un rôle'),
                formulaire({
                    libelle: 'Donner le rôle',
                    champs: [
                        { nom: 'username', libelle: "Nom d'utilisateur" },
                        { nom: 'role', libelle: 'Rôle', value: 'ADMIN', aide: 'ADMIN peut ajouter et modifier, USER voit seulement ses propres réparations. Pris en compte à la prochaine connexion.' }
                    ],
                    valider: async ({ username, role }) => message(await api.donnerRole(username, role))
                })),
            el('section', { class: 'bloc' }, el('h2', {}, 'Créer un rôle'),
                formulaire({
                    libelle: 'Créer le rôle',
                    champs: [{ nom: 'role', libelle: 'Nom du rôle' }],
                    async valider({ role }) {
                        await api.creerRole(role);
                        message(`Rôle ${role} créé.`);
                    }
                }))));
}
