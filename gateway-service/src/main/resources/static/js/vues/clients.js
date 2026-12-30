import * as api from '../api.js';
import { bouton, champ, el, entete, fenetre, infos, message, tableau, vide } from '../dom.js';
import { nouvelAppareil } from './appareils.js';

export async function afficherClients(id, rafraichir) {
    if (id) return detail(id, rafraichir);

    const clients = await api.clients.liste();
    return el('div', {},
        entete('Clients', api.estAdmin() ? bouton('Nouveau client', () => nouveauClient(rafraichir), 'principal') : null),
        recherche(),
        clients.length === 0 ? vide('Aucun client pour le moment.') : tableau([
            ['Client', c => el('a', { href: '#/clients/' + c.id }, `${c.nom} ${c.prenom}`)],
            ['Téléphone', c => c.tel],
            ['Email', c => c.email]
        ], clients));
}

// recherche par numéro de téléphone exact
function recherche() {
    return el('form', {
        class: 'filtre',
        async onsubmit(evenement) {
            evenement.preventDefault();
            try {
                const client = await api.clients.parTel(evenement.target.tel.value.trim());
                location.hash = '#/clients/' + client.id;
            } catch (e) {
                message(e.message, true);
            }
        }
    }, champ({ nom: 'tel', libelle: 'Numéro de téléphone', type: 'tel' }), el('button', { class: 'bouton' }, 'Rechercher'));
}

async function detail(id, rafraichir) {
    const [client, appareils] = await Promise.all([api.clients.parId(id), api.appareils.parClient(id)]);
    return el('div', {},
        el('a', { class: 'retour', href: '#/clients' }, 'Tous les clients'),
        entete(`${client.nom} ${client.prenom}`, api.estAdmin() ? bouton('Nouvel appareil', () => nouvelAppareil(rafraichir, client), 'principal') : null),
        infos([['Téléphone', client.tel], ['Email', client.email]]),
        el('h2', {}, 'Appareils déposés'),
        appareils.length === 0 ? vide("Ce client n'a pas encore déposé d'appareil.") : tableau([
            ['Appareil', a => el('a', { href: '#/appareils/' + a.id }, `${a.marque} ${a.modele}`)],
            ['Type', a => a.type],
            ['N° de série', a => a.numeroSerie],
            ['Accessoires', a => a.accessoires.length ? a.accessoires.join(', ') : 'Aucun']
        ], appareils));
}

function nouveauClient(rafraichir) {
    fenetre({
        titre: 'Nouveau client',
        libelle: 'Ajouter le client',
        champs: [
            { nom: 'nom', libelle: 'Nom' },
            { nom: 'prenom', libelle: 'Prénom' },
            { nom: 'tel', libelle: 'Téléphone', type: 'tel', maxlength: 20 },
            { nom: 'email', libelle: 'Email', type: 'email' }
        ],
        async valider(valeurs) {
            await api.clients.ajouter(valeurs);
            message('Client ajouté.');
            rafraichir();
        }
    });
}
