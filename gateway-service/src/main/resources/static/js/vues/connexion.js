import * as api from '../api.js';
import { bouton, el, formulaire, message } from '../dom.js';

/** Page de connexion et d'inscription. reussite est appelée quand l'utilisateur est connecté. */
export function afficherConnexion(reussite) {
    const zone = el('div', { class: 'talon-contenu' });

    function connexion() {
        zone.replaceChildren(
            el('h1', {}, 'Connexion'),
            formulaire({
                libelle: 'Se connecter',
                champs: [
                    { nom: 'username', libelle: "Nom d'utilisateur", autocomplete: 'username', autofocus: true },
                    { nom: 'password', libelle: 'Mot de passe', type: 'password', autocomplete: 'current-password' }
                ],
                async valider({ username, password }) {
                    await api.connecter(username, password);
                    reussite();
                }
            }),
            el('p', { class: 'autre-choix' }, 'Pas encore de compte ?', bouton('Créer un compte', inscription, 'lien')));
    }

    function inscription() {
        zone.replaceChildren(
            el('h1', {}, 'Créer un compte'),
            formulaire({
                libelle: 'Créer le compte',
                champs: [
                    { nom: 'username', libelle: "Nom d'utilisateur", autocomplete: 'username', autofocus: true },
                    { nom: 'email', libelle: 'Email', type: 'email', autocomplete: 'email', aide: "L'email donné à l'atelier, pour retrouver vos appareils." },
                    { nom: 'password', libelle: 'Mot de passe', type: 'password', autocomplete: 'new-password' }
                ],
                async valider(valeurs) {
                    await api.inscrire(valeurs);
                    await api.connecter(valeurs.username, valeurs.password);
                    message('Compte créé. Vous pouvez suivre vos réparations.');
                    reussite();
                }
            }),
            el('p', { class: 'autre-choix' }, 'Déjà inscrit ?', bouton('Se connecter', connexion, 'lien')));
    }

    connexion();
    return el('main', { class: 'connexion' }, el('div', { class: 'talon' },
        el('p', { class: 'talon-titre' }, 'Atelier de réparation'), zone));
}
