<script setup>
import { show, reportLink } from '../legal/siteInfo';

const report = reportLink();
</script>

<template>
  <main class="container py-5 legal">
    <h1>Règles du site</h1>
    <p>
      Teddy Blue aide les parents et les éducateurs à faire circuler des jouets, des livres et du matériel éducatif.
      En créant un compte, vous acceptez ces règles.
    </p>

    <h2>Un service gratuit, sans paiement</h2>
    <ul>
      <li>L'inscription, la publication et la mise en contact sont gratuites. Il n'y a pas de commission.</li>
      <li>Une annonce peut proposer une vente, un don ou un échange, ou rechercher un objet.</li>
      <li>Aucun paiement ne passe par Teddy Blue. Les membres s'arrangent directement entre eux pour le prix, le paiement et la remise.</li>
      <li>Teddy Blue ne propose ni assurance, ni garantie, ni livraison.</li>
    </ul>

    <h2>Qui peut publier ?</h2>
    <p>
      Les personnes majeures, à titre particulier. Les vendeurs professionnels ne peuvent pas publier d'annonce,
      et Teddy Blue ne vérifie pas le statut déclaré par les membres.
    </p>
    <p>
      Acheter ou fabriquer des objets pour les revendre est une activité professionnelle.
      Se présenter comme un particulier dans ce cas est une pratique commerciale trompeuse, punie de 2 ans
      d'emprisonnement et de 300 000 € d'amende, et jusqu'à 5 ans et 750 000 € quand elle est commise en ligne
      (articles L121-4 et L132-2 du code de la consommation).
    </p>

    <h2>Ce qui est accepté</h2>
    <p>
      Le matériel adapté aux enfants : jouets, livres, matériel éducatif ou sportif. Décrivez l'objet honnêtement,
      avec ses défauts, et indiquez le prix total demandé s'il s'agit d'une vente.
    </p>

    <h2>Ce qui est interdit</h2>
    <ul>
      <li>les objets dangereux, contrefaits, volés, ou visés par un rappel (à vérifier sur <a href="https://rappel.conso.gouv.fr">RappelConso</a>) ;</li>
      <li>les médicaments et tout ce dont la vente est interdite ou réglementée ;</li>
      <li>le nom, l'âge, le diagnostic ou la photo reconnaissable d'un enfant ;</li>
      <li>les propos haineux, insultants ou discriminatoires, les arnaques et la publicité.</li>
    </ul>

    <h2>Vente entre particuliers : ce qu'il faut savoir</h2>
    <ul>
      <li>Il n'y a pas de droit de rétractation : l'acheteur ne peut pas changer d'avis après l'achat, sauf accord du vendeur.</li>
      <li>La garantie légale de conformité ne s'applique pas.</li>
      <li>
        La garantie des vices cachés s'applique : le vendeur répond des défauts cachés qui rendent l'objet inutilisable
        (<a href="https://www.legifrance.gouv.fr/codes/section_lc/LEGITEXT000006070721/LEGISCTA000006150286/">articles 1641 et suivants du code civil</a>).
      </li>
      <li>
        Vendre des objets personnels dont on ne se sert plus n'est en général pas imposable. Il y a des exceptions,
        par exemple au-delà de 5 000 € ou si l'on achète pour revendre :
        <a href="https://www.economie.gouv.fr/particuliers/gerer-mon-impot-sur-le-revenu/vente-de-biens-personnels-faut-il-declarer-ces-revenus">voir les règles fiscales</a>.
      </li>
    </ul>

    <h2>En cas de désaccord entre membres</h2>
    <p>
      Le contrat est conclu directement entre les deux personnes. Teddy Blue n'y participe pas et ne tranche pas
      les litiges. Commencez par en parler ensemble. Un conciliateur de justice peut aussi vous aider gratuitement.
    </p>

    <h2 id="signaler">Signaler un contenu</h2>
    <p>
      Écrivez à
      <a v-if="report" :href="report">{{ show('contactEmail') }}</a><span v-else>{{ show('contactEmail') }}</span>
      en indiquant :
    </p>
    <ul>
      <li>l'adresse de la page ;</li>
      <li>pourquoi le contenu vous semble illicite ou contraire à ces règles ;</li>
      <li>votre nom et votre e-mail (facultatifs si le contenu concerne une infraction sexuelle sur un mineur) ;</li>
      <li>que vous pensez de bonne foi que ces informations sont exactes et complètes.</li>
    </ul>
    <p>Vous recevez un accusé de réception, puis la décision prise. Si une personne est en danger immédiat, appelez le 17 ou le 112.</p>

    <h2>Ce que Teddy Blue peut décider</h2>
    <p>
      Une personne examine chaque signalement. Selon la gravité, une annonce peut être retirée, ou un compte suspendu
      ou supprimé. La personne concernée reçoit les raisons de la décision et peut la contester en répondant à
      {{ show('contactEmail') }}. Elle peut aussi saisir un tribunal ou se plaindre auprès de l'Arcom.
    </p>

    <h2>Changement des règles</h2>
    <p>Les membres sont prévenus de tout changement important. Vous pouvez fermer votre compte à tout moment, en écrivant à la même adresse.</p>

    <p class="text-muted">Dernière mise à jour : {{ show('lastUpdate') }}.</p>
  </main>
</template>
