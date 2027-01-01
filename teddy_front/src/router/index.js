import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  scrollBehavior(to, from, savedPosition) {
    return savedPosition || (to.hash && to.name !== 'resetPassword' ? { el: to.hash } : { top: 0 })
  },
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView
    },
    {
      path: '/annonces-map',
      name: 'annonces-map',
      component:()=>import ('../views/AllAnnoncesMap.vue')
    },
    {
      path: '/authenticate',
      name: 'authenticate',
      component:()=>import ('../views/SignIn.vue')
    },
    {
      path: '/register',
      name: 'register',
      component:()=>import ('../views/SignUp.vue')
    },
    {
      path: '/mot-de-passe-oublie',
      name: 'forgotPassword',
      component:()=>import ('../views/ForgotPassword.vue')
    },
    {
      // Adresse du lien envoyé par l'API (AccountMailer) : la changer aux deux endroits
      path: '/nouveau-mot-de-passe',
      name: 'resetPassword',
      component:()=>import ('../views/ResetPassword.vue')
    },
    {
      path: '/users/:id',
      name: 'user',
      component:()=>import ('../views/User.vue')
    },
    {
      path: '/create',
      name: 'create',
      component:()=>import ('../views/CreateAnnonce.vue')
    },

    {
      path: '/annonce-detail/update/:id',
      name: 'update',
      component:()=>import ('../views/UpdateAnnonce.vue')
    },
    
    {
      path: '/annonce-detail/:id',
      name: 'annonceDetail',
      component: () => import('../components/AnnonceDetail.vue')
    },
    {
      path: '/mentions-legales',
      name: 'legalNotice',
      component: () => import('../views/LegalNotice.vue')
    },
    {
      path: '/confidentialite',
      name: 'privacy',
      component: () => import('../views/PrivacyPolicy.vue')
    },
    {
      path: '/regles',
      name: 'rules',
      component: () => import('../views/SiteRules.vue')
    }

  ]
})

export default router
