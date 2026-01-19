import { Component, isDevMode } from '@angular/core';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-auth-wrapper',
  templateUrl: './auth-wrapper.component.html',
  styleUrls: ['./auth-wrapper.component.scss'],
  providers: [MessageService]
})
export class AuthWrapperComponent {
  protected readonly isDevMode = isDevMode;

}
