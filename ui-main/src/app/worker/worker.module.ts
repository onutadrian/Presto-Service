import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { WorkerRoutingModule } from './worker-routing.module';
import { WorkerComponent } from './worker.component';
import { ToastModule } from 'primeng/toast';
import { ButtonModule } from 'primeng/button';
import { BarChartComponent } from '@app/features/components/bar-chart/bar-chart.component';
import { EfficiencyComponent } from '@app/features/components/efficiency/efficiency.component';
import { TabViewModule } from 'primeng/tabview';
import { TranslateModule } from '@ngx-translate/core';
import { ScrollPanelModule } from 'primeng/scrollpanel';
import { AnimateOnScrollModule } from 'primeng/animateonscroll';
import { AnimateModule } from 'primeng/animate';


@NgModule({
  declarations: [
    WorkerComponent
  ],
    imports: [
        CommonModule,
        WorkerRoutingModule,
        ToastModule,
        ButtonModule,
        BarChartComponent,
        EfficiencyComponent,
        TabViewModule,
        TranslateModule,
        ScrollPanelModule,
        AnimateOnScrollModule,
        AnimateModule
    ]
})
export class WorkerModule { }
