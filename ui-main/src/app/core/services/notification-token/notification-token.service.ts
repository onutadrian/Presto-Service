import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError, retry, switchMap } from 'rxjs/operators';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { AngularFireMessaging } from '@angular/fire/compat/messaging';

@Injectable({
  providedIn: 'root',
})
export class NotificationTokenService {
  constructor(
    private afMessaging: AngularFireMessaging,
    private userProfileService: UserProfileService
  ) {}

  updateServiceWorkerToken(userProfileId?: number): Observable<any> {
    if (!userProfileId) {
      console.error('User id is not available');
      return of(null);
    }
    return this.afMessaging.requestToken.pipe(
      retry(1),
      switchMap((token) => {
        return this.userProfileService.updatePushNotificationToken(userProfileId, token!).pipe(
          catchError((err) => {
            console.error('Error saving token to database:', err);
            return of(err);
          })
        );
      })
    );
  }
}
