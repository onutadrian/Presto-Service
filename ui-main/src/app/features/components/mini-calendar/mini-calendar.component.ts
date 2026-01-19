import { Component, EventEmitter, inject, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import {
  addDays,
  addWeeks,
  endOfWeek,
  isAfter,
  isSameDay,
  startOfDay,
  startOfWeek, subWeeks
} from 'date-fns';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-mini-calendar',
  standalone: true,
  imports: [CommonModule, ButtonModule],
  templateUrl: './mini-calendar.component.html',
  styleUrls: ['./mini-calendar.component.scss']
})
export class MiniCalendarComponent implements OnInit {
  @Output() onDateChange: EventEmitter<Date> = new EventEmitter<Date>()
  readonly ts = inject(TranslateService);
  readonly locale = this.ts.currentLang;
  selectedDate = new Date();
  startDate: Date | undefined;
  endDate: Date | undefined;
  currentWeekStart: Date | undefined;
  currentWeekEnd: Date | undefined;
  currentWeekDays: Date[] | undefined; // Array to hold the current week's days

  disableNextWeek: boolean = true;


  ngOnInit() {
    this.updateDate();
    this.calculateCurrentWeek();
  }


  updateDate() {
    this.startDate = new Date(this.selectedDate);
    this.endDate = new Date(this.selectedDate);
    this.endDate.setDate(this.startDate.getDate() + 6);
  }


  calculateCurrentWeek(today = new Date()) {
    this.currentWeekStart = startOfWeek(today, {weekStartsOn: 1});
    this.currentWeekEnd = endOfWeek(this.currentWeekStart, {weekStartsOn: 1});
    this.disableNextWeek = this.isNextWeekDisabled();

    // Generate an array of Date objects for the current week
    this.currentWeekDays = [];
    for (let i = 0; i < 7; i++) {
      const currentDay = addDays(this.currentWeekStart, i);
      this.currentWeekDays.push(currentDay);
    }
    isSameDay(new Date(), this.selectedDate);
  }

  previousWeek() {
    this.startDate = subWeeks(this.startDate!, 1);
    this.endDate = subWeeks(this.endDate!, 1);
    // this.selectedDate = startOfDay(this.startDate);
    this.calculateCurrentWeek(this.startDate);
  }

  nextWeek() {
    this.startDate = addWeeks(this.startDate!, 1);
    this.endDate = addWeeks(this.endDate!, 1);
    // this.selectedDate = startOfDay(this.startDate);

    this.calculateCurrentWeek(this.startDate);
  }

  isDateSelected(date: Date): boolean {
    return this.selectedDate !== null && isSameDay(date, this.selectedDate);
  }

  isDateSelectedAfter(date: Date = new Date()): boolean {
    const today = startOfDay(new Date());
    return isAfter(date, today);
  }

  isNextWeekDisabled(): boolean {
    const nextWeekStartDate = addWeeks(this.currentWeekStart!, 1);
    const today = startOfDay(new Date());
    return isAfter(nextWeekStartDate, today);
  }

  selectDate(day: Date): void {
    this.selectedDate = day;
    this.onDateChange.emit(day);
  }
}
