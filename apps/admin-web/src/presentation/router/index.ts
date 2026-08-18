import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from 'vue-router';

import type { AdminSessionStore } from '../stores/admin-session.store';
import AdminShell from '@/presentation/layouts/AdminShell.vue';

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/presentation/pages/AdminLoginPage.vue'),
    meta: { title: '管理身份验证', eyebrow: 'SECURE ACCESS' },
  },
  {
    path: '/',
    component: AdminShell,
    meta: { title: '管理工作台', requiresAuth: true },
    children: [
      {
        path: '',
        name: 'dashboard',
        component: () => import('@/presentation/pages/AdminDashboardPage.vue'),
        meta: {
          title: '首页',
          eyebrow: 'MINGMING HOME',
          requiresAuth: true,
        },
      },
      {
        path: 'medical-terms',
        name: 'medical-terms',
        component: () => import('@/presentation/pages/MedicalTermsPage.vue'),
        meta: {
          title: '规范医学词条',
          eyebrow: 'CANONICAL MEDICAL TERMS',
          requiresAuth: true,
        },
      },
      {
        path: 'medical-departments',
        name: 'medical-departments',
        component: () => import('@/presentation/pages/MedicalDepartmentsPage.vue'),
        meta: {
          title: '医学科室词库',
          eyebrow: 'MEDICAL DEPARTMENT TAXONOMY',
          requiresAuth: true,
        },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/presentation/pages/NotFoundPage.vue'),
    meta: { title: '页面不存在', eyebrow: 'NOT FOUND' },
  },
] satisfies readonly RouteRecordRaw[];

/**
 * Creates the type-safe administration router and protects internal medical content routes.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export function createAdminRouter(session: AdminSessionStore) {
  const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes,
    scrollBehavior: () => ({ top: 0 }),
  });

  router.beforeEach((to) => {
    if (to.meta.requiresAuth && !session.connected.value) {
      return {
        name: 'login',
        query: { redirect: to.fullPath },
      };
    }
    if (to.name === 'login' && session.connected.value) {
      return { name: 'dashboard' };
    }
    return true;
  });

  return router;
}
