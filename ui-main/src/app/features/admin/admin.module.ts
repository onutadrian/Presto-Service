import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { AdminRoutingModule } from './admin-routing.module';
import { AdminComponent } from './admin.component';
import { AvatarModule } from 'primeng/avatar';
import { ButtonModule } from 'primeng/button';
import { ProductivityPipe } from '@app/core/pipes/productivity/productivity-pipe.pipe';
import { RolePipeModule } from '@app/core/pipes/role-pipe/role-pipe.module';
import { SharedModule } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { TieredMenuModule } from 'primeng/tieredmenu';
import { TranslateModule } from '@ngx-translate/core';
import { UserStatusPipe } from '@app/core/pipes/user-status/user-status.pipe';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';


@NgModule({
  declarations: [
    AdminComponent
  ],
  imports: [
    CommonModule,
    AdminRoutingModule,
    AvatarModule,
    ButtonModule,
    ProductivityPipe,
    RolePipeModule,
    SharedModule,
    UserStatusPipe,
    TableModule,
    TieredMenuModule,
    TranslateModule,
    ToastModule,
    ConfirmDialogModule
  ]
})
export class AdminModule { }
