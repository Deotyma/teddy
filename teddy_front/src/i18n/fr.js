const messages = {
    home: {
        find:"Trouvez",
        toy: "un jouet ideal",
        for: "pour ton enfant.",
        description: "Ici chaqun peut trouver, echanger, acheter, vendre ou donner les jouets, livres et materiel éducatif pour les enfants avec des besoins spécifiques et non seulement.",
        register:"S'inscrire",
        new:"Les nouveaux annonces"
    },
    userForm:{
        firstName:"Prènom",
        lastName:"Nom",
        email:"Email",
        password:"Mot de passe",
        repeatPassword:"Confirmer le mot de passe",
        nickName:"Pseudonyme"
    },
    errorMessages: {
        required: 'Ce champ est requis.',
        minLength: 'Le mot de passe doit contenir au moins 8 caractères.',
        maxLength: 'Le mot de passe ne peut pas dépasser 20 caractères.',
        hasUppercase: 'Le mot de passe doit contenir au moins une lettre majuscule.',
        hasLowercase: 'Le mot de passe doit contenir au moins une lettre minuscule.',
        hasNumber: 'Le mot de passe doit contenir au moins un chiffre.',
        hasSymbol: 'Le mot de passe doit contenir au moins un symbole.',
        badCredentials: 'E-mail ou mot de passe incorrect.',
        tooManyAttempts: 'Trop d\'essais. Réessayez dans 15 minutes.',
        serverError: 'Connexion impossible pour le moment. Réessayez plus tard.',
        repeatPassword:'Il y a la difference entre deux mots de pass'
      },
      annonce:{
        see: 'Voir'
      },
      formAnnonce:{
        create:'Créez votre annonce',
        title:'Titre',
        text: 'Text de l\'annonce',
        photo: 'Photo',
        zipCode:"Code postal",
        cityCode:"Ville",
        photoInstructions:"Le format de ficher doit avoir unde format suivant: JPEG, PNG ou GIF, et ne pas depasser 1MB."
      },
    user:{
      hello:'Bienvenue',
      info: 'Les informations personelles',
      firstName:"Prènom",
      lastName:"Nom",
      email:"Email",
      nickName:'Pseudonyme',
      createAnnonce:'Créer une annonce'

    }
} 

export default messages