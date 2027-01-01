<script setup>
    import { computed, reactive, ref } from 'vue';
    import { RouterLink, useRoute, useRouter } from 'vue-router';
    import { useVuelidate } from '@vuelidate/core';
    import { required, sameAs, helpers } from '@vuelidate/validators';
    import axios from 'axios';
    import { passwordRules } from '../utils/passwordRules';

    const route = useRoute();
    const router = useRouter();
    // Le jeton du lien reçu par e-mail est après le # de l'adresse
    const token = computed(() => route.hash.slice(1));

    const inputs = reactive({ password: '', repeatPassword: '' });
    const showPassword = ref(false);
    const sending = ref(false);
    const changed = ref(false);
    const linkRefused = ref(false);
    // Clé de traduction de l'erreur renvoyée par l'API
    const submitError = ref('');

    const v$ = useVuelidate({
        password: passwordRules,
        repeatPassword: {
            required: helpers.withMessage('required', required),
            sameAs: helpers.withMessage('repeatPassword', sameAs(computed(() => inputs.password)))
        }
    }, inputs);

    const changePassword = async () => {
        submitError.value = '';
        v$.value.$touch();
        if (v$.value.$error || sending.value) {
            return;
        }
        sending.value = true;
        try {
            await axios.post(`${import.meta.env.VITE_API_BASE_URL}/auth/reset-password`, { token: token.value, password: inputs.password });
            changed.value = true;
            // L'API refuse maintenant les anciennes connexions
            localStorage.removeItem('accessToken');
            localStorage.removeItem('userId');
            router.replace({ hash: '' });
        } catch (error) {
            console.error('Error changing the password:', error.response ? error.response.data : error.message);
            if (error.response?.status === 410) {
                linkRefused.value = true;
            } else {
                submitError.value = 'passwordFailed';
            }
        } finally {
            sending.value = false;
        }
    };
</script>

<template>
    <div class="container py-5">
        <div class="row justify-content-center">
            <div class="col-md-8 col-lg-6">
                <h1 class="text-center mb-4">{{ $t('password.new') }}</h1>
                <div class="bg-secondary p-4 p-md-5 rounded-3">
                    <template v-if="changed">
                        <div class="alert alert-success" role="status">{{ $t('password.changed') }}</div>
                        <RouterLink to="/authenticate" class="btn border-0 w-100 py-3 bg-primary text-light fw-bolder">{{ $t('formAnnonce.signIn') }}</RouterLink>
                    </template>
                    <template v-else-if="linkRefused || !token">
                        <div class="alert alert-danger" role="alert">{{ $t('errorMessages.linkRefused') }}</div>
                        <RouterLink to="/mot-de-passe-oublie" class="btn border-0 w-100 py-3 bg-primary text-light fw-bolder">{{ $t('password.askAgain') }}</RouterLink>
                    </template>
                    <form v-else novalidate @submit.prevent="changePassword">
                        <p id="passwordHelp" class="text-light">{{ $t('password.rules') }}</p>
                        <div v-for="(label, id) in { password: 'password.new', repeatPassword: 'userForm.repeatPassword' }" :key="id" class="mb-3">
                            <label :for="id" class="form-label text-light fw-bolder fs-5">{{ $t(label) }}</label>
                            <div class="input-group">
                                <input :id="id" v-model="inputs[id]" :type="showPassword ? 'text' : 'password'" class="form-control py-3" autocomplete="new-password" :class="{'is-invalid' : v$[id].$error}" :aria-describedby="`passwordHelp ${id}Errors`">
                                <button type="button" class="btn btn-light border" :aria-label="$t(showPassword ? 'userForm.hidePassword' : 'userForm.showPassword')" @click="showPassword = !showPassword">
                                    <i class="bi" :class="showPassword ? 'bi-eye-slash' : 'bi-eye'" aria-hidden="true"></i>
                                </button>
                            </div>
                            <div :id="`${id}Errors`">
                                <p v-for="error of v$[id].$errors" :key="error.$uid" class="bg-light text-dark rounded p-2 mt-2 mb-0">
                                    {{ $t(`errorMessages.${error.$message}`) }}
                                </p>
                            </div>
                        </div>
                        <div v-if="submitError" class="alert alert-danger" role="alert">
                            {{ $t(`errorMessages.${submitError}`) }}
                        </div>
                        <button type="submit" class="btn border-0 w-100 py-3 bg-primary text-light fw-bolder" :disabled="sending">{{ $t('password.save') }}</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</template>
