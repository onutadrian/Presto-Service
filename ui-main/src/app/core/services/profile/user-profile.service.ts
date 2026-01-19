import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from '@env/environment';
import { IUserProfile } from '@app/core/models/user-profile/user.profile.model';
import { map } from 'rxjs/operators';
import { TranslateService } from '@ngx-translate/core';
import { PrimeNGConfig } from 'primeng/api';

@Injectable({
  providedIn: 'root'
})

export class UserProfileService {
  static readonly USER_PROFILE: string = 'user_profile';
  private userProfileBS: BehaviorSubject<IUserProfile | null> = new BehaviorSubject<IUserProfile | null>(null);
  userProfileBS$: Observable<IUserProfile | null> = this.userProfileBS.asObservable();

  constructor(
    private http: HttpClient,
    private ts: TranslateService,
    private config: PrimeNGConfig,
  ) {
  }

  getUserProfile(): Observable<IUserProfile> {
    return this.http.get<IUserProfile>(`${environment.BASE_URL}/users/profile`).pipe(map(this.setLocalUserProfile))
  }

  updateProfilePhoto(photo: FormData): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/users/profile/photo`, photo)
  }

  updateProfileName(name: { firstName: string, lastName: string }): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/users/profile`, name)
  }

  updatePushNotificationToken(id: number, token: string): Observable<unknown>{
    return this.http.put(`${environment.BASE_URL}/users/${id}/push-token`, {token});
  }


  getLocalStoreUserProfile(): IUserProfile | null {
    const profile: string | null = localStorage.getItem(UserProfileService.USER_PROFILE);
    if (!profile) {
      return null;
    }
    return this.userProfileBS.value || JSON.parse(profile) as IUserProfile;
  }


  private setLocalUserProfile = (userProfile: IUserProfile): IUserProfile => {
    this.userProfileBS.next(userProfile);
    this.ts.use(userProfile.language ?? this.ts.defaultLang);
    this.ts.get('primeng').subscribe(res => this.config.setTranslation(res));
    this.setLocalStoreUserProfile(userProfile); // We set user profile in sessionStorage to persist on refresh.
    return userProfile
  }

  private setLocalStoreUserProfile(userProfile: IUserProfile): void {
    localStorage.setItem(UserProfileService.USER_PROFILE, JSON.stringify(userProfile));
  }

}
