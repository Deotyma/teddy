<script setup>
import { RouterLink } from 'vue-router';
import Annonce from '../components/Annonce.vue';
import { ref, onMounted, watch } from 'vue';
import axios from 'axios';
import { imgSrc } from '../utils/imgSrc';

const annonces = ref([]);
const skills = ref([]);
const skillId = ref(null);
const loaded = ref(false);

const fetchAnnonces = async () => {
  const wanted = skillId.value;
  try {
    const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/annonces`,
      wanted ? { params: { skillId: wanted } } : undefined);
    if (wanted !== skillId.value) {
      return; // reponse perimee : le choix a change entre-temps
    }
    annonces.value = response.data;
    loaded.value = true;
  } catch (error) {
    console.error('Error fetching annonces:', error);
  }
};

const fetchSkills = async () => {
  try {
    const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/skills`);
    skills.value = response.data;
  } catch (error) {
    console.error('Error fetching skills:', error);
  }
};

watch(skillId, fetchAnnonces);
onMounted(() => {
  fetchAnnonces();
  fetchSkills();
});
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
        <h2 class="pacifico text-primary text-center mt-3" >{{  $t('home.new') }}</h2>
        <div v-if="skills.length" class="col-md-6 my-3">
          <label for="skillFilter" class="form-label">{{ $t('skills.filter') }}</label>
          <select id="skillFilter" v-model="skillId" class="form-select py-3">
            <option :value="null">{{ $t('skills.all') }}</option>
            <option v-for="skill in skills" :key="skill.id" :value="skill.id">{{ skill.label }}</option>
          </select>
        </div>
        <p v-if="loaded && !annonces.length" class="text-center" role="status">{{ $t('skills.none') }}</p>
        <div class="row d-flex justify-content-around">
          <div class="col-md-6 d-flex justify-content-center"  v-for="annonce in annonces" :key="annonce.id" >
            <Annonce :annonceData="annonce" :imgSrc="imgSrc" />
          </div>
        </div>
    </div>
</div>
</template>
