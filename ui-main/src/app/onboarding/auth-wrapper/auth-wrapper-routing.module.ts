import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthWrapperComponent } from '@app/onboarding/auth-wrapper/auth-wrapper.component';

const routes: Routes = [
  {
    path: '',
    component: AuthWrapperComponent,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'login' },
      {
        path: 'login',
        loadComponent: () => import('@app/onboarding/auth-wrapper/login/login.component').then(mod => mod.LoginComponent)
      },
      {
        path: 'recovery',
        loadComponent: () => import('@app/onboarding/auth-wrapper/recovery/recovery.component').then(mod => mod.RecoveryComponent)
      }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class AuthWrapperRoutingModule {
}
