import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { environment } from '@env/environment';
import { map } from 'rxjs/operators';
import { IStats, Stats } from '@app/core/models/stats/stats.model';
import { ISummary } from '@app/core/models/summary/summary.model';
import { IBarChart } from '@app/core/models/chart/chart.model';
import { IEfficiency } from '@app/core/models/efficiency/efficiency.model';
import { ITeamActivity } from '@app/core/models/team-activity/team-activity.model';

@Injectable({
  providedIn: 'root'
})

export class DashboardService {
  private displayQRWarning$: Subject<boolean> = new Subject<boolean>();
  displayQRWarning: Observable<boolean> = this.displayQRWarning$.asObservable();


  constructor(
    private http: HttpClient
  ) {
  }
  set displayQRWarningBox(state: boolean) {
    this.displayQRWarning$.next(state);
  }

  getDashboardStats(params?: HttpParams): Observable<Stats> {
    return this.http.get<IStats>(`${environment.BASE_URL}/dashboard/stats`, {params}).pipe(map((v: IStats) => new Stats(v)))
  }

  getDashboardSummary(params?: HttpParams): Observable<{ results: ISummary }> {
    return this.http.get<{ results: ISummary }>(`${environment.BASE_URL}/dashboard/summary`, {params})
  }

  getDashboardTeamActivity(params: HttpParams): Observable<ITeamActivity> {
    return this.http.get<ITeamActivity>(`${environment.BASE_URL}/dashboard/team-activity`, {params})
  }

  getStatisticsByStatus(params: HttpParams): Observable<IBarChart> {
    return this.http.get<IBarChart>(`${environment.BASE_URL}/dashboard/statistics/status`, {params})
  }

  getStatisticsBySeverity(params: HttpParams): Observable<IBarChart> {
    return this.http.get<IBarChart>(`${environment.BASE_URL}/dashboard/statistics/severity`, {params})
  }

  getStatisticsByEfficiency(params: HttpParams): Observable<IEfficiency> {
    return this.http.get<IEfficiency>(`${environment.BASE_URL}/dashboard/statistics/efficiency`, {params})
  }
}
