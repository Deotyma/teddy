<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';
import SearchBar from './SearchBar.vue';
import SearchStatus from './SearchStatus.vue';
import "leaflet/dist/leaflet.css";
import * as L from 'leaflet';
import favicon from '../assets/favicon-32x32.png';

const router = useRouter();

// Le titre vient d'un membre : on l'ajoute comme texte, jamais comme HTML.
function popupContent(annonce) {
    const content = document.createElement('div');
    const title = document.createElement('h4');
    title.textContent = annonce.title;
    const link = document.createElement('a');
    link.href = '#';
    link.textContent = 'Voir les détails';
    link.addEventListener('click', (event) => {
        event.preventDefault();
        router.push({ name: 'annonceDetail', params: { id: annonce.id } });
    });
    content.append(title, link);
    return content;
}

const initialMap = ref(null);

const myIcon = L.icon({
    iconUrl: favicon,
    iconSize: [30, 30],
    iconAnchor: [15, 30],
    popupAnchor: [-3, -76]
});

const PARIS = [48.8566, 2.3522];
const ZOOM = 9;

const count = ref(0);
const loaded = ref(false);
const failed = ref(false);
const markers = L.layerGroup();
const localities = new Map(); // villes deja demandees a l'API
let lastSearch = null;

const fetchLocality = async (id) => {
    if (!localities.has(id)) {
        const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/localities/${id}`);
        localities.set(id, response.data);
    }
    return localities.get(id);
};

const fetchMarker = async (annonce) => {
    try {
        const { latitude, longitude } = await fetchLocality(annonce.localityId);
        return L.marker([latitude, longitude], { icon: myIcon }).bindPopup(popupContent(annonce));
    } catch (error) {
        console.error('Error placing annonce on the map:', error);
        return null; // les autres annonces restent affichees
    }
};

// Sans critere, la carte revient sur Paris ; sinon elle va vers les resultats
const moveTo = (found, params) => {
    if (!Object.keys(params).length) {
        initialMap.value.setView(PARIS, ZOOM);
    } else if (found.length) {
        initialMap.value.fitBounds(L.latLngBounds(found.map((marker) => marker.getLatLng())), { maxZoom: 11, padding: [40, 40] });
    }
};

const fetchAnnonceData = async (params = {}) => {
    lastSearch = params;
    let found = [];
    let annonces = [];
    let error = null;
    try {
        const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/annonces`, { params });
        annonces = response.data;
        found = (await Promise.all(annonces.filter(({ localityId }) => localityId).map(fetchMarker))).filter(Boolean);
    } catch (cause) {
        console.error('Error fetching annonce data:', cause);
        error = cause;
    }
    if (params !== lastSearch) {
        return; // reponse perimee : une autre recherche est partie entre-temps
    }
    markers.clearLayers();
    found.forEach((marker) => markers.addLayer(marker));
    moveTo(found, params);
    count.value = annonces.length;
    failed.value = !!error;
    loaded.value = true;
};

onMounted(() => {
    initialMap.value = L.map('map', {
        zoomControl: true,
        zoom: ZOOM,
        zoomAnimation: false,
        fadeAnimation: true,
        markerZoomAnimation: true
    }).setView(PARIS, ZOOM);

    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '© <a href="http://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(initialMap.value);
    initialMap.value.addLayer(markers);

    fetchAnnonceData();
});
</script>

<template>
    <div>
        <h3>Les Annonces</h3>
        <SearchBar class="rounded-3" @search="fetchAnnonceData" />
        <SearchStatus v-if="loaded" :count="count" :failed="failed" />
        <div id="map" style="height: 80vh;"></div>
    </div>
</template>