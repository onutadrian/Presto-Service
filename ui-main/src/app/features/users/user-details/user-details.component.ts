import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';

import { SidebarModule } from 'primeng/sidebar';
import { ButtonModule } from 'primeng/button';
import { TieredMenuModule } from 'primeng/tieredmenu';
import { DropdownChangeEvent, DropdownModule } from 'primeng/dropdown';
import { PaginatorModule } from 'primeng/paginator';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { TranslateModule } from '@ngx-translate/core';
import { RolePipeModule } from '@app/core/pipes/role-pipe/role-pipe.module';
import { DropdownItem } from '@app/core/models/dropdown/dropdown-item.model';
import { forkJoin, Observable, of, switchMap } from 'rxjs';
import { HttpErrorResponse, HttpParams } from '@angular/common/http';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { UsersService } from '@app/core/services/users/users.service';
import { IUser } from '@app/core/models/user/user.model';
import { ILocationItem } from '@app/core/models/location/location.model';
import { map } from 'rxjs/operators';
import { MessageService } from 'primeng/api';
import { UserRole } from '@app/core/enums/user-role.enum';

@Component({
  selector: 'app-user-details',
  standalone: true,
  imports: [SidebarModule, ButtonModule, TieredMenuModule, DropdownModule, PaginatorModule, ReactiveFormsModule, InputTextModule, TranslateModule, RolePipeModule],
  templateUrl: './user-details.component.html',
  styleUrls: ['./user-details.component.scss'],
})
export class UserDetailsComponent implements OnInit {

  @Input() id: number | undefined
  @Input() displayUserDetails: boolean = false;

  @Output() closeUserDetailsOverlay = new EventEmitter<boolean>;

  roles: Array<DropdownItem> = this.dp.roles;

  userFormCtrl: FormGroup = this.fb.group({});

  locations: DropdownItem[] = [];
  categories: { [key: number]: any[] } = {};

  showAddLocationCategoryButton: boolean = true;

  constructor(
    private fb: FormBuilder,
    private dp: DropdownService,
    private usersService: UsersService,
    private messageService: MessageService
  ) {

  }

  ngOnInit() {
    this.initUserForm();
    this.initLocations();
  }

  hide(): void {
    this.closeUserDetailsOverlay.emit(false);
  }

  get locationsFormArr(): FormArray {
    return this.userFormCtrl.get('locations') as FormArray;
  }

  getLocationOptions(locIndex: number): any {
    const selectedLocations: string[] =
      this.locationsFormArr.controls.filter((_, index: number) => index !== locIndex)
        .map((c: any) => c.get('locationId').value);
    return this.locations.filter((l: any) => !selectedLocations.includes(l.value))

  }

  addLocation(): void {
    this.locationsFormArr.push(this.newLocation());
  }

  newLocation(): FormGroup {
    return this.fb.group({
      id: [],
      locationId: [null, Validators.required],
      categoryId: [null, Validators.required]
    })
  }

  removeLocation(locIndex: number): void {
    this.locationsFormArr.removeAt(locIndex);
  }


  onSelectChange($event: DropdownChangeEvent) {
    const selectedRole = $event.value as UserRole;
    if (![UserRole.Reception, UserRole.Administrator].includes(selectedRole)) {
      this.showAddLocationCategoryButton = true;
      if (!this.locationsFormArr.length) {
        this.locationsFormArr.push(this.newLocation());
      }
      return;
    }
    this.showAddLocationCategoryButton = false;
    this.locationsFormArr.clear();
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

  saveUser(form: FormGroup): void {
    const user = form.value;
    this.usersService.addUser(user).subscribe({
      next: () => {
        this.closeUserDetailsOverlay.emit(true)
      },
      error: (err: HttpErrorResponse) => {
        this.messageService.add({
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
          key: 'users'
        });
      }
    })
  }


  updateUser(form: FormGroup) {
    const user = form.getRawValue();
    this.usersService.updateUser(user).subscribe({
      next: () => {
        this.closeUserDetailsOverlay.emit(true)
      },
      error: (err: HttpErrorResponse) => {
        this.messageService.add({
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
          key: 'users'
        });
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
    this.setUserData(this.id);
  }

  private setUserData(id?: number): void {
    if (!id) {
      return
    }
    this.locationsFormArr.clear();
    this.usersService.getUser(id).pipe(
      switchMap((user: IUser): Observable<[IUser, Array<DropdownItem[]>]> => {
        const subscriptions: Array<Observable<DropdownItem[]>> = [];
        const userRole = user.role as UserRole;
        if ([UserRole.Reception, UserRole.Administrator].includes(userRole)) {
          this.userFormCtrl.get('role')?.disable();
          this.showAddLocationCategoryButton = false;
        } else {
          // We need to adjust the roles as you can only update the user to simple  user or team lead
          this.roles = this.dp.onboardingRoles;
        }
        user.locations.forEach((l: ILocationItem): void => {
          subscriptions.push(this.getCategoryByLocation(l.locationId))
          this.locationsFormArr.push(this.newLocation())
        })

        if (!subscriptions.length) {
          return of([user, []])
        }

        return forkJoin(subscriptions).pipe(
          map((response: Array<DropdownItem[]>): [IUser, Array<DropdownItem[]>] => [user, response])
        );
      })).subscribe(([user, categories]: [IUser, Array<DropdownItem[]>]): void => {
      categories.forEach((cats: DropdownItem[], index: number) => this.categories[index] = cats);
      this.userFormCtrl.setValue(user);
    });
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
