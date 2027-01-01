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
        showPassword:"Afficher le mot de passe",
        hidePassword:"Masquer le mot de passe",
        nickName:"Pseudonyme"
    },
    password:{
        forgot:'Mot de passe oublié ?',
        forgotHelp:'Indiquez l\'e-mail de votre compte. Vous recevrez un lien pour choisir un nouveau mot de passe.',
        sendLink:'Recevoir le lien',
        sent:'Si un compte existe avec l\'adresse {email}, un e-mail vient de partir.',
        sentHelp:'Le lien marche pendant 30 minutes. Si vous ne voyez rien, regardez dans les courriers indésirables.',
        backToSignIn:'Revenir à la connexion',
        new:'Nouveau mot de passe',
        rules:'De 8 à 20 caractères, avec une majuscule, une minuscule, un chiffre et un symbole ($ {\'@\'} ! % * ? &).',
        save:'Enregistrer le mot de passe',
        changed:'Votre mot de passe est changé. Vous pouvez vous connecter.',
        askAgain:'Demander un nouveau lien'
    },
    errorMessages: {
        required: 'Ce champ est requis.',
        email: 'L\'adresse e-mail n\'est pas valide.',
        minLength: 'Le mot de passe doit contenir au moins 8 caractères.',
        maxLength: 'Le mot de passe ne peut pas dépasser 20 caractères.',
        hasUppercase: 'Le mot de passe doit contenir au moins une lettre majuscule.',
        hasLowercase: 'Le mot de passe doit contenir au moins une lettre minuscule.',
        hasNumber: 'Le mot de passe doit contenir au moins un chiffre.',
        hasSymbol: 'Le mot de passe doit contenir au moins un symbole.',
        badCredentials: 'E-mail ou mot de passe incorrect.',
        tooManyAttempts: 'Trop d\'essais. Réessayez dans 15 minutes.',
        serverError: 'Connexion impossible pour le moment. Réessayez plus tard.',
        repeatPassword:'Les deux mots de passe ne sont pas identiques.',
        mailFailed:'L\'e-mail ne peut pas partir pour le moment. Réessayez plus tard.',
        linkRefused:'Ce lien a expiré ou a déjà servi.',
        passwordFailed:'Le mot de passe n\'a pas pu être changé. Réessayez plus tard.',
        accountExists:'Cet e-mail ou ce pseudonyme est déjà utilisé.',
        signUpFailed:'L\'inscription a échoué. Veuillez réessayer plus tard.',
        signInRequired:'Votre session a expiré. Veuillez vous reconnecter.',
        cityNotFound:'Ville introuvable. Saisissez le code postal, puis choisissez une ville dans la liste.',
        cityServiceDown:'La ville ne peut pas être vérifiée pour le moment. Veuillez réessayer plus tard.',
        annonceInvalid:'Vérifiez que tous les champs sont remplis et que la photo est au format JPEG, PNG ou GIF (1 Mo maximum).',
        annonceFailed:'L\'annonce n\'a pas pu être créée. Veuillez réessayer plus tard.',
        listsFailed:'Les catégories, les méthodes de partage et les compétences n\'ont pas pu être chargées.'
      },
      annonce:{
        see: 'Voir'
      },
      skills:{
        legend:'Compétences travaillées (1 à 3)',
        help:'Choisissez au moins une compétence, trois au maximum.'
      },
      search:{
        text:'Que cherchez-vous ?',
        submit:'Chercher',
        reset:'Effacer la recherche',
        town:'Ville ou code postal',
        method:"Type d'annonce",
        allMethods:"Tous les types d'annonce",
        category:"Type d'objet",
        allCategories:"Tous les types d'objet",
        skill:'Compétence à travailler',
        allSkills:'Toutes les compétences',
        found:'Aucune annonce trouvée. | 1 annonce trouvée. | {count} annonces trouvées.',
        failed:'La recherche ne marche pas pour le moment. Réessayez plus tard.',
        methods:{
          looking_for:'Recherche',
          exchange:'Échange',
          give:'Don',
          sell:'Vente'
        },
        categories:{
          book:'Livres',
          toy:'Jouets',
          educational_material:'Matériel éducatif',
          sport_material:'Matériel de sport'
        }
      },
      formAnnonce:{
        noCity:'Aucune ville trouvée pour ce code postal.',
        signIn:'Se connecter',
        retry:'Réessayer',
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