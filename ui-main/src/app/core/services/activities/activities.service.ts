import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})

export class ActivitiesService {
  private displayActivities$: Subject<boolean> = new Subject<boolean>();
  displayActivities: Observable<boolean> = this.displayActivities$.asObservable();

  constructor() {
  }

  set displayActivitiesContainer(visible: boolean) {
    this.displayActivities$.next(visible)
  }
}
