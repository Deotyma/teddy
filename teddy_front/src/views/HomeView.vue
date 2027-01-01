<script setup>
import { RouterLink } from 'vue-router';
import Annonce from '../components/Annonce.vue';
import SearchBar from '../components/SearchBar.vue';
import SearchStatus from '../components/SearchStatus.vue';
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { imgSrc } from '../utils/imgSrc';

const annonces = ref([]);
const loaded = ref(false);
const failed = ref(false);
let lastSearch = null;

const fetchAnnonces = async (params = {}) => {
  lastSearch = params;
  try {
    const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/annonces`, { params });
    if (params !== lastSearch) {
      return; // reponse perimee : une autre recherche est partie entre-temps
    }
    annonces.value = response.data;
    failed.value = false;
  } catch (error) {
    console.error('Error fetching annonces:', error);
    if (params !== lastSearch) {
      return;
    }
    annonces.value = [];
    failed.value = true;
  }
  loaded.value = true;
};

onMounted(() => fetchAnnonces());
</script>

<template>
<div class="container-fluid px-0 mx-0 row">
    <div class="row g-0 align-items-center flex-column flex-md-row d-flex justify-content-center px-0 mx-0 my-2">
        <div class="col-md-6 mx-2 d-flex justify-content-center row">
            <h1 class="display-5 mb-4">{{ $t('home.find') }} <span class="pacifico text-primary">{{ $t('home.toy') }}</span> {{ $t('home.for') }} </h1>
            <p class="pb-2">{{  $t('home.description') }}</p>
            <RouterLink to="/register" class="btn search-button py-3 px-5 me-3 animated fadeIn bg-primary text-light fw-bolder fs-6">{{ $t('home.register') }}</RouterLink>
        </div>
        <div class="col-md-5">
            <img class="img-fluid d-flex justify-content-end px-0 mx-0" src="../assets/images/bear1.png" alt="two teddy-bears">
        </div>
        <SearchBar class="my-4" @search="fetchAnnonces" />
        <h2 class="pacifico text-primary text-center mt-3" >{{  $t('home.new') }}</h2>
        <SearchStatus v-if="loaded" :count="annonces.length" :failed="failed" />
        <div class="row d-flex justify-content-around">
          <div class="col-md-6 d-flex justify-content-center"  v-for="annonce in annonces" :key="annonce.id" >
            <Annonce :annonceData="annonce" :imgSrc="imgSrc" />
          </div>
        </div>
    </div>
</div>
</template>
