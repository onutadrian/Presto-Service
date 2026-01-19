import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { DashboardRoutingModule } from './dashboard-routing.module';
import { DashboardComponent } from './dashboard.component';
import { TabViewModule } from 'primeng/tabview';
import { ButtonModule } from 'primeng/button';
import { ActivitiesComponent } from '@app/features/components/activities/activities.component';
import { WorkOrderCardComponent } from '@app/features/components/work-order-card/work-order-card.component';
import { AvatarModule } from 'primeng/avatar';
import { BadgeModule } from 'primeng/badge';
import { TeamComponent } from '@app/features/components/team/team.component';
import { MiniCalendarComponent } from '@app/features/components/mini-calendar/mini-calendar.component';
import { TranslateModule } from '@ngx-translate/core';
import { WoStatsCardComponent } from '@app/features/dashboard/wo-stats-card/wo-stats-card.component';
import { NoDataCardComponent } from '@app/features/dashboard/no-data-card/no-data-card.component';
import { EfficiencyComponent } from '@app/features/components/efficiency/efficiency.component';
import { BarChartComponent } from '@app/features/components/bar-chart/bar-chart.component';
import { SidebarModule } from 'primeng/sidebar';


@NgModule({
  declarations: [
    DashboardComponent
  ],
    imports: [
        CommonModule,
        TranslateModule,
        DashboardRoutingModule,
        TabViewModule,
        ButtonModule,
        ActivitiesComponent,
        WorkOrderCardComponent,
        AvatarModule,
        BadgeModule,
        TeamComponent,
        MiniCalendarComponent,
        WoStatsCardComponent,
        NoDataCardComponent,
        EfficiencyComponent,
        BarChartComponent,
        SidebarModule
    ]
})
export class DashboardModule { }
