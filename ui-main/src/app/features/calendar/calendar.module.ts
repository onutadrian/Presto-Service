import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { CalendarRoutingModule } from './calendar-routing.module';
import { CalendarComponent } from './calendar.component';
import { ButtonModule } from 'primeng/button';
import { AvatarModule } from 'primeng/avatar';
import { AvatarGroupModule } from 'primeng/avatargroup';
import { McMonthViewComponent } from '@app/features/calendar/mc-month-view/mc-month-view.component';
import { McWeekViewComponent } from '@app/features/calendar/mc-week-view/mc-week-view.component';
import { TranslateModule } from '@ngx-translate/core';
import { MiniCalendarComponent } from '@app/features/components/mini-calendar/mini-calendar.component';
import { TooltipModule } from 'primeng/tooltip';
import { McDayViewComponent } from '@app/features/calendar/mc-day-view/mc-day-view.component';


@NgModule({
  declarations: [
    CalendarComponent
  ],
  imports: [
    CommonModule,
    CalendarRoutingModule,
    ButtonModule,
    AvatarModule,
    AvatarGroupModule,
    McMonthViewComponent,
    McWeekViewComponent,
    TranslateModule,
    MiniCalendarComponent,
    TooltipModule,
    McDayViewComponent
  ]
})
export class CalendarModule { }
