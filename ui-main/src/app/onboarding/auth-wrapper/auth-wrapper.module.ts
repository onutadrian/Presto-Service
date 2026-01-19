import { NgModule } from '@angular/core';
import { CommonModule, NgOptimizedImage } from '@angular/common';

import { AuthWrapperRoutingModule } from './auth-wrapper-routing.module';
import { AuthWrapperComponent } from './auth-wrapper.component';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { ReactiveFormsModule } from '@angular/forms';
import { ToastModule } from 'primeng/toast';
import { TranslateModule } from '@ngx-translate/core';


@NgModule({
  declarations: [
    AuthWrapperComponent
  ],
  imports: [
    CommonModule,
    AuthWrapperRoutingModule,
    ButtonModule,
    InputTextModule,
    PasswordModule,
    ReactiveFormsModule,
    ToastModule,
    TranslateModule,
    NgOptimizedImage
  ]
})
export class AuthWrapperModule { }
