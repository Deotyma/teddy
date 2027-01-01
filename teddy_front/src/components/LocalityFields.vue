<script setup>
import { computed, ref } from 'vue';
import axios from 'axios';

const props = defineProps({
    zipCode: { type: String, default: '' },
    cityCode: { type: String, default: '' }
});
const emit = defineEmits(['update:zipCode', 'update:cityCode']);

const suggestions = ref([]);
const notFound = ref(false);
let lastSearch = '';

const isComplete = (zipCode) => /^\d{5}$/.test(zipCode);

// "Vitry-sur-Seine" et "vitry sur seine" designent la meme ville
const normalize = (city) => city.normalize('NFD').replace(/[\u0300-\u036f]/g, '')
    .toLowerCase().replace(/[^a-z0-9]+/g, ' ').trim();

// Villes a proposer, filtrees par le nom deja saisi ; aucune une fois la ville choisie
const choices = computed(() => {
    const typed = normalize(props.cityCode);
    if (suggestions.value.some(({ cityCode }) => normalize(cityCode) === typed)) {
        return [];
    }
    return suggestions.value.filter(({ cityCode }) => normalize(cityCode).includes(typed));
});

const select = (locality) => {
    lastSearch = locality.zipCode;
    suggestions.value = [];
    emit('update:zipCode', locality.zipCode);
    emit('update:cityCode', locality.cityCode);
};

const onZipCode = async (event) => {
    const zipCode = event.target.value.trim();
    if (zipCode === lastSearch) {
        return;
    }
    // La ville etait celle de l'ancien code postal complet
    if (isComplete(props.zipCode)) {
        emit('update:cityCode', '');
    }
    emit('update:zipCode', zipCode);
    lastSearch = zipCode;
    suggestions.value = [];
    notFound.value = false;
    if (!zipCode) {
        return;
    }
    try {
        const { data } = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/localities/search`, { params: { zipCode } });
        if (zipCode !== lastSearch) {
            return; // reponse perimee : le code postal a change entre-temps
        }
        if (isComplete(zipCode) && data.length === 1 && !props.cityCode) {
            select(data[0]);
            return;
        }
        suggestions.value = data;
        notFound.value = isComplete(zipCode) && data.length === 0;
    } catch (error) {
        console.error('Error fetching location info:', error);
    }
};
</script>

<template>
    <div class="col-6 mb-3">
        <label for="zipCode" class="form-label text-light fw-bolder fs-5">{{ $t('formAnnonce.zipCode') }}</label>
        <input type="text" inputmode="numeric" maxlength="5" class="form-control py-3" id="zipCode" autocomplete="off" :value="zipCode" @input="onZipCode"/>
        <div v-if="notFound" class="form-text text-light" id="zipCodeHelp">{{ $t('formAnnonce.noCity') }}</div>
    </div>
    <div class="col-6 mb-3">
        <label for="cityCode" class="form-label text-light fw-bolder fs-5">{{ $t('formAnnonce.cityCode') }}</label>
        <input type="text" class="form-control py-3" id="cityCode" autocomplete="off" :value="cityCode" @input="emit('update:cityCode', $event.target.value)"/>
        <div v-if="choices.length" class="list-group mt-1 locality-choices">
            <button v-for="choice in choices" :key="`${choice.zipCode} ${choice.cityCode}`" type="button" class="list-group-item list-group-item-action" @click="select(choice)">
                {{ choice.cityCode }} ({{ choice.zipCode }})
            </button>
        </div>
    </div>
</template>

<style scoped>
.locality-choices {
    max-height: 220px;
    overflow-y: auto;
}
</style>
