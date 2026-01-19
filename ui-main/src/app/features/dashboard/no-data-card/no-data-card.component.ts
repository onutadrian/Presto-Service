import { Component, Input } from '@angular/core';
import { NgOptimizedImage } from '@angular/common';

@Component({
  selector: 'app-no-data-card',
  standalone: true,
  imports: [NgOptimizedImage],
  templateUrl: './no-data-card.component.html',
  styleUrls: ['./no-data-card.component.scss']
})
export class NoDataCardComponent {
  @Input() title: string | undefined;
  @Input() description: string | undefined
}
