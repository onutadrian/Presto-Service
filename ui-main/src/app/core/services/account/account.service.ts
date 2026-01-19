import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';
import { IUserConfirmation } from '@app/core/models/user-confirmation/user-confirmation.model';

@Injectable({
  providedIn: 'root'
})

export class AccountService {
  constructor(
    private http: HttpClient
  ) {
  }

  getUserDetailsByToken(token: string): Observable<any> {
    return this.http.get(`${environment.BASE_URL}/user-token?token=${token}`)
  }

  completeRegistration(userConfirmationDetails: Partial<IUserConfirmation>): Observable<any> {
    return this.http.post(`${environment.BASE_URL}/complete-registration`, userConfirmationDetails)
  }

}
