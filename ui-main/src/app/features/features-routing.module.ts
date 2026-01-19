import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { FeaturesComponent } from './features.component';
import { UserRole } from '@app/core/enums/user-role.enum';
import { roleGuard } from '@app/core/guards/role/role.guard';

const routes: Routes = [
  {
    path: '',
    component: FeaturesComponent,
    children: [
      {path: '', pathMatch: 'full', redirectTo: 'dashboard'},
      {
        path: 'dashboard',
        canActivate: [roleGuard],
        data: {
          title: 'dashboard.title',
          displayDate: true,
          displayActivitiesToggle: true,
          role: [UserRole.Administrator,UserRole.Reception, UserRole.TeamLead]},
        loadChildren: () => import('./dashboard/dashboard.module').then(m => m.DashboardModule)
      },
      {
        path: 'work-orders',
        canActivate: [roleGuard],
        data: {title: 'work-orders.title', displayDate: false, role: [UserRole.Administrator, UserRole.Reception]},
        loadChildren: () => import('./work-orders/work-orders.module').then(m => m.WorkOrdersModule)
      },
      {
        path: 'calendar',
        canActivate: [roleGuard],
        data: {title: 'calendar.title', displayDate: false, role: [UserRole.Administrator]},
        loadChildren: () => import('./calendar/calendar.module').then(m => m.CalendarModule)
      },
      {
        path: 'users',
        canActivate: [roleGuard],
        data: {title: 'users.title', displayDate: false, role: [UserRole.Administrator, UserRole.TeamLead]},
        loadChildren: () => import('./users/users.module').then(m => m.UsersModule)
      },
      {
        path: 'reports',
        canActivate: [roleGuard],
        data: {title: 'reports.title', displayDate: false, role: [UserRole.Administrator]},
        loadChildren: () => import('./reports/reports.module').then(m => m.ReportsModule)
      },
      {
        path: 'settings',
        canActivate: [roleGuard],
        data: {title: 'settings.title', displayDate: false,  role: [UserRole.Administrator]},
        loadChildren: () => import('./settings/settings.module').then(m => m.SettingsModule)
      },
      {
        path: 'admin',
        canActivate: [roleGuard],
        data: {title: 'admin.title', displayDate: false, role: [UserRole.SuperAdmin]},
        loadChildren: () => import('./admin/admin.module').then(m => m.AdminModule)
      },
      {
        path: 'profile',
        data: {title: 'profile.title', displayDate: false},
        loadComponent: () => import('./profile/profile.component').then(c => c.ProfileComponent)
      },
    ]
  }

];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class FeaturesRoutingModule {
}
