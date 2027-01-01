<script setup>
// Dit au visiteur ce que sa recherche a donné.
defineProps({
    count: { type: Number, default: 0 },
    failed: { type: Boolean, default: false }
});
</script>

<template>
    <p class="text-center my-3" role="status">{{ failed ? $t('search.failed') : $tc('search.found', count) }}</p>
</template>
