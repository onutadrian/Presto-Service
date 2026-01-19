import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { DropdownChangeEvent, DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { FormArray, FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { OnboardingService } from '@app/core/services/onboarding/onboarding.service';
import { IUser } from '@app/core/models/user/user.model';
import { HttpErrorResponse, HttpParams } from '@angular/common/http';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { DropdownItem } from '@app/core/models/dropdown/dropdown-item.model';
import { forkJoin, Observable } from 'rxjs';
import { ILocationItem } from '@app/core/models/location/location.model';
import { RolePipeModule } from '@app/core/pipes/role-pipe/role-pipe.module';
import { TranslateModule } from '@ngx-translate/core';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-step-four',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, ButtonModule, DropdownModule, InputTextModule, RolePipeModule, TranslateModule],
  templateUrl: './step-four.component.html',
  styles: [':host { height: 100%; }']
})
export class StepFourComponent implements OnInit {
  @Output() nextStep = new EventEmitter<void>();
  readonly roles: Array<DropdownItem> = this.dp.onboardingRoles;

  users: IUser[] = [];

  userFormCtrl: FormGroup = this.fb.group({});

  locations: DropdownItem[] = [];

  categories: { [key: number]: any[] } = {};

  constructor(
    private os: OnboardingService,
    private dp: DropdownService,
    private fb: FormBuilder,
    private messageService: MessageService
  ) {
  }

  ngOnInit(): void {
    this.initUserForm();
    this.initUsers();
    this.initLocations();
  }

  get locationsFormArr(): FormArray {
    return this.userFormCtrl.get('locations') as FormArray;
  }

  addLocation(): void {
    this.locationsFormArr.push(this.newLocation());
  }

  newLocation(): FormGroup {
    return this.fb.group({
      id: [],
      locationId: [null, Validators.required],
      categoryId: [{value: null, disabled: true}, Validators.required]
    })
  }

  removeLocation(locIndex: number): void {
    this.locationsFormArr.removeAt(locIndex);
  }

  getLocationOptions(locIndex: number): any {
    const selectedLocations: string[] =
      this.locationsFormArr.controls.filter((_, index: number) => index !== locIndex)
        .map((c: any) => c.get('locationId').value);
    return this.locations.filter((l: any) => !selectedLocations.includes(l.value))

  }

  onLocationChange($event: DropdownChangeEvent, locIndex: number): void {
    const locationId = $event.value;
    const params = new HttpParams().append('location', locationId);
    this.dp.getDropdownList('categories', params).subscribe((response: DropdownItem[]) => {
      this.categories[locIndex] = response;
      this.locationsFormArr.at(locIndex).get('categoryId')!.enable();
      this.locationsFormArr.at(locIndex).get('categoryId')!.updateValueAndValidity();
    })

  }

  addUser(form: FormGroup): void {
    const user = form.value;
    this.os.addUser(user).subscribe({
      next: () => {
        this.initUserForm();
        this.initUsers();
      },
      error: (err: HttpErrorResponse) => {
        this.messageService.add({
          key: 'onboarding',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message
        })
      }
    })

  }

  updateUser(form: FormGroup): void {
    const user = form.value;
    this.os.updateUser(user).subscribe({
      next: () => {
        this.initUserForm();
        this.initUsers();
      },
      error: (err: HttpErrorResponse): void => {
        this.messageService.add({
          key: 'onboarding',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message
        })
      }
    })
  }


  editUser(user: IUser) {
    const subscriptions: Array<Observable<DropdownItem[]>> = [];
    this.locationsFormArr.clear();

    user.locations.forEach((l: ILocationItem): void => {
      subscriptions.push(this.getCategoryByLocation(l.locationId))
      this.locationsFormArr.push(this.newLocation())
    })

    forkJoin(subscriptions).subscribe((response: Array<DropdownItem[]>): void => {
      response.forEach((categories: DropdownItem[], index: number) => this.categories[index] = categories)
      this.userFormCtrl.setValue(user);
      this.userFormCtrl.enable();
    })

  }

  deleteUser(user: IUser): void {
    this.os.deleteUser(user).subscribe(() => {
      this.initUsers();
    })
  }

  cancelEditUser(): void {
    this.initUserForm();
    this.initUsers();
  }


  finishWizard(): void {
    this.os.finishOnboarding().subscribe({
      next: () => {
        this.nextStep.next();
      },
      error: (err: HttpErrorResponse) => {
        this.messageService.add({
          key: 'onboarding',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message
        })
      }
    })
  }

  private initUserForm(): void {
    this.userFormCtrl = this.fb.group({
      id: [''],
      email: ['', [Validators.required, Validators.email]],
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      role: [null, Validators.required],
      locations: this.fb.array([
        this.newLocation()
      ])
    })
  }

  private initUsers(): void {
    this.os.getUsers().subscribe({
      next: (response: IUser[]): void => {
        this.users = response;
      },
      error:(err: HttpErrorResponse): void => {
        this.messageService.add({
          key: 'onboarding',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message
        })
      }
    })
  }

  private initLocations(): void {
    this.dp.getTenantDropdownList('locations').subscribe((response: DropdownItem[]): void => {
      this.locations = response;
    })
  }

  private getCategoryByLocation(locId: string): Observable<DropdownItem[]> {
    const params: HttpParams = new HttpParams().append('location', locId);
    return this.dp.getDropdownList('categories', params);
  }
}
