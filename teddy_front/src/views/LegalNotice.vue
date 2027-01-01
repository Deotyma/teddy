<script setup>
import { show } from '../legal/siteInfo';
</script>

<template>
  <main class="container py-5 legal">
    <h1>Mentions légales</h1>

    <h2>Éditeur du site</h2>
    <p>Teddy Blue est édité par {{ show('publisherName') }}, {{ show('publisherAddress') }}.</p>
    <p>Directeur ou directrice de la publication : {{ show('publisherName') }}.</p>
    <p>Contact : {{ show('contactEmail') }}.</p>

    <h2>Hébergeur</h2>
    <p>{{ show('hostName') }}, {{ show('hostAddress') }}, téléphone : {{ show('hostPhone') }}.</p>

    <h2>Point de contact</h2>
    <p>
      Les membres et les autorités peuvent écrire à {{ show('contactEmail') }}, en français ou en anglais.
      Une personne lit les messages et y répond.
    </p>

    <h2>Rôle de Teddy Blue</h2>
    <p>
      Les annonces sont écrites et publiées par les membres. Teddy Blue les héberge et les affiche gratuitement,
      sans vendre lui-même et sans recevoir de paiement.
      Un contenu illicite peut être <RouterLink to="/regles#signaler">signalé ici</RouterLink>.
    </p>

    <h2>Fond de carte</h2>
    <p>
      La carte des annonces utilise les données d'
      <a href="https://www.openstreetmap.org/copyright">OpenStreetMap et de ses contributeurs</a>.
    </p>

    <p class="text-muted">Dernière mise à jour : {{ show('lastUpdate') }}.</p>
  </main>
</template>
