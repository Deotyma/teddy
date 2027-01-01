const messages = {
    home: {
        find:"Find",
        toy: "a perfect toy",
        for: "for your child.",
        description: "Here everyone can find, exchange, buy, sell or donate toys, books and educational material for children with special needs and not only.",
        register: "Register",
        new: "A new annonces"
    },
    userForm:{
        firstName:"First name",
        lastName:"Last name",
        email:"Email",
        password:"Password",
        repeatPassword:"Repeat password",
        showPassword:"Show password",
        hidePassword:"Hide password",
        nickName:"Nick name"
    },
    password:{
        forgot:'Forgot your password?',
        forgotHelp:'Enter the email of your account. You will receive a link to choose a new password.',
        sendLink:'Send me the link',
        sent:'If an account exists for {email}, an email is on its way.',
        sentHelp:'The link works for 30 minutes. If you see nothing, check your spam folder.',
        backToSignIn:'Back to sign in',
        new:'New password',
        rules:'8 to 20 characters, with an uppercase letter, a lowercase letter, a number and a symbol ($ {\'@\'} ! % * ? &).',
        save:'Save the password',
        changed:'Your password has been changed. You can sign in.',
        askAgain:'Ask for a new link'
    },
    errorMessages: {
        required: 'This field is required.',
        email: 'This email address is not valid.',
        minLength: 'The password must be at least 8 characters long.',
        maxLength: 'The password cannot exceed 20 characters.',
        hasUppercase: 'The password must contain at least one uppercase letter.',
        hasLowercase: 'The password must contain at least one lowercase letter.',
        hasNumber: 'The password must contain at least one number.',
        hasSymbol: 'The password must contain at least one symbol.',
        badCredentials: 'Wrong email or password.',
        tooManyAttempts: 'Too many attempts. Try again in 15 minutes.',
        serverError: 'Unable to sign in right now. Try again later.',
        repeatPassword:'The two passwords do not match.',
        mailFailed:'The email cannot be sent right now. Try again later.',
        linkRefused:'This link has expired or has already been used.',
        passwordFailed:'The password could not be changed. Try again later.',
        accountExists:'This email or nick name is already in use.',
        signUpFailed:'Registration failed. Please try again later.',
        signInRequired:'Your session has expired. Please sign in again.',
        cityNotFound:'Town not found. Enter the zip code, then choose a town from the list.',
        cityServiceDown:'The town cannot be checked right now. Please try again later.',
        annonceInvalid:'Check that every field is filled in and that the photo is a JPEG, PNG or GIF (1 MB maximum).',
        annonceFailed:'The annonce could not be created. Please try again later.',
        listsFailed:'The categories, sharing methods and skills could not be loaded.'
      },
      annonce:{
        see: 'See'
      }, 
      skills:{
        legend:'Skills practised (1 to 3)',
        help:'Choose at least one skill, three at most.'
      },
      search:{
        text:'What are you looking for?',
        submit:'Search',
        reset:'Clear the search',
        town:'Town or zip code',
        method:'Type of annonce',
        allMethods:'All types of annonce',
        category:'Type of item',
        allCategories:'All types of item',
        skill:'Skill to practise',
        allSkills:'All skills',
        found:'No annonce found. | 1 annonce found. | {count} annonces found.',
        failed:'The search is not working right now. Try again later.',
        methods:{
          looking_for:'Looking for',
          exchange:'Exchange',
          give:'Donation',
          sell:'Sale'
        },
        categories:{
          book:'Books',
          toy:'Toys',
          educational_material:'Educational material',
          sport_material:'Sports equipment'
        }
      },
      formAnnonce:{
        noCity:'No town found for this zip code.',
        signIn:'Sign in',
        retry:'Try again',
        create:'Create your annonce',
        title:'Title',
        text: 'Annonce text',
        photo: 'Photo',
        zipCode:"Zip code",
        cityCode:"Town",
        photoInstructions:"Must be JPEG, PNG or GIF, and not exceed 1MB."
      },
    user:{
      hello:"Hello",
      info: 'Personnal information',
      firstName:"First name",
      lastName:"Last name",
      email:"Email",
      nickName:"Nick name",
      createAnnonce:'Create an annonce'

    }
} 

export default messages