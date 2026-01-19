import { Component, Input, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DividerModule } from 'primeng/divider';
import { Patterns } from '@app/core/patterns/patterns';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-password-rules',
  standalone: true,
  imports: [CommonModule,TranslateModule, DividerModule],
  templateUrl: './password-rules.component.html',
  styleUrls: ['./password-rules.component.scss']
})
export class PasswordRulesComponent  implements OnChanges {
  @Input() password: string = '';
  @Input() passwordConfirmation: string = '';
  @Input() showMatch: boolean = true;

  passwordLengthValid = false;
  hasLowerUpperCharacters = false;
  hasSpecialCharacters = false;
  passwordsMatch = false;
  specialCharacters: RegExp = Patterns.SPECIAL_CHARACTERS;
  lowerUpperCase: RegExp = Patterns.MIN_UPPER_MIN_LOWER;
  isEmpty = true;

  ngOnChanges(): void {
    this.checkPasswordLength();
    this.checkSpecialCharacters(this.password);
    this.checkLowerUpperCharacters(this.password);
    this.checkPasswordsMatch();
  }

  checkPasswordLength(): void {
    this.passwordLengthValid = (this.password.length >= 8 && this.password.length <=50);
    this.isEmpty = !(this.password.length)
  }

  checkSpecialCharacters(password: string): void {
    this.hasSpecialCharacters = this.specialCharacters.test(password);
  }

  checkLowerUpperCharacters(password: string): void {
    this.hasLowerUpperCharacters = this.lowerUpperCase.test(password);
  }

  checkPasswordsMatch(): void {
    this.passwordsMatch = this.password.length ? this.password === this.passwordConfirmation : false;
  }

  getClassValid(isValid: boolean): 'text-green-500' | 'text-red-500' {
    return isValid ? 'text-green-500' : 'text-red-500';
  }
}
