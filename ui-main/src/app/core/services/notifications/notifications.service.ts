import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})

export class NotificationsService {
  private displayNotifications$: Subject<boolean> = new Subject<boolean>();
  displayNotifications: Observable<boolean> = this.displayNotifications$.asObservable();

  constructor() {
  }

  set displayNotificationsContainer(visible: boolean) {
    this.displayNotifications$.next(visible)
  }
}
