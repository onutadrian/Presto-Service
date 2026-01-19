import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';
import { IReport } from '@app/core/models/report/report.model';
import { map } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})

export class ReportsService {

  constructor(
    private http: HttpClient
  ) {
  }

  generateReport(params?: IReport): Observable<Blob> {
    return this.http.post(`${environment.BASE_URL}/reports`, params, {
      responseType: 'blob'
    }).pipe(
      map((b: Blob) => {
        return b;
      })
    );
  }
}
