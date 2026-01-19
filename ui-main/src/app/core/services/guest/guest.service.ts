import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';
import { IGuestLocation } from '@app/core/models/guest-location/guest-location.model';

@Injectable({
  providedIn: 'root'
})

export class GuestService{
  constructor(
    private http: HttpClient
  ) {
  }

  getGuestLocation(uuid: string, lang: string): Observable<IGuestLocation>{
    return this.http.get<IGuestLocation>(`${environment.BASE_URL}/guest/location?code=${uuid}&lang=${lang}`)
  }

  createGuestWorkOrder(body: FormData): Observable<unknown>{
    return this.http.post(`${environment.BASE_URL}/guest/work-orders`, body)
  }
}
