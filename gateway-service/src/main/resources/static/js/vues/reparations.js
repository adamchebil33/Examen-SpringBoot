import * as api from '../api.js';
import { bouton, date, el, entete, etat, fenetre, infos, message, montant, pagination, tableau, vide } from '../dom.js';

let pageCourante = 0;

/** Liste des réparations à gauche, détail de la réparation choisie à droite. */
export async function afficherReparations(id, rafraichir) {
    const [page, fiche] = await Promise.all([api.reparations.page(pageCourante), id ? detail(id, rafraichir) : null]);
    const allerPage = numero => { pageCourante = numero; rafraichir(); };

    return el('div', {},
        entete('Réparations', bouton('Nouvelle réparation', () => nouvelleReparation(), 'principal')),
        el('div', { class: id ? 'deux-colonnes' : '' },
            el('section', { 'aria-label': 'Liste des réparations' },
                page.content.length === 0 ? vide('Aucune réparation pour le moment.') : el('div', { class: 'tickets' }, page.content.map(r => ticket(r, id, r.appareil?.nomClient ?? ''))),
                pagination(page, allerPage)),
            fiche));
}

const nomAppareil = appareil => appareil ? `${appareil.marque} ${appareil.modele}` : 'Appareil inconnu';

/** sousTitre : nom du client pour l'administrateur, date de dépôt pour le client. */
export function ticket(reparation, idActif, sousTitre) {
    return el('a', { class: 'ticket', href: '#/reparations/' + reparation.id, 'aria-current': reparation.id === idActif ? 'true' : null },
        el('span', { class: 'souche' }, el('small', {}, 'N°'), reparation.id),
        el('span', { class: 'ticket-corps' },
            el('strong', {}, nomAppareil(reparation.appareil)),
            el('span', {}, reparation.description),
            el('small', {}, sousTitre)),
        el('span', { class: 'ticket-fin' }, etat(reparation.etat),
            reparation.etat === 'TERMINEE' ? el('strong', {}, montant(reparation.coutTotal)) : null));
}

/** Ouvre le formulaire d'une nouvelle réparation, utilisé aussi par la page d'un appareil. */
export async function nouvelleReparation(appareilId) {
    try {
        const liste = appareilId ? [await api.appareils.parId(appareilId)] : (await api.appareils.page(0, 200)).content;
        fenetre({
            titre: 'Nouvelle réparation',
            libelle: 'Créer la réparation',
            champs: [
                {
                    nom: 'appareilId', libelle: 'Appareil', type: 'select',
                    options: liste.map(a => [a.id, `${nomAppareil(a)} (${a.nomClient})`])
                },
                { nom: 'description', libelle: 'Panne constatée', maxlength: 255 }
            ],
            async valider({ appareilId, description }) {
                const reparation = await api.reparations.ajouter(Number(appareilId), description);
                message(`Réparation n° ${reparation.id} créée.`);
                location.hash = '#/reparations/' + reparation.id;
            }
        });
    } catch (e) {
        message(e.message, true);
    }
}

// ---------- détail d'une réparation ----------

async function detail(id, rafraichir) {
    const [reparation, lignes] = await Promise.all([api.reparations.parId(id), api.reparations.lignes(id)]);
    const terminee = reparation.etat === 'TERMINEE';

    return ficheReparation(reparation, lignes, {
        appareil: el('a', { href: '#/appareils/' + reparation.appareilId }, nomAppareil(reparation.appareil)),
        client: reparation.appareil?.nomClient ?? '',
        suite: terminee ? await zoneNotification(reparation) : el('div', { class: 'actions' },
            bouton('Ajouter une pièce', () => ajouterPiece(id, rafraichir)),
            bouton('Terminer la réparation', () => terminer(id, totalPieces(lignes), rafraichir), 'principal'))
    });
}

const totalPieces = lignes => lignes.reduce((total, l) => total + l.prixUnitaire * l.quantite, 0);

/** Fiche utilisée aussi par l'espace client, sans le nom du client ni les actions. */
export function ficheReparation(reparation, lignes, { appareil, client, suite } = {}) {
    const id = reparation.id;
    const terminee = reparation.etat === 'TERMINEE';

    const totaux = [['Pièces', montant(totalPieces(lignes))]];
    if (terminee)
        totaux.push(["Main d'œuvre", montant(reparation.coutTotal - totalPieces(lignes))], ['Total', montant(reparation.coutTotal)]);

    return el('article', { class: 'fiche', 'aria-label': `Réparation n° ${id}` },
        el('header', {}, el('h2', {}, `Réparation n° ${id}`), etat(reparation.etat)),
        el('p', { class: 'panne' }, reparation.description),
        infos([
            ['Appareil', appareil ?? nomAppareil(reparation.appareil)],
            ['N° de série', reparation.appareil?.numeroSerie ?? ''],
            ...(client ? [['Client', client]] : []),
            ['Déposé le', date(reparation.dateDepot)],
            ...(terminee ? [['Terminée le', date(reparation.dateFin)]] : [])
        ]),
        el('h3', {}, 'Pièces utilisées'),
        lignes.length === 0 ? el('p', { class: 'discret' }, 'Aucune pièce utilisée.') : tableau([
            ['Pièce', l => l.nomPiece],
            ['Prix', l => montant(l.prixUnitaire), 'nombre'],
            ['Qté', l => l.quantite, 'nombre'],
            ['Sous-total', l => montant(l.prixUnitaire * l.quantite), 'nombre']
        ], lignes),
        el('dl', { class: 'totaux' }, totaux.map(([nom, valeur]) => el('div', {}, el('dt', {}, nom), el('dd', {}, valeur)))),
        suite);
}

async function ajouterPiece(id, rafraichir) {
    try {
        const pieces = await api.pieces.liste();
        fenetre({
            titre: 'Ajouter une pièce',
            libelle: 'Ajouter la pièce',
            champs: [
                {
                    nom: 'pieceId', libelle: 'Pièce', type: 'select',
                    options: pieces.map(p => [p.id, `${p.nom}, ${montant(p.prix)} (${p.quantiteStock} en stock)`, p.quantiteStock === 0])
                },
                { nom: 'quantite', libelle: 'Quantité', type: 'number', min: 1, value: 1, aide: 'Elle sera retirée du stock.' }
            ],
            async valider({ pieceId, quantite }) {
                const ligne = await api.reparations.ajouterPiece(id, pieceId, quantite);
                message(`${ligne.nomPiece} ajoutée à la réparation.`);
                rafraichir();
            }
        });
    } catch (e) {
        message(e.message, true);
    }
}

function terminer(id, totalPieces, rafraichir) {
    fenetre({
        titre: `Terminer la réparation n° ${id}`,
        libelle: 'Terminer la réparation',
        champs: [{
            nom: 'mainOeuvre', libelle: "Main d'œuvre (DT)", type: 'number', min: 0, step: 'any',
            aide: `S'ajoute aux pièces : ${montant(totalPieces)}. Le client sera notifié.`
        }],
        async valider({ mainOeuvre }) {
            await api.reparations.terminer(id, mainOeuvre);
            message(`Réparation n° ${id} terminée.`);
            // l'envoi est asynchrone : on laisse un court délai à notification-service
            setTimeout(rafraichir, 700);
        }
    });
}

// notification créée par notification-service à la réception du message RabbitMQ
async function zoneNotification(reparation) {
    const contenu = el('div', {});
    async function charger() {
        try {
            const liste = await api.notifications.parClient(reparation.appareil.clientId);
            const notification = liste.find(n => n.reparationId === reparation.id);
            contenu.replaceChildren(notification
                ? el('p', { class: 'notification' }, notification.message)
                : el('p', { class: 'discret' }, 'Aucune notification reçue pour cette réparation.', bouton('Actualiser', charger, 'lien')));
        } catch {
            contenu.replaceChildren(el('p', { class: 'discret' },
                'notification-service est indisponible. Démarrez-le, puis actualisez.', bouton('Actualiser', charger, 'lien')));
        }
    }
    await charger();
    return el('section', {}, el('h3', {}, 'Notification du client'), contenu);
}
