import { Component, EventEmitter, Output } from '@angular/core';

import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-step-five',
  standalone: true,
  imports: [ButtonModule, DropdownModule, InputTextModule, TranslateModule],
  templateUrl: './step-five.component.html',
  styles: [':host { height: 100%; }']
})
export class StepFiveComponent {
  @Output() finish = new EventEmitter<void>();
}
