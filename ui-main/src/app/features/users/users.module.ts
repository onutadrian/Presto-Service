import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { UsersRoutingModule } from './users-routing.module';
import { UsersComponent } from './users.component';
import { TableModule } from 'primeng/table';
import { AvatarModule } from 'primeng/avatar';
import { ButtonModule } from 'primeng/button';
import { TooltipModule } from 'primeng/tooltip';
import { TieredMenuModule } from 'primeng/tieredmenu';
import { RolePipeModule } from '@app/core/pipes/role-pipe/role-pipe.module';
import { TranslateModule } from '@ngx-translate/core';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ToastModule } from 'primeng/toast';
import { ProductivityPipe } from '@app/core/pipes/productivity/productivity-pipe.pipe';
import { UserStatusPipe } from '@app/core/pipes/user-status/user-status.pipe';


@NgModule({
  declarations: [
    UsersComponent
  ],
  imports: [
    CommonModule,
    UsersRoutingModule,
    TableModule,
    AvatarModule,
    ButtonModule,
    TooltipModule,
    TieredMenuModule,
    RolePipeModule,
    TranslateModule,
    ConfirmDialogModule,
    ToastModule,
    ProductivityPipe,
    UserStatusPipe
  ]
})
export class UsersModule { }
