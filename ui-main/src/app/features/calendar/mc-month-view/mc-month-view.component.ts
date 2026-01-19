import { Component, inject, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ICalendarDay } from '@app/core/models/calendar/caledar-day.model';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-mc-month-view',
  standalone: true,
  imports: [CommonModule, TranslateModule],
  templateUrl: './mc-month-view.component.html',
  styleUrls: ['./mc-month-view.component.scss']
})
export class McMonthViewComponent {
  readonly ts = inject(TranslateService);
  readonly locale = this.ts.currentLang;
  @Input() organizedDates: ICalendarDay[][] = [];
}
