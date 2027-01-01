import { required, minLength, maxLength, helpers } from '@vuelidate/validators';

// Règles d'un nouveau mot de passe, pour l'inscription et le mot de passe oublié.
// L'API vérifie aussi de son côté (StrongPasswordValidator).
export const passwordRules = {
    required: helpers.withMessage('required', required),
    minLength: helpers.withMessage('minLength', minLength(8)),
    maxLength: helpers.withMessage('maxLength', maxLength(20)),
    hasUppercase: helpers.withMessage('hasUppercase', (value) => /[A-Z]/.test(value)),
    hasLowercase: helpers.withMessage('hasLowercase', (value) => /[a-z]/.test(value)),
    hasNumber: helpers.withMessage('hasNumber', (value) => /\d/.test(value)),
    hasSymbol: helpers.withMessage('hasSymbol', (value) => /[$@$!%*?&]/.test(value))
};
