import { Routes } from '@angular/router';

import { AuthorizePageComponent } from './features/authorize/authorize-page.component';
import { DashboardPageComponent } from './features/dashboard/dashboard-page.component';
import { TransactionsPageComponent } from './features/transactions/transactions-page.component';

export const routes: Routes = [
  {
    path: '',
    component: DashboardPageComponent,
    title: 'Overview | Card Transactions Service'
  },
  {
    path: 'authorize',
    component: AuthorizePageComponent,
    title: 'Authorize Transaction | Card Transactions Service'
  },
  {
    path: 'transactions',
    component: TransactionsPageComponent,
    title: 'Transaction History | Card Transactions Service'
  },
  {
    path: '**',
    redirectTo: ''
  }
];
