// Communication avec les microservices. Toutes les requêtes passent par la gateway :
// la page est servie par la gateway elle-même, l'adresse commence donc par le nom du microservice.

const CLE_TOKEN = 'token';

export class ErreurApi extends Error {
    constructor(message, statut) {
        super(message);
        this.statut = statut;
    }
}

// ---------- session ----------

// le contenu (payload) du JWT est la 2ème partie, codée en base64
function lireContenu(token) {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const octets = Uint8Array.from(atob(base64), c => c.charCodeAt(0));
    return JSON.parse(new TextDecoder().decode(octets));
}

// retourne l'utilisateur connecté, ou null si le JWT est absent ou expiré
export function utilisateur() {
    const token = sessionStorage.getItem(CLE_TOKEN);
    if (!token) return null;
    const contenu = lireContenu(token);
    if (contenu.exp * 1000 < Date.now()) return null;
    return { nom: contenu.sub, email: contenu.email, admin: contenu.scope.split(' ').includes('ROLE_ADMIN') };
}

export function deconnecter() {
    sessionStorage.removeItem(CLE_TOKEN);
}

// ---------- requêtes ----------

async function requete(methode, chemin, { params, corps, formulaire } = {}) {
    const token = sessionStorage.getItem(CLE_TOKEN);
    const entetes = {};
    let body;
    if (token) entetes['Authorization'] = 'Bearer ' + token;
    if (corps) {
        entetes['Content-Type'] = 'application/json';
        body = JSON.stringify(corps);
    }
    if (formulaire) body = new URLSearchParams(formulaire);

    let reponse;
    try {
        reponse = await fetch(chemin + (params ? '?' + new URLSearchParams(params) : ''), { method: methode, headers: entetes, body });
    } catch {
        throw new ErreurApi('La gateway ne répond pas. Vérifiez que gateway-service est démarré.', 0);
    }

    const texte = await reponse.text();
    const json = (reponse.headers.get('Content-Type') ?? '').includes('json');
    if (reponse.ok) return texte === '' ? null : json ? JSON.parse(texte) : texte;

    if (reponse.status === 401 && token) {
        deconnecter();
        window.dispatchEvent(new Event('session-expiree'));
    }
    // les microservices expliquent leurs refus (404, 406, 409) avec un texte simple
    throw new ErreurApi(texte && !json ? texte : messageParDefaut(reponse.status, chemin), reponse.status);
}

function messageParDefaut(statut, chemin) {
    const service = chemin.split('/')[1];
    if (statut === 400) return 'Données invalides. Vérifiez les champs.';
    if (statut === 401) return 'Votre session a expiré. Reconnectez-vous.';
    if (statut === 403) return "Action réservée à l'administrateur.";
    if (statut === 404 || statut === 503) return `${service} est indisponible. Démarrez-le, puis réessayez.`;
    return `Erreur dans ${service}. Vérifiez qu'il est démarré, ainsi que les services qu'il utilise.`;
}

const get = (chemin, params) => requete('GET', chemin, { params });
const post = (chemin, options) => requete('POST', chemin, options);

// ---------- actions de chaque microservice ----------

const SECURITE = '/security-service';
const APPAREIL = '/appareil-service/api/appareil/';
const CLIENT = '/appareil-service/api/client/';
const ACCESSOIRE = '/appareil-service/api/accessoire/';
const PIECE = '/piece-service/api/piece/';
const REPARATION = '/reparation-service/api/reparation/';
const NOTIFICATION = '/notification-service/api/notification/';

export async function connecter(username, password) {
    deconnecter();
    const reponse = await post(SECURITE + '/auth/login', { formulaire: { username, password } });
    sessionStorage.setItem(CLE_TOKEN, reponse['access-token']);
}

// les identifiants (id) valent 0 lors d'un ajout : ils sont générés par la BD
export const inscrire = u => post(SECURITE + '/registration/appuser', { corps: { id: 0, roles: [], ...u } });
export const creerRole = role => post(SECURITE + '/registration/approle', { corps: { id: 0, role } });
export const donnerRole = (username, role) => post(SECURITE + '/registration/roletouser', { params: { username, role } });

export const clients = {
    liste: () => get(CLIENT),
    parId: id => get(CLIENT + id),
    parTel: tel => get(CLIENT + 'find', { tel }),
    ajouter: c => post(CLIENT + 'add', { corps: { id: 0, ...c } })
};

export const appareils = {
    page: (page, size = 5) => get(APPAREIL, { page, size }),
    parId: id => get(APPAREIL + id),
    parClient: id => get(APPAREIL + 'client/' + id),
    parAccessoire: nom => get(APPAREIL + 'accessoire', { nom }),
    ajouter: a => post(APPAREIL + 'add', { corps: { id: 0, ...a } }),
    ajouterAccessoire: (appareilId, accessoireId) => post(APPAREIL + 'addaccessoire', { params: { appareilId, accessoireId } })
};

export const accessoires = {
    liste: () => get(ACCESSOIRE),
    ajouter: nom => post(ACCESSOIRE + 'add', { corps: { id: 0, nom } })
};

export const pieces = {
    liste: () => get(PIECE),
    parId: id => get(PIECE + id),
    mouvements: id => get(PIECE + id + '/mouvements'),
    ajouter: p => post(PIECE + 'add', { corps: { id: 0, ...p } }),
    ajouterStock: (pieceId, quantite) => post(PIECE + 'ajouterstock', { params: { pieceId, quantite } })
};

export const reparations = {
    page: (page, size = 5) => get(REPARATION, { page, size }),
    parId: id => get(REPARATION + id),
    lignes: id => get(REPARATION + id + '/lignes'),
    parAppareil: id => get(REPARATION + 'appareil/' + id),
    ajouter: (appareilId, description) => post(REPARATION + 'add', { corps: { id: 0, coutTotal: 0, appareilId, description } }),
    ajouterPiece: (reparationId, pieceId, quantite) => post(REPARATION + 'addpiece', { params: { reparationId, pieceId, quantite } }),
    terminer: (reparationId, mainOeuvre) => post(REPARATION + 'terminer', { params: { reparationId, mainOeuvre } })
};

// données du client connecté : chaque microservice le reconnaît avec l'email placé dans le JWT
export const espaceClient = {
    appareils: () => get(APPAREIL + 'mesappareils'),
    reparations: () => get(REPARATION + 'mesreparations'),
    lignes: id => get(REPARATION + 'mesreparations/' + id + '/lignes'),
    notifications: () => get(NOTIFICATION + 'mesnotifications'),
    marquerLue: id => post(NOTIFICATION + 'mesnotifications/marquerlue', { params: { id } })
};

export const notifications = {
    liste: () => get(NOTIFICATION),
    parClient: id => get(NOTIFICATION + 'client/' + id),
    marquerLue: id => post(NOTIFICATION + 'marquerlue', { params: { id } })
};
