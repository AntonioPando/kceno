import { Routes } from '@angular/router';
import { autenticadoGuard, invitadoGuard } from './core/guards';
import { Layout } from './layout/layout';

export const routes: Routes = [
  {
    path: 'login',
    title: 'Iniciar sesión · Kceno',
    canActivate: [invitadoGuard],
    loadComponent: () => import('./auth/login').then((m) => m.Login),
  },
  {
    path: 'registro',
    title: 'Crear cuenta · Kceno',
    canActivate: [invitadoGuard],
    loadComponent: () => import('./auth/registro').then((m) => m.Registro),
  },
  {
    path: '',
    component: Layout,
    canActivate: [autenticadoGuard],
    canActivateChild: [autenticadoGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'despensa' },
      {
        path: 'despensa',
        title: 'Despensa · Kceno',
        loadComponent: () => import('./despensa/despensa').then((m) => m.Despensa),
      },
      {
        path: 'ubicaciones',
        title: 'Ubicaciones · Kceno',
        loadComponent: () => import('./ubicaciones/ubicaciones').then((m) => m.Ubicaciones),
      },
      {
        path: 'listas',
        title: 'Listas de la compra · Kceno',
        loadComponent: () => import('./compras/listas').then((m) => m.Listas),
      },
      {
        path: 'listas/:id',
        title: 'Lista de la compra · Kceno',
        loadComponent: () => import('./compras/lista-detalle').then((m) => m.ListaDetalle),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
