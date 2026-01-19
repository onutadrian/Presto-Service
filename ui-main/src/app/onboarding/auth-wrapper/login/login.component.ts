import { Component } from '@angular/core';

import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '@app/core/services/auth/auth.service';
import { MessageService } from 'primeng/api';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { switchMap } from 'rxjs';
import { IUserProfile } from '@app/core/models/user-profile/user.profile.model';
import { HttpErrorResponse } from '@angular/common/http';
import { UserRole } from '@app/core/enums/user-role.enum';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ButtonModule, InputTextModule, PasswordModule, ReactiveFormsModule, TranslateModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  loginFormCtrl: FormGroup = new FormGroup<any>({
    username: new FormControl('', [Validators.required]),
    password: new FormControl('', [Validators.required])
  })


  constructor(
    private ts: TranslateService,
    private router: Router,
    private authService: AuthService,
    private messageService: MessageService,
    private userProfileService: UserProfileService
  ) {
  }

  onLogin(loginForm: FormGroup): void {
    const formVal = loginForm.value;
    const credentials = {
      ...formVal
    }

    this.authService.authenticate(credentials).pipe(
      switchMap(() => this.userProfileService.getUserProfile())).subscribe({
      next: (response: IUserProfile) => {
        this.redirectBasedOnUserRole(response);
      },
      error: (_: HttpErrorResponse) => {
        this.messageService.add({
          key: 'auth',
          severity: 'error',
          summary: this.ts.instant('login.toast.invalid_credentials.summary'),
          detail: this.ts.instant('login.toast.invalid_credentials.detail'),
        })
      }
    })

  }

  private redirectBasedOnUserRole(userProfile: IUserProfile): void {
    const roles = userProfile.roles;
    if (roles.includes(UserRole.SuperAdmin)) {
      this.router.navigate(['/admin']).then();
      return;
    }
    if (roles.includes(UserRole.User)) {
      this.router.navigate(['/worker']).then();
      return;
    }
    this.router.navigate(['/']).then();

  }
}
