import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { WorkOrdersRoutingModule } from './work-orders-routing.module';
import { WorkOrdersComponent } from './work-orders.component';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { WorkOrderCardComponent } from '@app/features/components/work-order-card/work-order-card.component';
import { TabViewModule } from 'primeng/tabview';
import { AvatarModule } from 'primeng/avatar';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { WorkOrdersTableComponent } from '@app/features/work-orders/work-orders-table/work-orders-table.component';
import { SkeletonModule } from 'primeng/skeleton';
import { InfiniteScrollDirective } from '@app/core/directives/infinite-scroll.directive';
import { TooltipModule } from 'primeng/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { SidebarModule } from 'primeng/sidebar';
import { MultiSelectModule } from 'primeng/multiselect';
import { PaginatorModule } from 'primeng/paginator';
import { ReactiveFormsModule } from '@angular/forms';
import { CheckboxModule } from 'primeng/checkbox';
import { RadioButtonModule } from 'primeng/radiobutton';
import { InputTextModule } from 'primeng/inputtext';
import { BadgeModule } from 'primeng/badge';


@NgModule({
  declarations: [
    WorkOrdersComponent
  ],
  imports: [
    CommonModule,
    WorkOrdersRoutingModule,
    ButtonModule,
    CardModule,
    WorkOrderCardComponent,
    TabViewModule,
    AvatarModule,
    TableModule,
    TagModule,
    WorkOrdersTableComponent,
    SkeletonModule,
    InfiniteScrollDirective,
    TooltipModule,
    TranslateModule,
    ConfirmDialogModule,
    SidebarModule,
    MultiSelectModule,
    PaginatorModule,
    ReactiveFormsModule,
    CheckboxModule,
    RadioButtonModule,
    InputTextModule,
    BadgeModule
  ]
})
export class WorkOrdersModule { }
