<script setup>
    import { reactive, ref } from 'vue';
    import { RouterLink } from 'vue-router';
    import { useVuelidate } from '@vuelidate/core';
    import { required, email, helpers } from '@vuelidate/validators';
    import axios from 'axios';

    const inputs = reactive({ email: '' });
    const sending = ref(false);
    const sent = ref(false);
    // Clé de traduction de l'erreur renvoyée par l'API
    const submitError = ref('');

    const v$ = useVuelidate({
        email: {
            required: helpers.withMessage('required', required),
            email: helpers.withMessage('email', email)
        }
    }, inputs);

    const askLink = async () => {
        submitError.value = '';
        v$.value.$touch();
        if (v$.value.$error || sending.value) {
            return;
        }
        sending.value = true;
        try {
            await axios.post(`${import.meta.env.VITE_API_BASE_URL}/auth/forgot-password`, { email: inputs.email });
            sent.value = true;
        } catch (error) {
            console.error('Error asking for a new password:', error.response ? error.response.data : error.message);
            submitError.value = { 400: 'email', 429: 'tooManyAttempts' }[error.response?.status] || 'mailFailed';
        } finally {
            sending.value = false;
        }
    };
</script>

<template>
    <div class="container py-5">
        <div class="row justify-content-center">
            <div class="col-md-8 col-lg-6">
                <h1 class="text-center mb-4">{{ $t('password.forgot') }}</h1>
                <div class="bg-secondary p-4 p-md-5 rounded-3">
                    <div v-if="sent" class="alert alert-success mb-4" role="status">
                        <p>{{ $t('password.sent', { email: inputs.email }) }}</p>
                        <p class="mb-0">{{ $t('password.sentHelp') }}</p>
                    </div>
                    <form v-else novalidate @submit.prevent="askLink">
                        <p class="text-light">{{ $t('password.forgotHelp') }}</p>
                        <div class="mb-3">
                            <label for="email" class="form-label text-light fw-bolder fs-5">{{ $t('userForm.email') }}</label>
                            <input id="email" v-model.trim="inputs.email" type="email" class="form-control py-3" autocomplete="email" placeholder="name@example.com" :class="{'is-invalid' : v$.email.$error}" aria-describedby="emailErrors">
                            <div id="emailErrors">
                                <p v-for="error of v$.email.$errors" :key="error.$uid" class="bg-light text-dark rounded p-2 mt-2 mb-0">
                                    {{ $t(`errorMessages.${error.$message}`) }}
                                </p>
                            </div>
                        </div>
                        <div v-if="submitError" class="alert alert-danger" role="alert">
                            {{ $t(`errorMessages.${submitError}`) }}
                        </div>
                        <button type="submit" class="btn border-0 w-100 py-3 bg-primary text-light fw-bolder" :disabled="sending">{{ $t('password.sendLink') }}</button>
                    </form>
                    <p class="text-center mt-3 mb-0">
                        <RouterLink to="/authenticate" class="text-light">{{ $t('password.backToSignIn') }}</RouterLink>
                    </p>
                </div>
            </div>
        </div>
    </div>
</template>
