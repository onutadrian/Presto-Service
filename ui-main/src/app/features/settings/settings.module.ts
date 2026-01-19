import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { SettingsRoutingModule } from './settings-routing.module';
import { SettingsComponent } from './settings.component';
import { TabViewModule } from 'primeng/tabview';
import { ButtonModule } from 'primeng/button';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { DividerModule } from 'primeng/divider';
import { InputMaskModule } from 'primeng/inputmask';
import { TranslateModule } from '@ngx-translate/core';
import { SelectButtonModule } from 'primeng/selectbutton';
import { ToastModule } from 'primeng/toast';
import { AvatarModule } from 'primeng/avatar';
import { DropdownModule } from 'primeng/dropdown';


@NgModule({
  declarations: [
    SettingsComponent
  ],
    imports: [
        CommonModule,
        SettingsRoutingModule,
        TabViewModule,
        ButtonModule,
        FormsModule,
        InputTextModule,
        ReactiveFormsModule,
        PasswordModule,
        InputTextareaModule,
        DividerModule,
        InputMaskModule,
        TranslateModule,
        SelectButtonModule,
        ToastModule,
        AvatarModule,
        DropdownModule
    ]
})
export class SettingsModule { }
