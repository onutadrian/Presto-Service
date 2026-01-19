import { NgModule } from '@angular/core';
import { CommonModule, NgOptimizedImage } from '@angular/common';

import { ReportsRoutingModule } from './reports-routing.module';
import { ReportsComponent } from './reports.component';
import { DropdownModule } from 'primeng/dropdown';
import { ReactiveFormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { TranslateModule } from '@ngx-translate/core';
import { CalendarModule } from 'primeng/calendar';
import { MultiSelectModule } from 'primeng/multiselect';
import { ToastModule } from 'primeng/toast';


@NgModule({
  declarations: [
    ReportsComponent
  ],
    imports: [
        CommonModule,
        ReportsRoutingModule,
        DropdownModule,
        ReactiveFormsModule,
        ButtonModule,
        TranslateModule,
        CalendarModule,
        NgOptimizedImage,
        MultiSelectModule,
        ToastModule
    ]
})
export class ReportsModule { }
