import { Component, EventEmitter, OnInit, Output } from '@angular/core';

import { AvatarModule } from 'primeng/avatar';
import { ButtonModule } from 'primeng/button';
import { InputMaskModule } from 'primeng/inputmask';
import { InputTextModule } from 'primeng/inputtext';
import { SelectButtonModule } from 'primeng/selectbutton';
import { MessageService, SharedModule } from 'primeng/api';
import { TabViewModule } from 'primeng/tabview';
import {
  AbstractControl,
  FormArray,
  FormBuilder,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { DropdownModule } from 'primeng/dropdown';
import { OnboardingService } from '@app/core/services/onboarding/onboarding.service';
import { ITenant } from '@app/core/models/tenant/tenant.model';
import { ILocation, ILocationImageApi } from '@app/core/models/location/location.model';
import { IFloorSetup } from '@app/core/models/floor/floor.model';
import { HttpErrorResponse } from '@angular/common/http';
import { ImageModule } from 'primeng/image';
import { TranslateModule } from '@ngx-translate/core';
import { padNumbers } from '@app/core/helpers/format-numbers';

@Component({
  selector: 'app-step-three',
  standalone: true,
  imports: [AvatarModule, ButtonModule, InputMaskModule, InputTextModule, SelectButtonModule, SharedModule, TabViewModule, FormsModule, DropdownModule, ReactiveFormsModule, ImageModule, TranslateModule],
  templateUrl: './step-three.component.html',
  styles: [':host { height: 100%; }']
})
export class StepThreeComponent implements OnInit {
  @Output() nextStep = new EventEmitter<void>();
  tenant: ITenant | undefined;
  tenantFormCtrl: FormGroup = this.fb.group({})
  activeTabIndex: number = 0;


  constructor(
    private os: OnboardingService,
    private fb: FormBuilder,
    private messageService: MessageService
  ) {
  }

  get locations(): FormArray {
    return this.tenantFormCtrl.get('locations') as FormArray;
  }

  locationFloors(locIndex: number): FormArray {
    return this.locations.at(locIndex).get('floorsSetup') as FormArray;
  }

  ngOnInit(): void {
    this.initTenantForm();
    this.initLocations();
  }

  onLogoUpdate($event: Event, location: AbstractControl) {
    const locId = location.get('id')?.value;
    const file: File | undefined = ($event.target as HTMLInputElement).files?.[0];
    const formData: FormData = new FormData();
    if (!file) {
      return;
    }
    formData.append('image', file);
    this.os.updateLocationLogo(locId, formData).subscribe({
      next: (response: ILocationImageApi) => {
        const logo = response.logoImageContent ? `data:${response.logoImageType};base64,${response.logoImageContent}` : null;
        if (!logo) {
          return
        }
        location.get('locationBase64Logo')?.setValue(logo);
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

  deleteLogo(location: AbstractControl) {
    const locId = location.get('id')?.value;
    this.os.deleteLocationLogo(locId).subscribe({
      next: (): void => {
        location.get('locationBase64Logo')?.setValue(null);
      }
    })
  }

  addLocationFloor(locIndex: number, f?: IFloorSetup): void {
    this.locationFloors(locIndex).push(this.newLocationFloor(f));
  }

  removeLocationFloor(locIndex: number, floorIndex: number): void {
    this.locationFloors(locIndex).removeAt(floorIndex);
  }

  saveLocation(location: AbstractControl, locIndex: number): void {
    const formVal = location.value;
    const locationId = formVal.id;
    const body = {
      name: formVal.name,
      categories: formVal.categories,
      floorsSetup: formVal.floorsSetup
    }
    this.os.updateLocation(locationId, body).subscribe({
      next: (): void => {
        if (locIndex < this.locations.length - 1) {
          this.activeTabIndex++;
          return;
        }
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

  private initTenantForm(): void {
    this.tenantFormCtrl = this.fb.group({
      id: [],
      locations: this.fb.array([])
    });
  }

  private initLocations(): void {
    this.os.getLocations().subscribe((response: ITenant): void => {
      this.tenant = response;
      this.tenantFormCtrl.get('id')?.setValue(this.tenant.id, {emitEvent: false});
      this.tenant.locations.forEach((l: ILocation): void => {
        this.addLocation(l)
      })
    })
  }

  private newLocation(l: ILocation): FormGroup {
    let floorsArray: FormArray = this.fb.array([]);
    if (l.floorsSetup && l.floorsSetup.length) {
      l.floorsSetup.forEach((f: IFloorSetup) => floorsArray.push(this.newLocationFloor(f)))
    } else {
      floorsArray.push(this.newLocationFloor())
    }
    return this.fb.group({
      id: [l.id],
      name: [l.name, Validators.required],
      categories: [l.categories, Validators.required],
      floorsSetup: floorsArray,
      locationBase64Logo: l.logoImageContent ? `data:${l.logoImageType};base64,${l.logoImageContent}` : null,
    })
  }

  private newLocationFloor(f?: IFloorSetup): FormGroup {
    return this.fb.group({
      floorName: [f ? f.floorName : '', Validators.required],
      roomStartNumber: [f ? padNumbers(f.roomStartNumber, 4) : '', Validators.required],
      roomEndNumber: [f ? padNumbers(f.roomEndNumber, 4) : '', Validators.required],
    })
  }

  private addLocation(l: ILocation): void {
    this.locations.push(this.newLocation(l))
  }
}
