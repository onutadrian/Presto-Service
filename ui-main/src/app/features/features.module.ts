import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { FeaturesRoutingModule } from './features-routing.module';
import { FeaturesComponent } from './features.component';
import { SidebarComponent } from '@app/features/components/sidebar/sidebar.component';
import { RippleModule } from 'primeng/ripple';
import { StyleClassModule } from 'primeng/styleclass';
import { InputTextModule } from 'primeng/inputtext';
import { BadgeModule } from 'primeng/badge';
import { SidebarModule } from 'primeng/sidebar';
import { WorkOrderDetailsComponent } from '@app/features/components/work-order-details/work-order-details.component';
import { HeaderComponent } from '@app/features/components/header/header.component';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';


@NgModule({
  declarations: [
    FeaturesComponent
  ],
  exports: [
  ],
  imports: [
    CommonModule,
    FeaturesRoutingModule,
    SidebarComponent,
    RippleModule,
    StyleClassModule,
    InputTextModule,
    BadgeModule,
    SidebarModule,
    WorkOrderDetailsComponent,
    HeaderComponent,
    ToastModule,
    ConfirmDialogModule
  ]
})
export class FeaturesModule { }
