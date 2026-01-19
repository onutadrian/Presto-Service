import { Component, OnInit } from '@angular/core';

import { TabViewModule } from 'primeng/tabview';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { IUserProfile } from '@app/core/models/user-profile/user.profile.model';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { AvatarModule } from 'primeng/avatar';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { switchMap } from 'rxjs';
import { SkeletonModule } from 'primeng/skeleton';
import { HttpErrorResponse } from '@angular/common/http';
import { DropdownModule } from 'primeng/dropdown';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { environment } from '@env/environment';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [TabViewModule, ReactiveFormsModule, InputTextModule, ButtonModule, TranslateModule, AvatarModule, ToastModule, SkeletonModule, DropdownModule],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss'],
  providers: [MessageService]
})
export class ProfileComponent implements OnInit {
  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  languages = this.dp.languages;
  userProfile: IUserProfile | null = this.userProfileService.getLocalStoreUserProfile();
  profileFormCtrl: any = new FormGroup({
    firstName: new FormControl('', Validators.required),
    lastName: new FormControl('', Validators.required),
    email: new FormControl({value: null, disabled: true}),
    phone: new FormControl({value: null, disabled: true}),
    language: new FormControl(null),
  })

  isLoadingProfile: boolean = false;

  constructor(
    private userProfileService: UserProfileService,
    private messageService: MessageService,
    private ts: TranslateService,
    private dp: DropdownService
  ) {
  }

  ngOnInit(): void {
    this.profileFormCtrl.patchValue({
      lastName: this.userProfile?.lastName,
      firstName: this.userProfile?.firstName,
      email: this.userProfile?.email,
      phone: this.userProfile?.phone,
      language: this.userProfile?.language
    })
  }

  updateProfile(profileFormCtrl: FormGroup) {
    const formVal = profileFormCtrl.value;
    this.userProfileService.updateProfileName(formVal).pipe(
      switchMap(() => this.userProfileService.getUserProfile())).subscribe({
      next: (): void => {
        this.messageService.add({
          key: 'profile',
          severity: 'success',
          detail: this.ts.instant('profile.toast.profile_updated')
        })
        this.userProfile = this.userProfileService.getLocalStoreUserProfile();
        this.languages = [...this.dp.languages];
        this.isLoadingProfile = false;
      },
      error: (err: HttpErrorResponse): void => {
        this.messageService.add({
          key: 'profile',
          severity: 'error',
          detail: err.error.message
        })
      }
    })
  }

  onFileSelected(event: Event): void {
    const inputElement = event.target as HTMLInputElement;
    if (inputElement.files) {
      this.handleFiles(inputElement.files);
    }
  }

  private handleFiles(files: FileList): void {
    const file: File = files[0];
    const maxSizeBytes = 10 * 1024 * 1024; // 10MB in bytes
    const formData = new FormData();
    if (file.size > maxSizeBytes){
      this.messageService.add({
        key: 'profile',
        severity: 'error',
        detail: this.ts.instant('profile.toast.file_size_warning')
      })
      return;
    }
    formData.append('image', file)
    this.isLoadingProfile = true;
    this.userProfileService.updateProfilePhoto(formData).pipe(
      switchMap(() => this.userProfileService.getUserProfile())).subscribe({
      next: (): void => {
        this.userProfile = this.userProfileService.getLocalStoreUserProfile();
        this.isLoadingProfile = false;
        this.messageService.add({
          key: 'profile',
          severity: 'success',
          detail: this.ts.instant('profile.toast.image_changed')
        })
      },
      error: (): void => {
        this.messageService.add({
          key: 'profile',
          severity: 'error',
          detail: this.ts.instant('profile.toast.image_not_set')
        })
        this.isLoadingProfile = false;
      }
    })
  }
}
