import { Component, inject, OnInit } from '@angular/core';
import { CalendarService } from '@app/core/services/calendar/calendar.service';
import { HttpParams } from '@angular/common/http';
import { format } from 'date-fns';
import { ICalendarDay } from '@app/core/models/calendar/caledar-day.model';
import { environment } from '@env/environment';
import { Priority } from '@app/core/enums/priority.enum';
import { TranslateService } from '@ngx-translate/core';


@Component({
  selector: 'app-calendar',
  templateUrl: './calendar.component.html',
})
export class CalendarComponent implements OnInit {
  protected readonly Priority = Priority;
  readonly ts = inject(TranslateService);
  readonly locale = this.ts.currentLang;
  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  selectedDate = new Date();
  startDate: Date | undefined;
  endDate: Date | undefined;
  currentWeekStart: Date | undefined;
  currentWeekEnd: Date | undefined;
  currentWeekDays: Date[] = []; // Array to hold the current week's days
  currentMonthDays: ICalendarDay[] = [];

  organizedDates: ICalendarDay[][] = [];

  workOrdersByWeek: ICalendarDay[] = []
  workOrdersByDay: ICalendarDay | undefined;

  calendarView: 'week' | 'month' = 'week';
  priority: 'URGENT' | 'NORMAL' | undefined;

  constructor(
    private calendarService: CalendarService
  ) {
  }

  ngOnInit(): void {
    this.updateDate();
    this.calculateCurrentWeek();
    this.calculateCurrentMonth()

  }

  updateDate() {
    this.startDate = new Date(this.selectedDate);
    this.endDate = new Date(this.selectedDate);
    this.endDate.setDate(this.startDate.getDate() + 6);
  }

  filterWorkOrderByPriority(priority?: 'URGENT' | 'NORMAL'): void {
    this.priority = priority;
    let params = new HttpParams();
    if (priority) {
      params = params.append('priority', priority);
    }
    params = params
      .append('startDate', format(this.currentWeekStart!, 'yyyy-MM-dd'))
      .append('endDate', format(this.currentWeekEnd!, 'yyyy-MM-dd'))

    this.calendarService.getCalendarWeekView(params).subscribe({
      next: (response: ICalendarDay[]): void => {
        this.workOrdersByWeek = response;
        this.workOrdersByDay = response.filter((cd: ICalendarDay) =>
          cd.date.toString() === format(this.selectedDate, 'yyyy-MM-dd'))[0];
      }
    })
  }


  calculateCurrentWeek(today = new Date()) {
    const dayOfWeek = today.getDay();
    const diff = today.getDate() - dayOfWeek + (dayOfWeek === 0 ? -6 : 1); // Adjust for Sunday
    this.currentWeekStart = new Date(today.setDate(diff));
    this.currentWeekEnd = new Date(this.currentWeekStart);
    this.currentWeekEnd.setDate(this.currentWeekStart.getDate() + 6);

    // Generate an array of Date objects for the current week
    this.currentWeekDays = [];
    for (let i = 0; i < 7; i++) {
      const currentDay = new Date(this.currentWeekStart);
      currentDay.setDate(this.currentWeekStart.getDate() + i);
      this.currentWeekDays.push(currentDay);
    }

    let params = new HttpParams()
      .append('startDate', format(this.currentWeekStart!, 'yyyy-MM-dd'))
      .append('endDate', format(this.currentWeekEnd!, 'yyyy-MM-dd'));
    if (this.priority) {
      params = params.append('priority', this.priority);
    }
    this.calendarService.getCalendarWeekView(params).subscribe({
      next: (response: ICalendarDay[]): void => {
        this.workOrdersByWeek = response;
        this.workOrdersByDay = response.filter((cd: ICalendarDay) =>
          cd.date.toString() === format(this.selectedDate, 'yyyy-MM-dd'))[0];
      }
    })
  }

  calculateCurrentMonth(): void {
    const currentDate = new Date();
    const year = currentDate.getFullYear();
    const month = currentDate.getMonth(); // 0-indexed (0 = January, 1 = February, ...)

    const firstDateOfMonth = new Date(year, month, 1);
    const lastDateOfMonth = new Date(year, month + 1, 0);

    const params = new HttpParams()
      .append('startDate', format(firstDateOfMonth, 'yyyy-MM-dd'))
      .append('endDate', format(lastDateOfMonth, 'yyyy-MM-dd'))
    this.calendarService.getCalendarMonthView(params).subscribe({
      next: (response: ICalendarDay[]): void => {
        this.currentMonthDays = response;
        const lastRowLength = (this.currentMonthDays!.length % 7) || 7;
        const daysFromNextMonth = 7 - lastRowLength;

        for (let day = 1; day <= daysFromNextMonth; day++) {
          const date = new Date(year, month + 1, day);
          this.currentMonthDays!.push({date: date, count: null});
        }

        this.organizedDates = this.chunkArray(this.currentMonthDays!, 7);
      }
    })
  }


  chunkArray(array: any[], size: number): any[] {
    const chunkedArray = [];
    for (let i = 0; i < array.length; i += size) {
      chunkedArray.push(array.slice(i, i + size));
    }
    return chunkedArray;
  }

  previousWeek() {
    // @ts-ignore
    this.startDate.setDate(this.startDate.getDate() - 7);
    // @ts-ignore
    this.endDate.setDate(this.endDate.getDate() - 7);
    // @ts-ignore
    this.selectedDate = this.startDate.toISOString().split('T')[0];
    this.calculateCurrentWeek(this.startDate);
  }

  nextWeek() {
    // @ts-ignore
    this.startDate.setDate(this.startDate.getDate() + 7);
    // @ts-ignore
    this.endDate.setDate(this.endDate.getDate() + 7);
    // @ts-ignore
    this.selectedDate = this.startDate.toISOString().split('T')[0];
    this.calculateCurrentWeek(this.startDate);
  }

  onCalendarDateChange(date: Date) {
    let params = new HttpParams()
      .append('startDate', format(date, 'yyyy-MM-dd'))
      .append('endDate', format(date, 'yyyy-MM-dd'));
    this.calendarService.getCalendarWeekView(params).subscribe({
      next: (response: ICalendarDay[]): void => {
        this.workOrdersByDay = response.filter((cd: ICalendarDay) =>
          cd.date.toString() === format(date, 'yyyy-MM-dd'))[0];
      }
    })
  }
}
