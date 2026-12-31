<script setup>
import { RouterLink } from 'vue-router';
</script>

<template>
  <footer class="border-top mt-5 py-4">
    <nav class="container d-flex flex-wrap justify-content-center gap-4" aria-label="Informations légales">
      <RouterLink to="/regles">Règles du site</RouterLink>
      <RouterLink to="/confidentialite">Confidentialité</RouterLink>
      <RouterLink to="/mentions-legales">Mentions légales</RouterLink>
      <RouterLink to="/regles#signaler">Signaler un contenu</RouterLink>
    </nav>
  </footer>
</template>
