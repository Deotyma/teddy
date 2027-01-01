<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import axios from 'axios';
import { groupTowns } from '../utils/towns';

// Utilisation : <SearchBar @search="(params) => ..." />
// params contient seulement les critères choisis, prêts pour GET /annonces.
const emit = defineEmits(['search']);

const EMPTY = { q: '', town: null, categoryId: null, sharingMethodId: null, skillId: null };
const inputs = reactive({ ...EMPTY });
const lists = ref({ localities: [], categories: [], sharingMethods: [], skills: [] });

const towns = computed(() => groupTowns(lists.value.localities));
const hasCriteria = computed(() => Object.values(inputs).some(Boolean));

const search = () => {
    const { town, ...criteria } = inputs;
    const params = { ...criteria, localityId: towns.value.find(({ key }) => key === town)?.ids.join(',') };
    emit('search', Object.fromEntries(Object.entries(params).filter(([, value]) => value)));
};

const reset = () => {
    Object.assign(inputs, EMPTY);
    search();
};

// "educational material" est traduit par la clé "educational_material"
const key = (name) => name.replace(/ /g, '_');

onMounted(async () => {
    try {
        const response = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/annonces/criteria`);
        lists.value = response.data;
    } catch (error) {
        // La recherche par texte marche encore sans les listes
        console.error('Error fetching search criteria:', error);
    }
});
</script>

<template>
    <div class="container-fluid search-bar bg-secondary">
        <form class="container" role="search" @submit.prevent="search">
            <div class="row g-2">
                <div class="col-md-8 col-lg-10">
                    <input v-model.trim="inputs.q" type="search" maxlength="100" class="form-control border-0 py-3" :placeholder="$t('search.text')" :aria-label="$t('search.text')">
                </div>
                <div class="col-md-4 col-lg-2 order-last order-md-0">
                    <button type="submit" class="btn search-button border-0 w-100 py-3 bg-primary text-light">{{ $t('search.submit') }}</button>
                </div>
                <div v-if="towns.length" class="col-sm-6 col-lg-3">
                    <select id="searchTown" v-model="inputs.town" class="form-select border-0 py-3" :aria-label="$t('search.town')">
                        <option :value="null">{{ $t('search.allTowns') }}</option>
                        <option v-for="town in towns" :key="town.key" :value="town.key">{{ town.label }}</option>
                    </select>
                </div>
                <div v-if="lists.sharingMethods.length" class="col-sm-6 col-lg-3">
                    <select id="searchMethod" v-model="inputs.sharingMethodId" class="form-select border-0 py-3" :aria-label="$t('search.method')">
                        <option :value="null">{{ $t('search.allMethods') }}</option>
                        <option v-for="{ id, sharingMethodName: name } in lists.sharingMethods" :key="id" :value="id">
                            {{ $te(`search.methods.${key(name)}`) ? $t(`search.methods.${key(name)}`) : name }}
                        </option>
                    </select>
                </div>
                <div v-if="lists.categories.length" class="col-sm-6 col-lg-3">
                    <select id="searchCategory" v-model="inputs.categoryId" class="form-select border-0 py-3" :aria-label="$t('search.category')">
                        <option :value="null">{{ $t('search.allCategories') }}</option>
                        <option v-for="{ id, categoryName: name } in lists.categories" :key="id" :value="id">
                            {{ $te(`search.categories.${key(name)}`) ? $t(`search.categories.${key(name)}`) : name }}
                        </option>
                    </select>
                </div>
                <div v-if="lists.skills.length" class="col-sm-6 col-lg-3">
                    <select id="searchSkill" v-model="inputs.skillId" class="form-select border-0 py-3" :aria-label="$t('search.skill')">
                        <option :value="null">{{ $t('search.allSkills') }}</option>
                        <option v-for="skill in lists.skills" :key="skill.id" :value="skill.id">{{ skill.label }}</option>
                    </select>
                </div>
            </div>
            <button v-if="hasCriteria" type="button" class="btn btn-link text-dark px-0 mt-2" @click="reset">{{ $t('search.reset') }}</button>
        </form>
    </div>
</template>

<style scoped>
.search-bar {
    padding: 35px;
}
</style>
