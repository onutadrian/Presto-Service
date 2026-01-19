import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';
import { ICalendarDay } from '@app/core/models/calendar/caledar-day.model';

@Injectable({
  providedIn: 'root'
})

export class CalendarService {
  constructor(
    private http: HttpClient
  ) {
  }

  getCalendarWeekView(params: HttpParams): Observable<ICalendarDay[]>{
    return this.http.get<ICalendarDay[]>(`${environment.BASE_URL}/calendar/week`, {params})
  }

  getCalendarMonthView(params: HttpParams): Observable<ICalendarDay[]> {
    return this.http.get<ICalendarDay[]>(`${environment.BASE_URL}/calendar/month`, {params})
  }
}
