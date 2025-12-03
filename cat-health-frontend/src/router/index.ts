import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/breeds',
    name: 'BreedList',
    component: () => import('@/views/breed/BreedList.vue')
  },
  {
    path: '/breeds/:id',
    name: 'BreedDetail',
    component: () => import('@/views/breed/BreedDetail.vue')
  },
  {
    path: '/diseases',
    name: 'DiseaseList',
    component: () => import('@/views/disease/DiseaseList.vue')
  },
  {
    path: '/diseases/:id',
    name: 'DiseaseDetail',
    component: () => import('@/views/disease/DiseaseDetail.vue')
  },
  {
    path: '/3d-view',
    name: 'CatAnatomy3D',
    component: () => import('@/views/3d/CatAnatomy3D.vue')
  },
  {
    path: '/profiles',
    name: 'ProfileList',
    component: () => import('@/views/profiles/ProfileList.vue')
  },
  {
    path: '/profiles/add',
    name: 'ProfileAdd',
    component: () => import('@/views/profiles/ProfileAdd.vue')
  },
  {
    path: '/profiles/edit/:id',
    name: 'ProfileEdit',
    component: () => import('@/views/profiles/ProfileAdd.vue')
  },
  {
    path: '/profiles/:id',
    name: 'ProfileDetail',
    component: () => import('@/views/profiles/ProfileDetail.vue')
  },
  {
    path: '/profiles/:id/vaccines',
    name: 'VaccineRecords',
    component: () => import('@/views/profiles/VaccineRecords.vue')
  },
  {
    path: '/profiles/:id/medical',
    name: 'MedicalRecords',
    component: () => import('@/views/profiles/MedicalRecords.vue')
  },
  {
    path: '/profiles/:id/weight',
    name: 'WeightRecords',
    component: () => import('@/views/profiles/WeightRecords.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
