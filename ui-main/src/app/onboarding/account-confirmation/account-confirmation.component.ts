import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { InputTextModule } from 'primeng/inputtext';
import { FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ButtonModule } from 'primeng/button';
import { DropdownChangeEvent, DropdownModule } from 'primeng/dropdown';
import { ActivatedRoute, Router } from '@angular/router';
import { PasswordModule } from 'primeng/password';
import { format } from 'date-fns'
import { AccountService } from '@app/core/services/account/account.service';
import { CustomValidators } from '@app/core/validators/validators';
import { IUserConfirmation } from '@app/core/models/user-confirmation/user-confirmation.model';
import { PasswordRulesComponent } from '@app/features/components/password-rules/password-rules.component';
import { Patterns } from '@app/core/patterns/patterns';
import { ToastModule } from 'primeng/toast';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-account-confirmation',
  standalone: true,
  imports: [CommonModule, InputTextModule, ReactiveFormsModule, TranslateModule, ButtonModule, DropdownModule, PasswordModule, FormsModule, PasswordRulesComponent, ToastModule],
  templateUrl: './account-confirmation.component.html',
  styleUrls: ['./account-confirmation.component.scss'],
  providers: [MessageService]
})
export class AccountConfirmationComponent implements OnInit {
  readonly token = this.route.snapshot.queryParams['token'];
  readonly languages = [
    {
      value: 'ro',
      label: this.ts.instant('commons.language.short_ro')
    },
    {
      value: 'en',
      label: this.ts.instant('commons.language.short_en')
    },
    {
      value: 'tr',
      label: this.ts.instant('commons.language.short_tr')
    }
  ]
  selectedLanguage: string = this.ts.currentLang;
  accountCreated: boolean = false;

  loadingAccountCreation: boolean = false;

  currentDate: string = format(new Date(), 'YYY');

  accountDetailsFormCtrl: FormGroup = new FormGroup<any>({
    lastName: new FormControl({value: '', disabled: true}, [Validators.required]),
    firstName: new FormControl({value: '', disabled: true}, []),
    token: new FormControl(''),
    email: new FormControl({value: '', disabled: true}, [Validators.required, Validators.email]),
    phone: new FormControl('', [Validators.required]),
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
  }, {
    validators: [CustomValidators.match('password', 'passwordConfirmation')]
  })


  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private ts: TranslateService,
    private messageService: MessageService,
    private accountService: AccountService
  ) {
  }

  get password(): FormControl {
    return <FormControl>this.accountDetailsFormCtrl.controls['password'];
  }

  get passwordConfirmation(): FormControl {
    return <FormControl>this.accountDetailsFormCtrl.controls['passwordConfirmation'];
  }

  ngOnInit(): void {
    this.getUserDetails();
  }

  changeLanguage(lang: DropdownChangeEvent) {
    this.ts.use(lang.value);
  }

  accessAccount() {
    this.router.navigate(['auth']).then()
  }

  completeUserRegistration(accountDetailsFormCtrl: FormGroup): void {
    const userRegDetails = accountDetailsFormCtrl.value;
    this.accountService.completeRegistration(userRegDetails).subscribe({
      next: () => {
        this.accountCreated = true;
      },
      error: (err): void => {
        this.messageService.add({
          key: 'acc-confirmation',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
        })
      }
    })

  }


  private getUserDetails(): void {
    if (!this.token) {
      this.router.navigate(['auth']).then();
      return;
    }
    this.accountService.getUserDetailsByToken(this.token).subscribe((response: Partial<IUserConfirmation>) => {
      this.accountDetailsFormCtrl.patchValue({
        ...response,
        token: this.token
      })
    })
  }
}
