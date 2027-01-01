<script setup>
import { show } from '../legal/siteInfo';
</script>

<template>
  <main class="container py-5 legal">
    <h1>Confidentialité</h1>
    <p>
      Cette page explique quelles données Teddy Blue utilise, pourquoi, et comment garder la main dessus.
      Le site n'affiche pas de publicité et ne vend aucune donnée.
    </p>

    <h2>Qui est responsable de vos données ?</h2>
    <p>{{ show('publisherName') }}. Pour toute question : {{ show('contactEmail') }}.</p>

    <h2>Quelles données, et pourquoi ?</h2>
    <div class="table-responsive">
      <table class="table">
        <thead>
          <tr><th scope="col">Données</th><th scope="col">Utilité</th><th scope="col">Base légale</th></tr>
        </thead>
        <tbody>
          <tr>
            <td>Prénom, nom, pseudonyme, e-mail et mot de passe (enregistré sous forme chiffrée, illisible)</td>
            <td>Créer votre compte, vous connecter, et vous envoyer un lien si vous oubliez votre mot de passe</td>
            <td>Fonctionnement du service que vous demandez (contrat)</td>
          </tr>
          <tr>
            <td>Titre, texte, photo, ville, catégorie, type et date de vos annonces</td>
            <td>Publier vos annonces et les placer sur la carte, au niveau de la commune</td>
            <td>Fonctionnement du service que vous demandez (contrat)</td>
          </tr>
          <tr>
            <td>Adresse IP et date des visites, dans les journaux techniques de l'hébergeur</td>
            <td>Sécurité et bon fonctionnement du site</td>
            <td>Intérêt légitime à protéger le site</td>
          </tr>
          <tr>
            <td>Messages envoyés à l'adresse de contact, dont les signalements</td>
            <td>Vous répondre et traiter les contenus illicites</td>
            <td>Obligation légale pour les signalements, intérêt légitime pour les autres messages</td>
          </tr>
        </tbody>
      </table>
    </div>
    <p>
      Les données du compte sont nécessaires : sans elles, l'inscription est impossible.
    </p>

    <h2>Protégez la vie privée des enfants</h2>
    <p>
      Teddy Blue ne vous demande jamais le nom, l'âge ou le diagnostic d'un enfant.
      Ne les écrivez pas dans une annonce, et ne publiez pas de photo où un enfant est reconnaissable.
      Une annonce est visible par tout le monde.
      Une photo de téléphone peut aussi contenir l'endroit où elle a été prise :
      désactivez la localisation de l'appareil photo avant de la prendre.
    </p>

    <h2>Qui voit vos données ?</h2>
    <ul>
      <li><strong>Tout le monde</strong> voit vos annonces, avec leur photo et leur commune.</li>
      <li><strong>Les membres connectés</strong> peuvent afficher votre e-mail depuis une de vos annonces, pour vous contacter.</li>
      <li><strong>Vous seul·e</strong>, avec la personne qui administre le site, avez accès à votre nom et à votre profil.</li>
      <li><strong>L'hébergeur</strong>, {{ show('hostName') }}, stocke les données pour le compte du site.</li>
      <li><strong>Le service d'envoi d'e-mails</strong>, {{ show('mailProvider') }}, reçoit votre e-mail et votre prénom quand le site vous écrit au sujet de votre mot de passe.</li>
    </ul>

    <h2>Services extérieurs</h2>
    <p>Pour afficher les pages, votre navigateur contacte directement ces services, qui reçoivent votre adresse IP :</p>
    <ul>
      <li>OpenStreetMap, pour le fond de carte ;</li>
      <li>Google Fonts, pour les polices de caractères ;</li>
      <li>jsDelivr, pour les icônes et le menu.</li>
    </ul>
    <p>Certains de ces services peuvent traiter cette adresse hors de l'Union européenne.</p>

    <h2>Combien de temps ?</h2>
    <ul>
      <li>Une annonce reste en ligne jusqu'à ce que vous la supprimiez, ou que votre compte soit supprimé.</li>
      <li>Quand un compte est supprimé, ses annonces et leurs photos le sont aussi.</li>
      <li>Un compte inactif est supprimé au bout de : {{ show('inactiveAccountPeriod') }}.</li>
    </ul>

    <h2>Cookies et stockage</h2>
    <p>
      Teddy Blue n'utilise pas de cookie publicitaire ni de mesure d'audience.
      Quand vous vous connectez, votre navigateur garde un jeton de connexion et le numéro de votre compte.
      Ils sont indispensables pour rester connecté·e, et sont effacés à la déconnexion.
    </p>

    <h2>Vos droits</h2>
    <p>
      Vous pouvez demander à consulter, corriger, effacer ou récupérer vos données, limiter leur utilisation ou vous y opposer.
      Écrivez à {{ show('contactEmail') }} : vous recevrez une réponse dans un délai d'un mois.
      Si la réponse ne vous convient pas, vous pouvez adresser une
      <a href="https://www.cnil.fr/fr/plaintes">réclamation à la CNIL</a>.
    </p>

    <p class="text-muted">Dernière mise à jour : {{ show('lastUpdate') }}.</p>
  </main>
</template>
