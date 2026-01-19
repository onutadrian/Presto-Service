import { Directive, EventEmitter, HostListener, Output } from '@angular/core';

@Directive({
  standalone: true,
  selector: '[appInfiniteScroll]'
})
export class InfiniteScrollDirective {
  @HostListener('scroll', ['$event.target'])
  onScroll(target: HTMLElement) {
    const scrollPosition = target.scrollTop + target.offsetHeight;
    const scrollHeight = target.scrollHeight;
    const clientHeight = target.clientHeight;

    if (scrollPosition === 0) {
      // User has scrolled to the top, emit -1 for previous page
      this.scrolled.emit('prev');
    } else if (scrollPosition + clientHeight >= scrollHeight) {
      // User has scrolled to the bottom, emit 1 for next page
      this.scrolled.emit('next');
    }
  }
  @Output() scrolled = new EventEmitter<'prev' | 'next'>();
  constructor() { }

}
