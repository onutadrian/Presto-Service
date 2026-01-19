import { Component, EventEmitter, Output } from '@angular/core';

import { ButtonModule } from 'primeng/button';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-step-one',
  standalone: true,
  imports: [ButtonModule, TranslateModule],
  templateUrl: './step-one.component.html',
  styles: [':host { height: 100%; }']
})
export class StepOneComponent {
  @Output() nextStep = new EventEmitter<void>();

}
