// Informations affichées dans les pages légales : c'est le seul fichier à remplir.
// Tant qu'un champ est vide, les pages affichent « [À compléter : …] ».
export const siteInfo = {
  // Si le site est édité à titre non professionnel, le nom de l'éditeur peut rester
  // privé (loi du 21 juin 2004, art. 1-1), à condition de l'avoir donné à l'hébergeur.
  publisherName: '',
  publisherAddress: '',
  // Adresse lue régulièrement : questions, données personnelles et signalements.
  contactEmail: '',
  hostName: '',
  hostAddress: '',
  hostPhone: '',
  // Service qui envoie les e-mails du site (mot de passe oublié).
  mailProvider: '',
  // Durée après laquelle un compte inactif est supprimé (la CNIL cite deux ans en exemple).
  inactiveAccountPeriod: '',
  lastUpdate: '1er janvier 2027',
};

const labels = {
  publisherName: 'nom de l\'éditeur du site',
  publisherAddress: 'adresse de l\'éditeur',
  contactEmail: 'adresse e-mail de contact',
  hostName: 'nom de l\'hébergeur',
  hostAddress: 'adresse de l\'hébergeur',
  hostPhone: 'téléphone de l\'hébergeur',
  mailProvider: 'nom du service d\'envoi d\'e-mails',
  inactiveAccountPeriod: 'durée d\'inactivité avant suppression',
  lastUpdate: 'date de mise à jour',
};

export function show(field, info = siteInfo) {
  return info[field] || `[À compléter : ${labels[field]}]`;
}

// Lien e-mail de signalement, avec les éléments à fournir (règlement européen 2022/2065, art. 16).
export function reportLink(annonceUrl, info = siteInfo) {
  if (!info.contactEmail) {
    return null;
  }
  const subject = 'Signalement d\'une annonce Teddy Blue';
  const body = [
    `Annonce signalée : ${annonceUrl || '(adresse de la page)'}`,
    '',
    'Pourquoi ce contenu pose problème :',
    '',
    'Mon nom et mon e-mail :',
    '',
    'Je pense de bonne foi que ces informations sont exactes et complètes.',
  ].join('\r\n');
  return `mailto:${info.contactEmail}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;
}
