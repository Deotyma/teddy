<script setup>
import { ref, onBeforeMount } from 'vue';
import axios from 'axios';
import { imgSrc } from '../utils/imgSrc';
import { RouterLink, useRouter, useRoute } from 'vue-router';
import LastestAnnonces from './LastestAnnonces.vue';
import { reportLink } from '../legal/siteInfo';

const route = useRoute();
const router = useRouter();
const annonceId = route.params.id;
const annonce = ref({});
const lastestAnnonces = ref([]);
const isAuthenticated = ref(false);
const contactEmail = ref('');
const isCreator = ref(false); // New ref to check if the logged-in user is the creator
const userId = localStorage.getItem('userId');
const report = reportLink(window.location.href);

async function initAnnonce() {
    try {
        const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/annonces/${annonceId}`);
        annonce.value = response.data;
        checkCreator();
    } catch (error) {
        console.error('Error fetching annonce details:', error);
    }
}

async function initLastAnnonce() {
    try {
        const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/annonces/lastest`);
        lastestAnnonces.value = response.data;
    } catch (error) {
        console.error('Error fetching last annonces details:', error);
    }
}

function getToken() {
    return localStorage.getItem('accessToken');
}

async function checkAuthentication() {
    const token = getToken();
    if (token) {
        isAuthenticated.value = true;
    } else {
        isAuthenticated.value = false;
    }
}

function checkCreator() {
    if (userId && annonce.value.userId && userId === annonce.value.userId.toString()) {
        isCreator.value = true;
    } else {
        isCreator.value = false;
    }
}

// L'e-mail n'est plus public : seul un membre connecté peut le demander.
async function contactOwner() {
    const token = getToken();
    if (!token) {
        router.push({ name: 'authenticate' });
        return;
    }
    try {
        const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/annonces/${annonceId}/contact`, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        contactEmail.value = response.data.email;
    } catch (error) {
        if (error.response && error.response.status === 401) {
            router.push({ name: 'authenticate' });
            return;
        }
        console.error('Error fetching contact:', error);
    }
}
async function deleteAnnonce() {
    const token = getToken();
    if (!token) {
        console.error('No token found');
        return;
    }
    try {
        await axios.delete(`${import.meta.env.VITE_API_BASE_URL}/annonces/delete/${annonceId}`, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        router.push({ name: 'user', params: { id: userId } });
    } catch (error) {
        console.error('Error deleting annonce:', error.response ? error.response.data : error);
    }
}

onBeforeMount(() => {
    initAnnonce();
    initLastAnnonce();
    checkAuthentication();
});
</script>

<template>
    <main class="py-4">
        <div class="container">
            <div class="row">
                <div class="my-5 col-lg-9 order-lg-last">
                    <div class="row d-flex justify-content-around">
                        <div class="imgProd py-4 col-lg-5">
                            <img :src="imgSrc(annonce.photoLink)" alt="" class="img-fluid rounded-3 shadow-sm">
                        </div>
                        <div class="py-4 col-lg-5">
                            <h2 class="name fw-bold">{{ annonce.title }}</h2>
                            <div class="my-2">
                                <span class="badge bg-primary me-1">{{ annonce.categoryName }}</span>
                                <span class="badge bg-primary">{{ annonce.sharingMethodName }}</span>
                                <span v-for="skill in annonce.skills" :key="skill.id" class="badge bg-secondary ms-1">{{ skill.label }}</span>
                            </div>
                            <p class="description text-muted">{{ annonce.textAnnonce }}</p>
                            <div v-if="isAuthenticated && isCreator" class="my-3">
                                <RouterLink :to="{ name: 'update', params: { id: annonceId }}" class="btn btn-warning text-light me-2">Update</RouterLink>
                                <button @click="deleteAnnonce" type="button" class="btn btn-danger text-light me-2">Delete</button>
                            </div>
                            <a v-if="contactEmail" :href="`mailto:${contactEmail}`" class="btn btn-secondary text-light">{{ contactEmail }}</a>
                            <button v-else @click="contactOwner" type="button" class="btn btn-secondary text-light contact"><i class="fas fa-envelope"></i> Contacter l'annonceur</button>
                            <p class="mt-3 mb-0 small">
                                <a v-if="report" :href="report">Signaler cette annonce</a>
                                <RouterLink v-else to="/regles#signaler">Signaler cette annonce</RouterLink>
                            </p>
                        </div>
                    </div>
                </div>
                <div class="col-lg-3 order-lg-first">
                    <h2 class="m-3 text-center">Nos suggestions</h2>
                    <div class="col-12 mb-3" v-for="lastAnnonce in lastestAnnonces" :key="lastAnnonce.id">
                        <LastestAnnonces :annonceData="lastAnnonce" :imgSrc="imgSrc" />
                    </div>
                </div>
            </div>
        </div>
    </main>
</template>

<style>
.name {
    color: #2c3e50;
}
.description {
    font-size: 1.1rem;
}
.btn {
    transition: background-color 0.3s ease;
}
.btn:hover {
    background-color: #1a1a1a;
}
.imgProd img {
    transition: transform 0.3s ease;
}
.imgProd img:hover {
    transform: scale(1.05);
}
</style>

