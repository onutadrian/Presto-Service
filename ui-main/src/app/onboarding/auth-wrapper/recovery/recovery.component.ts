import { Component, OnInit } from '@angular/core';

import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { AuthService } from '@app/core/services/auth/auth.service';
import { ActivatedRoute, Router } from '@angular/router';
import { CustomValidators } from '@app/core/validators/validators';
import { MessageService } from 'primeng/api';
import { PasswordRulesComponent } from '@app/features/components/password-rules/password-rules.component';
import { Patterns } from '@app/core/patterns/patterns';

@Component({
  selector: 'app-recovery',
  standalone: true,
  imports: [ButtonModule, InputTextModule, PasswordModule, ReactiveFormsModule, TranslateModule, PasswordRulesComponent],
  templateUrl: './recovery.component.html',
  styleUrls: ['./recovery.component.scss']
})
export class RecoveryComponent implements OnInit {
  recoveryFormCtrl: FormGroup = new FormGroup<any>({
      token: new FormControl(''),
      password: new FormControl('', {
        nonNullable: true, validators: [
          Validators.required,
          Validators.minLength(8),
          Validators.pattern(Patterns.MIN_UPPER_MIN_LOWER),
          Validators.pattern(Patterns.SPECIAL_CHARACTERS)
        ]
      }),
      passwordConfirmation: new FormControl('',
        { nonNullable: true, validators: Validators.required }),
      email: new FormControl('', [Validators.required, Validators.email]),
    },
    { validators: [CustomValidators.match('password', 'passwordConfirmation')] })

  constructor(
    private ts: TranslateService,
    private router: Router,
    private route: ActivatedRoute,
    private authService: AuthService,
    private messageService: MessageService,
  ) {
  }

  get password(): FormControl {
    return <FormControl>this.recoveryFormCtrl.controls['password'];
  }

  get passwordConfirmation(): FormControl {
    return <FormControl>this.recoveryFormCtrl.controls['passwordConfirmation'];
  }

  get token(): string | null {
    return this.recoveryFormCtrl.get('token')!.value;
  }

  ngOnInit(): void {
    const recoveryToken = this.route.snapshot.queryParams['token'];
    if (!recoveryToken) {
      this.recoveryFormCtrl.get('password')?.clearValidators();
      this.recoveryFormCtrl.get('passwordConfirmation')?.clearValidators();
      return;
    }
    this.recoveryFormCtrl.get('email')?.clearValidators();
    this.initRecoveryProcess(recoveryToken)
  }

  onRecovery(recoveryFormCtrl: FormGroup) {
    const credentials = recoveryFormCtrl.value;
    if (!this.token) {
      this.forgotPassword(credentials.email)
      return
    }
    delete credentials.email;
    this.resetPassword(credentials);

  }

  private forgotPassword(email: string): void {
    this.authService.forgotPassword(email).subscribe({
      next: () => {
        this.router.navigateByUrl('/auth').then(() => {
          this.messageService.add({
            key: 'auth',
            severity: 'success',
            summary: this.ts.instant('recovery.toast.forgot_password.summary'),
            detail: this.ts.instant('recovery.toast.forgot_password.detail'),
          })
        });
      },
      error: (err) => {
        this.messageService.add({
          key: 'auth',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
        })
      }
    })
  }

  private resetPassword(credentials: { token: string, password: string, passwordConfirmation: string }): void {
    this.authService.resetPassword(credentials).subscribe({
      next: () => {
        this.router.navigateByUrl('/auth').then(() => {
          this.messageService.add({
            key: 'auth',
            severity: 'success',
            summary: this.ts.instant('recovery.toast.reset_password.summary'),
            detail: this.ts.instant('recovery.toast.reset_password.detail'),
          })
        });
      },
      error: (err) => {
        this.messageService.add({
          key: 'auth',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
        })
      }
    })
  }

  private initRecoveryProcess(token: string): void {
    const mandatoryFields: string[] = ['password', 'passwordConfirmation'];
    mandatoryFields.forEach((f: string) => {
      this.recoveryFormCtrl.get(f)?.setValidators(Validators.required)
      this.recoveryFormCtrl.get(f)?.updateValueAndValidity();
    })
    this.recoveryFormCtrl.patchValue({ token });
  }
}
