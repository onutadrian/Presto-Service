import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})

export class HeaderService {

  private selectedDate$: Subject<Date> = new Subject<Date>();
  selectedDate: Observable<Date> = this.selectedDate$.asObservable();
  constructor() {
  }


  set currentSelectedDate(date: Date) {
    this.selectedDate$.next(date);
  }
}
