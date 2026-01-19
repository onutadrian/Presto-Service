import { Injectable } from '@angular/core';
import { fromEvent, merge, Observable } from 'rxjs';
import { map, startWith } from 'rxjs/operators';

@Injectable({
  providedIn: 'root',
})
export class VisibilityService {
  private visibilityChange$ = fromEvent(document, 'visibilitychange').pipe(
    startWith(0), // Emit immediately to get the current visibility state
    map(() => {
      return document.visibilityState === 'visible'
    })
  );

  private pageShow$ = fromEvent(window, 'pageshow').pipe(map(() => true));
  private pageHide$ = fromEvent(window, 'pagehide').pipe(map(() => false));

  // Merge all observables to get a unified visibility observable
  public isVisible$: Observable<boolean> = merge(
    this.visibilityChange$,
    this.pageShow$,
    this.pageHide$
  );

  constructor() {
  }
}
