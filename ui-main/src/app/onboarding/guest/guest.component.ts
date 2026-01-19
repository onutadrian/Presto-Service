import { Component, OnDestroy, OnInit } from '@angular/core';
import { NgOptimizedImage } from '@angular/common';
import { InputTextModule } from 'primeng/inputtext';
import { FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { LangChangeEvent, TranslateModule, TranslateService } from '@ngx-translate/core';
import { DropdownChangeEvent, DropdownModule } from 'primeng/dropdown';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { CheckboxModule } from 'primeng/checkbox';
import { ButtonModule } from 'primeng/button';
import { MessageService, PrimeNGConfig } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { ActivatedRoute } from '@angular/router';
import { GuestService } from '@app/core/services/guest/guest.service';
import { IApiDropdownItem } from '@app/core/models/dropdown/dropdown-item.model';
import { IGuestLocation } from '@app/core/models/guest-location/guest-location.model';
import { HttpErrorResponse } from '@angular/common/http';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-guest',
  standalone: true,
  imports: [InputTextModule, ReactiveFormsModule, TranslateModule, NgOptimizedImage, DropdownModule, InputTextareaModule, CheckboxModule, ButtonModule, ToastModule, FormsModule],
  templateUrl: './guest.component.html',
  styleUrls: ['./guest.component.scss'],
  providers: [MessageService]
})
export class GuestComponent implements OnInit, OnDestroy {
  langSubscription: Subscription | undefined;
  languages = this.dp.languages;
  logo: string | undefined;
  categories: IApiDropdownItem[] = [];
  rawImageFiles: FileList | undefined;
  imageFiles: { file: File, url: string }[] = [];
  isLoading: boolean = false;
  isSubmitted: boolean = false;
  guestFormCtrl: FormGroup = new FormGroup({
    category: new FormControl(null, Validators.required),
    description: new FormControl(null, Validators.required),
    urgent: new FormControl(false),
    code: new FormControl(null)
  })
  selectedLanguage: string = this.ts.currentLang;

  constructor(
    private route: ActivatedRoute,
    private messageService: MessageService,
    private dp: DropdownService,
    private ts: TranslateService,
    private config: PrimeNGConfig,
    private guestService: GuestService
  ) {
  }

  ngOnInit() {
    const uuid = this.route.snapshot.queryParams['uuid'];
    if (!uuid) {
      return;
    }
    this.initGuest(uuid, this.selectedLanguage);
    this.langSubscription = this.ts.onLangChange.subscribe((e: LangChangeEvent) => {
      this.initGuest(uuid, e.lang);
    })
  }

  ngOnDestroy() {
    this.langSubscription!.unsubscribe();
  }

  changeLanguage(lang: DropdownChangeEvent) {
    this.ts.use(lang.value);
    this.ts.get('primeng').subscribe(res => this.config.setTranslation(res));
  }

  onFileSelected($event: Event) {
    const inputElement = $event.target as HTMLInputElement;
    if (inputElement.files) {
      this.handleFiles(inputElement.files);
    }
  }

  removeSelectedFile(i: number) {
    this.imageFiles.splice(i, 1);
  }

  submit(guestFormCtrl: FormGroup): void {
    this.isLoading = true;
    this.isSubmitted = false;
    const formVal = guestFormCtrl.value;
    const formData: FormData = new FormData();
    Object.keys(formVal).forEach((key: string) => {
      formData.append(key, formVal[key]);
    })
    if (this.imageFiles) {
      for (let i = 0; i < this.imageFiles.length; i++) {
        formData.append('images', this.imageFiles[i].file!)
      }
    }
    this.guestService.createGuestWorkOrder(formData).subscribe({
      next: () => {
        this.isLoading = false;
        this.isSubmitted = true;
      },
      error: (err: HttpErrorResponse) => {
        this.isLoading = false;
        this.isSubmitted = false;
        this.messageService.add({
          key: 'guest',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message
        })
      }
    })
  }

  private initGuest(uuid: string, language: string): void {
    this.guestService.getGuestLocation(uuid, language).subscribe((response: IGuestLocation) => {
      const logo = response.logo;
      this.categories = response.categories;
      if (!logo) {
        return;
      }
      this.logo = logo.logoImageContent ? `data:${logo.logoImageType};base64,${logo.logoImageContent}` : undefined;
    })
    this.guestFormCtrl.patchValue({code: uuid})
  }

  private handleFiles(files: FileList): void {
    this.rawImageFiles = files;

    // Calculate the total size of files already present
    let totalSize = this.imageFiles.reduce((acc, cur) => acc + cur.file.size, 0);

    for (let i = 0; i < files.length; i++) {
      const file = files.item(i);
      if (file && file.type.startsWith('image/')) {
        // Check if adding the current file exceeds the total size limit
        const maxSizeBytes = 10 * 1024 * 1024; // 10MB limit
        if (file.size + totalSize <= maxSizeBytes) {
          const url = URL.createObjectURL(file); // Create a preview URL for the image file
          this.imageFiles.push({file, url});
          totalSize += file.size; // Update the total size
        } else {
          // Handle total size exceeds limit (e.g., show a message to the user)
          this.messageService.add({
            key: 'guest',
            severity: 'error',
            summary: this.ts.instant('work-order.toaster.file_upload_err.summary'),
            detail: this.ts.instant('work-order.toaster.file_upload_err.detail'),
          })
        }
      }
    }
  }
}
