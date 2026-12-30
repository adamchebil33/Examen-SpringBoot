import * as api from '../api.js';
import { bouton, date, el, entete, etat, fenetre, infos, message, montant, pagination, tableau, vide } from '../dom.js';
import { nouvelleReparation } from './reparations.js';

let pageCourante = 0;
let accessoireChoisi = '';

const listeAccessoires = a => a.accessoires.length ? a.accessoires.join(', ') : 'Aucun';

export async function afficherAppareils(id, rafraichir) {
    if (id) return detail(id, rafraichir);

    const accessoires = await api.accessoires.liste();
    // le filtre par accessoire retourne une liste simple, sans pagination
    const page = accessoireChoisi
        ? { content: await api.appareils.parAccessoire(accessoireChoisi), totalPages: 1 }
        : await api.appareils.page(pageCourante);

    const filtre = el('select', { onchange: e => { accessoireChoisi = e.target.value; rafraichir(); } },
        el('option', { value: '' }, 'Tous les appareils'),
        accessoires.map(a => el('option', { value: a.nom, selected: a.nom === accessoireChoisi }, 'Déposés avec : ' + a.nom)));

    return el('div', {},
        entete('Appareils', api.estAdmin() ? [
            bouton('Nouvel accessoire', () => nouvelAccessoire(rafraichir)),
            bouton('Nouvel appareil', () => nouvelAppareil(rafraichir), 'principal')] : null),
        el('label', { class: 'filtre' }, el('span', {}, 'Afficher'), filtre),
        page.content.length === 0 ? vide('Aucun appareil à afficher.') : tableau([
            ['Appareil', a => el('a', { href: '#/appareils/' + a.id }, `${a.marque} ${a.modele}`)],
            ['Type', a => a.type],
            ['N° de série', a => a.numeroSerie],
            ['Client', a => a.nomClient],
            ['Accessoires', listeAccessoires]
        ], page.content),
        pagination(page, numero => { pageCourante = numero; rafraichir(); }));
}

async function detail(id, rafraichir) {
    const appareil = await api.appareils.parId(id);
    if (!appareil) return vide("Cet appareil n'existe pas.", el('a', { href: '#/appareils' }, 'Voir les appareils'));
    const historique = await api.reparations.parAppareil(id);

    return el('div', {},
        el('a', { class: 'retour', href: '#/appareils' }, 'Tous les appareils'),
        entete(`${appareil.marque} ${appareil.modele}`, api.estAdmin() ? [
            bouton('Ajouter un accessoire', () => ajouterAccessoire(id, rafraichir)),
            bouton('Nouvelle réparation', () => nouvelleReparation(id), 'principal')] : null),
        infos([
            ['Type', appareil.type],
            ['N° de série', appareil.numeroSerie],
            ['Client', el('a', { href: '#/clients/' + appareil.clientId }, appareil.nomClient)],
            ['Accessoires', listeAccessoires(appareil)]
        ]),
        el('h2', {}, 'Historique des réparations'),
        historique.length === 0 ? vide('Cet appareil n’a jamais été réparé.') : tableau([
            ['N°', r => el('a', { href: '#/reparations/' + r.id }, r.id)],
            ['Panne', r => r.description],
            ['Déposé le', r => date(r.dateDepot)],
            ['État', r => etat(r.etat)],
            ['Coût', r => r.etat === 'TERMINEE' ? montant(r.coutTotal) : '', 'nombre']
        ], historique));
}

/** Ouvre le formulaire d'un nouvel appareil, utilisé aussi par la page d'un client. */
export async function nouvelAppareil(rafraichir, client) {
    try {
        const clients = client ? [client] : await api.clients.liste();
        fenetre({
            titre: 'Nouvel appareil',
            libelle: "Ajouter l'appareil",
            champs: [
                { nom: 'clientId', libelle: 'Client', type: 'select', options: clients.map(c => [c.id, `${c.nom} ${c.prenom}`]) },
                { nom: 'type', libelle: 'Type', placeholder: 'Smartphone', maxlength: 50 },
                { nom: 'marque', libelle: 'Marque' },
                { nom: 'modele', libelle: 'Modèle' },
                { nom: 'numeroSerie', libelle: 'N° de série' }
            ],
            async valider(valeurs) {
                await api.appareils.ajouter({ ...valeurs, clientId: Number(valeurs.clientId) });
                message('Appareil ajouté.');
                rafraichir();
            }
        });
    } catch (e) {
        message(e.message, true);
    }
}

function nouvelAccessoire(rafraichir) {
    fenetre({
        titre: 'Nouvel accessoire',
        libelle: "Ajouter l'accessoire",
        champs: [{ nom: 'nom', libelle: 'Nom', placeholder: 'Câble' }],
        async valider({ nom }) {
            await api.accessoires.ajouter(nom);
            message('Accessoire ajouté.');
            rafraichir();
        }
    });
}

async function ajouterAccessoire(id, rafraichir) {
    try {
        const accessoires = await api.accessoires.liste();
        fenetre({
            titre: 'Ajouter un accessoire',
            libelle: "Ajouter l'accessoire",
            champs: [{ nom: 'accessoireId', libelle: "Déposé avec l'appareil", type: 'select', options: accessoires.map(a => [a.id, a.nom]) }],
            async valider({ accessoireId }) {
                await api.appareils.ajouterAccessoire(id, accessoireId);
                message('Accessoire ajouté.');
                rafraichir();
            }
        });
    } catch (e) {
        message(e.message, true);
    }
}
