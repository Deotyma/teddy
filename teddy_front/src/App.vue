<script setup>
import { RouterLink, RouterView } from 'vue-router'
import Navbar from './components/Navbar.vue';
import SiteFooter from './components/SiteFooter.vue';
</script>

<template>
  <header>
    <Navbar/>
  </header>

  <RouterView />

  <SiteFooter/>
</template>

<style scoped>

</style>
