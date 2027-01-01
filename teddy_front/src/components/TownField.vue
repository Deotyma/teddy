<script setup>
import { computed, ref } from 'vue';
import { suggestTowns } from '../utils/towns';

// Champ libre (ville ou code postal) avec suggestions, utilisable au clavier.
const props = defineProps({
    modelValue: { type: String, default: '' },
    towns: { type: Array, default: () => [] },
    id: { type: String, required: true },
    label: { type: String, required: true }
});
const emit = defineEmits(['update:modelValue']);

const open = ref(false);
const active = ref(-1);
const choices = computed(() => (open.value ? suggestTowns(props.towns, props.modelValue) : []));

const close = () => {
    open.value = false;
    active.value = -1;
};
const onInput = (event) => {
    emit('update:modelValue', event.target.value);
    open.value = true;
    active.value = -1;
};
const select = (town) => {
    emit('update:modelValue', town.label);
    close();
};
const move = (step) => {
    open.value = true;
    const count = choices.value.length;
    if (count) {
        active.value = active.value < 0 && step < 0 ? count - 1 : (active.value + step + count) % count;
    }
};
// Entrée choisit la suggestion active ; sans suggestion active, elle lance la recherche
const onEnter = (event) => {
    if (choices.value[active.value]) {
        event.preventDefault();
        select(choices.value[active.value]);
    } else {
        close();
    }
};
</script>

<template>
    <div class="position-relative">
        <input :id="id" type="text" maxlength="100" class="form-control border-0 py-3" autocomplete="off" role="combobox"
            aria-autocomplete="list" :aria-expanded="choices.length > 0" :aria-controls="`${id}-choices`"
            :aria-activedescendant="choices[active] ? `${id}-${active}` : undefined"
            :placeholder="label" :aria-label="label" :value="modelValue"
            @input="onInput" @blur="close" @keydown.esc="close" @keydown.enter="onEnter"
            @keydown.down.prevent="move(1)" @keydown.up.prevent="move(-1)">
        <ul v-show="choices.length" :id="`${id}-choices`" class="list-group position-absolute w-100 mt-1 shadow town-choices" role="listbox" :aria-label="label">
            <li v-for="(town, index) in choices" :id="`${id}-${index}`" :key="town.key" role="option" :aria-selected="index === active"
                class="list-group-item list-group-item-action" :class="{ active: index === active }" @mousedown.prevent="select(town)">
                {{ town.label }}
            </li>
        </ul>
    </div>
</template>

<style scoped>
.town-choices {
    z-index: 1100; /* au-dessus de la carte */
    cursor: pointer;
}
</style>
