import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DropdownChangeEvent, DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { CheckboxModule } from 'primeng/checkbox';
import { ButtonModule } from 'primeng/button';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { Observable } from 'rxjs';
import { HttpErrorResponse, HttpParams } from '@angular/common/http';
import { DynamicDialogRef } from 'primeng/dynamicdialog';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { MultiSelectModule } from 'primeng/multiselect';

@Component({
  selector: 'app-new-work-order',
  standalone: true,
  imports: [CommonModule, DropdownModule, InputTextModule, CheckboxModule, ButtonModule, TranslateModule, ReactiveFormsModule, ToastModule, MultiSelectModule],
  templateUrl: './new-work-order.component.html',
  styleUrls: ['./new-work-order.component.scss'],
  providers: [MessageService]
})
export class NewWorkOrderComponent implements OnInit {
  readonly userProfile = this.userProfileService.getLocalStoreUserProfile();
  floors$: Observable<any> = new Observable<any>();
  rooms$: Observable<any> = new Observable<any>();
  categories$: Observable<any> = new Observable<any>();
  users$: Observable<any> = new Observable<any>();

  workOrderFormCtrl: any = new FormGroup({
    floor: new FormControl(null, Validators.required),
    room: new FormControl({value: null, disabled: true}, Validators.required),
    category: new FormControl({value: null, disabled: true}, Validators.required),
    team: new FormControl({value: null, disabled: true}),
    description: new FormControl([''], Validators.required),
    urgent: new FormControl(false)
  })
  rawImageFiles: FileList | undefined;
  imageFiles: { file: File, url: string }[] = [];
  isLoading: boolean = false;


  constructor(
    public ref: DynamicDialogRef,
    private ts: TranslateService,
    private dp: DropdownService,
    private messageService: MessageService,
    private userProfileService: UserProfileService,
    private workOrderService: WorkOrderService
  ) {
  }

  ngOnInit(): void {
    const params = new HttpParams().append('location', this.userProfile?.selectedLocation!)
    this.floors$ = this.dp.getDropdownList('floors', params)
    this.categories$ = this.dp.getDropdownList('categories', params)

  }


  onFloorSelect($event: DropdownChangeEvent): void {
    const params = new HttpParams().append('floor', $event.value)
    this.rooms$ = this.dp.getDropdownList('rooms', params)
    this.workOrderFormCtrl.get('room').enable();
    this.workOrderFormCtrl.get('room').updateValueAndValidity();
  }

  onRoomSelect(_: DropdownChangeEvent): void {
    this.workOrderFormCtrl.get('category').enable();
    this.workOrderFormCtrl.get('category').updateValueAndValidity();
  }

  onCategorySelect($event: DropdownChangeEvent): void {
    const params = new HttpParams().append('category', $event.value)
    this.users$ = this.dp.getDropdownList('users', params)
    this.workOrderFormCtrl.get('team').enable();
    this.workOrderFormCtrl.get('team').updateValueAndValidity();
  }

  onFileSelected(event: Event): void {
    const inputElement = event.target as HTMLInputElement;
    if (inputElement.files) {
      this.handleFiles(inputElement.files);
    }
  }

  removeSelectedFile(i: number): void {
    this.imageFiles.splice(i, 1);
  }

  createWorkOrder(): void {
    this.isLoading = true;
    const workOrder = this.workOrderFormCtrl.value;
    const formData: FormData = new FormData();

    Object.keys(workOrder).forEach((key: string) => {
      formData.append(key, workOrder[key]);
    })
    if (this.imageFiles) {
      for (let i = 0; i < this.imageFiles.length; i++) {
        formData.append('images', this.imageFiles[i].file!)
      }
    }

    this.workOrderService.createWorkOrder(formData).subscribe({
      next: () => {
        this.isLoading = false;
        this.ref.close(true);
      },
      error: (err: HttpErrorResponse): void => {
        this.isLoading = false;
        this.messageService.add({
          key: 'work-order',
          severity: 'error',
          summary: err.error.message,
          detail: err.error.errors.map((e: { field: string, message: string }): string => ` ${e.field} - ${e.message} `)
        })
      }
    })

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
          this.imageFiles.push({ file, url });
          totalSize += file.size; // Update the total size
        } else {
          // Handle total size exceeds limit (e.g., show a message to the user)
          this.messageService.add({
            key: 'work-order',
            severity: 'error',
            summary: this.ts.instant('work-order.toaster.file_upload_err.summary'),
            detail: this.ts.instant('work-order.toaster.file_upload_err.detail'),
          })
        }
      }
    }
  }
}
