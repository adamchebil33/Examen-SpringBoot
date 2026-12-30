// Fonctions communes pour construire les pages.

/**
 * Crée un élément HTML. Les textes sont ajoutés comme du texte et jamais comme du HTML :
 * une donnée saisie par un utilisateur ne peut donc pas exécuter de script.
 */
export function el(balise, attributs = {}, ...enfants) {
    const element = document.createElement(balise);
    for (const [nom, valeur] of Object.entries(attributs)) {
        if (valeur === null || valeur === undefined || valeur === false) continue;
        if (nom.startsWith('on')) element.addEventListener(nom.slice(2), valeur);
        else element.setAttribute(nom, valeur === true ? '' : valeur);
    }
    element.append(...enfants.flat(Infinity).filter(e => e !== null && e !== undefined && e !== false));
    return element;
}

const formatNombre = new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 3 });
export const montant = valeur => formatNombre.format(valeur) + ' DT';

// "2026-12-10 11:00" devient "10/12/2026 à 11:00"
export function date(texte) {
    if (!texte) return '';
    const [jour, heure] = texte.split(' ');
    return jour.split('-').reverse().join('/') + ' à ' + heure;
}

export function message(texte, erreur = false) {
    const zone = document.getElementById('messages');
    const bulle = el('p', { class: erreur ? 'message erreur' : 'message' }, texte);
    zone.replaceChildren(bulle); // un seul message à la fois
    setTimeout(() => bulle.remove(), erreur ? 7000 : 4000);
}

export const bouton = (texte, action, classe = '') => el('button', { type: 'button', class: 'bouton ' + classe, onclick: action }, texte);

export const vide = (texte, ...actions) => el('div', { class: 'vide' }, el('p', {}, texte), actions);

export const etat = valeur => valeur === 'TERMINEE'
    ? el('span', { class: 'etat terminee' }, 'Terminée')
    : el('span', { class: 'etat en-cours' }, 'En cours');

export const entete = (titre, ...actions) => el('div', { class: 'entete-page' }, el('h1', {}, titre), el('div', { class: 'actions' }, actions));

// liste d'informations "nom : valeur"
export const infos = paires => el('dl', { class: 'infos' }, paires.map(([nom, valeur]) => el('div', {}, el('dt', {}, nom), el('dd', {}, valeur))));

// colonnes : [titre, fonction qui retourne le contenu de la cellule, classe facultative]
export function tableau(colonnes, lignes) {
    return el('div', { class: 'cadre-tableau' }, el('table', {},
        el('thead', {}, el('tr', {}, colonnes.map(([titre, , classe]) => el('th', { scope: 'col', class: classe }, titre)))),
        el('tbody', {}, lignes.map(ligne => el('tr', {}, colonnes.map(([, cellule, classe]) => el('td', { class: classe }, cellule(ligne))))))));
}

// page : objet Page de Spring Data (number, totalPages, first, last)
export function pagination(page, aller) {
    if (page.totalPages <= 1) return null;
    return el('nav', { class: 'pagination', 'aria-label': 'Pages' },
        el('button', { type: 'button', class: 'bouton', disabled: page.first, onclick: () => aller(page.number - 1) }, 'Précédent'),
        el('span', {}, `Page ${page.number + 1} sur ${page.totalPages}`),
        el('button', { type: 'button', class: 'bouton', disabled: page.last, onclick: () => aller(page.number + 1) }, 'Suivant'));
}

/** Crée un champ de formulaire. type : text, number, email, tel, password ou select (avec options [valeur, texte]). */
export function champ({ nom, libelle, type = 'text', options, aide, ...attributs }) {
    const saisie = type === 'select'
        ? el('select', { name: nom, required: true, ...attributs },
            el('option', { value: '' }, 'Choisir…'),
            options.map(([valeur, texte, desactive]) => el('option', { value: valeur, disabled: desactive }, texte)))
        : el('input', { name: nom, type, required: true, ...attributs });
    return el('label', { class: 'champ' }, el('span', {}, libelle), saisie, aide ? el('small', {}, aide) : null);
}

/**
 * Formulaire : appelle valider(valeurs) à l'envoi.
 * Si l'action échoue, l'erreur est affichée et la saisie est conservée.
 */
export function formulaire({ champs, libelle, valider, annuler }) {
    const erreur = el('p', { class: 'erreur-formulaire', role: 'alert', hidden: true });
    const envoyer = el('button', { type: 'submit', class: 'bouton principal' }, libelle);
    return el('form', {
        async onsubmit(evenement) {
            evenement.preventDefault();
            const valeurs = Object.fromEntries(new FormData(evenement.target));
            envoyer.disabled = true;
            erreur.hidden = true;
            try {
                await valider(valeurs);
            } catch (e) {
                erreur.textContent = e.message;
                erreur.hidden = false;
            } finally {
                envoyer.disabled = false;
            }
        }
    }, champs.map(champ), erreur, el('div', { class: 'actions' }, annuler ? bouton('Annuler', annuler) : null, envoyer));
}

/** Ouvre un formulaire dans une fenêtre, fermée quand l'action réussit. */
export function fenetre({ titre, champs, libelle, valider }) {
    const dialogue = el('dialog', { 'aria-label': titre, onclose: () => dialogue.remove() },
        el('h2', {}, titre),
        formulaire({
            champs, libelle,
            annuler: () => dialogue.close(),
            async valider(valeurs) {
                await valider(valeurs);
                dialogue.close();
            }
        }));
    document.body.append(dialogue);
    dialogue.showModal();
}
