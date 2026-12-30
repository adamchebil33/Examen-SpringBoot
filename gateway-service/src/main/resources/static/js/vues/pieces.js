import * as api from '../api.js';
import { bouton, date, el, entete, fenetre, infos, message, montant, tableau, vide } from '../dom.js';

const STOCK_FAIBLE = 2;

const stock = p => p.quantiteStock <= STOCK_FAIBLE
    ? el('span', { class: 'stock-faible' }, p.quantiteStock === 0 ? 'Épuisé' : `${p.quantiteStock} (faible)`)
    : String(p.quantiteStock);

export async function afficherPieces(id, rafraichir) {
    if (id) return detail(id, rafraichir);

    const pieces = await api.pieces.liste();
    return el('div', {},
        entete('Pièces de rechange', api.estAdmin() ? bouton('Nouvelle pièce', () => nouvellePiece(rafraichir), 'principal') : null),
        pieces.length === 0 ? vide('Aucune pièce pour le moment.') : tableau([
            ['Pièce', p => el('a', { href: '#/pieces/' + p.id }, p.nom)],
            ['Référence', p => p.reference],
            ['Prix', p => montant(p.prix), 'nombre'],
            ['Stock', stock, 'nombre']
        ], pieces));
}

async function detail(id, rafraichir) {
    const [piece, mouvements] = await Promise.all([api.pieces.parId(id), api.pieces.mouvements(id)]);
    return el('div', {},
        el('a', { class: 'retour', href: '#/pieces' }, 'Toutes les pièces'),
        entete(piece.nom, api.estAdmin() ? bouton('Ajouter du stock', () => ajouterStock(piece, rafraichir), 'principal') : null),
        infos([['Référence', piece.reference], ['Prix', montant(piece.prix)], ['En stock', stock(piece)]]),
        el('h2', {}, 'Mouvements de stock'),
        mouvements.length === 0 ? vide('Aucun mouvement de stock.') : tableau([
            ['Date', m => date(m.dateMouvement)],
            ['Mouvement', m => m.type === 'ENTREE' ? 'Entrée' : 'Sortie'],
            ['Quantité', m => (m.type === 'ENTREE' ? '+' : '−') + m.quantite, 'nombre']
        ], mouvements));
}

function nouvellePiece(rafraichir) {
    fenetre({
        titre: 'Nouvelle pièce',
        libelle: 'Ajouter la pièce',
        champs: [
            { nom: 'nom', libelle: 'Nom' },
            { nom: 'reference', libelle: 'Référence', maxlength: 100 },
            { nom: 'prix', libelle: 'Prix (DT)', type: 'number', min: 0, step: 'any' },
            { nom: 'quantiteStock', libelle: 'Quantité en stock', type: 'number', min: 0 }
        ],
        async valider(valeurs) {
            await api.pieces.ajouter({ ...valeurs, prix: Number(valeurs.prix), quantiteStock: Number(valeurs.quantiteStock) });
            message('Pièce ajoutée.');
            rafraichir();
        }
    });
}

function ajouterStock(piece, rafraichir) {
    fenetre({
        titre: `Ajouter du stock : ${piece.nom}`,
        libelle: 'Ajouter au stock',
        champs: [{ nom: 'quantite', libelle: 'Quantité reçue', type: 'number', min: 1 }],
        async valider({ quantite }) {
            await api.pieces.ajouterStock(piece.id, quantite);
            message('Stock mis à jour.');
            rafraichir();
        }
    });
}
