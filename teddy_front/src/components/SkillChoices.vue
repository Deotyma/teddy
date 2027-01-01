<script setup>
const MAX_SKILLS = 3;

const props = defineProps({
    skills: { type: Array, default: () => [] },
    modelValue: { type: Array, default: () => [] }
});
const emit = defineEmits(['update:modelValue']);

const isChosen = (id) => props.modelValue.includes(id);
const isBlocked = (id) => props.modelValue.length >= MAX_SKILLS && !isChosen(id);

const toggle = (id) => {
    if (isBlocked(id)) {
        return;
    }
    emit('update:modelValue', isChosen(id)
        ? props.modelValue.filter((chosen) => chosen !== id)
        : [...props.modelValue, id]);
};
</script>

<template>
    <fieldset class="col-12 mb-3" aria-describedby="skillsHelp">
        <legend class="form-label text-light fw-bolder fs-5">{{ $t('skills.legend') }}</legend>
        <div class="row">
            <div v-for="skill in skills" :key="skill.id" class="col-sm-6">
                <div class="form-check">
                    <input type="checkbox" class="form-check-input" :id="`skill-${skill.id}`" :checked="isChosen(skill.id)" :disabled="isBlocked(skill.id)" @change="toggle(skill.id)">
                    <label class="form-check-label text-light" :for="`skill-${skill.id}`">{{ skill.label }}</label>
                </div>
            </div>
        </div>
        <div id="skillsHelp" class="form-text text-light">{{ $t('skills.help') }}</div>
    </fieldset>
</template>

<style scoped>
.form-check-input:disabled,
.form-check-input:disabled ~ .form-check-label {
    opacity: .5;
}
</style>
