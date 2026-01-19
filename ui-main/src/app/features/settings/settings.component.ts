import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormControl, FormGroup, Validators } from '@angular/forms';
import { ICategory, ICategoryTranslation } from '@app/core/models/category/category.model';
import { TenantService } from '@app/core/services/tenant/tenant.service';
import { ITenant, ITenantProfile } from '@app/core/models/tenant/tenant.model';
import { ILocation, ILocationImageApi } from '@app/core/models/location/location.model';
import { IFloor, IFloorApi } from '@app/core/models/floor/floor.model';
import { padNumbers } from '@app/core/helpers/format-numbers';
import { DialogService, DynamicDialogRef } from 'primeng/dynamicdialog';
import { PrintQrComponent } from '@app/features/settings/print-qr/print-qr.component';
import { toHttpParams } from '@app/core/helpers/query-params';
import { saveAs } from 'file-saver';
import { format } from 'date-fns';
import { MessageService } from 'primeng/api';
import { TranslateService } from '@ngx-translate/core';
import { HttpErrorResponse } from '@angular/common/http';
import { SelectButtonOptionClickEvent } from 'primeng/selectbutton';

@Component({
  selector: 'app-settings',
  templateUrl: './settings.component.html',
  styleUrls: ['./settings.component.scss'],
  providers: [DialogService, MessageService]

})
export class SettingsComponent implements OnInit, OnDestroy {
  tenantFormCtrl: FormGroup = new FormGroup({
    contactLastName: new FormControl('', Validators.required),
    contactFirstName: new FormControl('', Validators.required),
    contactEmail: new FormControl('', Validators.required),
    contactPhone: new FormControl('',),
    name: new FormControl(''),
    vatId: new FormControl(''),
    billingAddress: new FormControl('')
  })
  locations: ILocation[] | undefined;
  categories: ICategory[] = [];
  selectedCategories: number[][] = [];

  tempCategory: string = '';
  isCategoriesLoading: boolean = false;

  categoriesTranslationsFormCtrl: FormGroup = new FormGroup({
    categories: new FormArray([])
  })

  ref: DynamicDialogRef | undefined;

  constructor(
    private fb: FormBuilder,
    private messageService: MessageService,
    private tenantService: TenantService,
    private dialogService: DialogService,
    private ts: TranslateService
  ) {
  }

  ngOnDestroy() {
    this.ref?.close();
  }

  ngOnInit() {
    this.initTenantProfile();
    this.initTenantLocations();
    this.initCategoriesTranslations();
  }

  get categoriesFormArr(): FormArray {
    return this.categoriesTranslationsFormCtrl.get('categories') as FormArray;
  }

  isLastFloorValid(locId: number): boolean {
    if (!this.locations || !this.locations[locId] || !this.locations[locId].floors || this.locations[locId].floors.length === 0) {
      return false;
    }
    const lastFloor = this.locations[locId].floors.slice(-1)[0];
    return !(
      lastFloor.name &&
      lastFloor.roomEndNumber &&
      lastFloor.roomStartNumber
    );
  }

  addCategories(): void {
    this.isCategoriesLoading = true;
    const category = { name: this.tempCategory }

    this.tenantService.addTenantCategory(category).subscribe(() => {
      this.initTenantLocations();
      this.tempCategory = '';
      this.isCategoriesLoading = false;
    })
  }


  removeCategory(category: ICategory): void {
    if (!category.id) {
      return;
    }
    this.tenantService.removeTenantCategory(category.id).subscribe({
      next: () => {
        this.initTenantLocations();
      },
      error: (_: HttpErrorResponse) => {
        this.messageService.add({
          key: 'settings',
          severity: 'error',
          detail: this.ts.instant('commons.toast.category_not_removable')
        })
      }
    })
  }

  saveFloor(locId: string, locIndex: number): void {
    if (!this.locations || !this.locations[locIndex]) {
      return;
    }
    const rawFloor: IFloor = this.locations[locIndex].floors.slice(-1)[0];
    const floor: IFloorApi = {
      floorName: rawFloor.name,
      roomStartNumber: Number(rawFloor.roomStartNumber),
      roomEndNumber: Number(rawFloor.roomEndNumber)
    }
    this.tenantService.addTenantLocationFloor(locId, floor).subscribe({
      next: () => {
        this.initTenantLocations();
      },
      error: (err: HttpErrorResponse) => {
        this.messageService.add({
          key: 'settings',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
        })
      }
    })
  }

  saveLocationName(location: ILocation): void {
    this.tenantService.updateTenantLocationName(location.id, location.name).subscribe({
      next: () => {
        this.messageService.add({
          key: 'settings',
          severity: 'success',
          summary: this.ts.instant('settings.toast.loc_success.summary'),
          detail: this.ts.instant('settings.toast.loc_success.detail'),
        })
      },
      error: (err: HttpErrorResponse) => {
        this.messageService.add({
          key: 'settings',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
        })
      }
    })
  }

  deleteLogo(location: ILocation) {
    const locId = location.id;
    this.tenantService.deleteLocationLogo(locId).subscribe({
      next: (): void => {
        location.logo = undefined;
      },
      error: (err: HttpErrorResponse): void => {
        this.messageService.add({
          key: 'settings',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.detail
        })
      }
    })
  }

  onLogoUpdate($event: Event, location: ILocation) {
    const locId = location.id;
    const file: File | undefined = ($event.target as HTMLInputElement).files?.[0];
    const formData: FormData = new FormData();
    if (!file) {
      return;
    }
    formData.append('image', file);
    this.tenantService.updateLocationLogo(locId, formData).subscribe({
      next: (response: ILocationImageApi) => {
        const logo = response.logoImageContent ? `data:${response.logoImageType};base64,${response.logoImageContent}` : null;
        if (!logo) {
          return
        }
        location.logo = logo;
      },
      error: (err: HttpErrorResponse): void => {
        this.messageService.add({
          key: 'settings',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.detail
        })
      }
    })
  }

  onPrintQrCodes(locId: string) {
    this.ref = this.dialogService.open(PrintQrComponent, {
      width: '40rem',
      closable: true,
      modal: true,
      data: {
        locId: locId
      },
      baseZIndex: 10000,
      contentStyle: { overflow: 'auto' },
    })

    this.ref.onClose.subscribe((response: {
      language?: string,
      roomStartNumber?: string,
      roomEndNumber?: string,
      submitted: boolean
    }) => {
      if (response && response.submitted) {
        const floor = {
          roomStartNumber: Number(response.roomStartNumber),
          roomEndNumber: Number(response.roomEndNumber),
        }
        const params = toHttpParams({ ...floor, location: locId, lang: response.language })
        this.tenantService.getQrCodes(params).subscribe({
          next: (blob: Blob) => {
            const fileName = this.ts.instant(`settings.file_name_QR`, {
              roomStartNumber: floor.roomStartNumber,
              roomEndNumber: floor.roomEndNumber,
              date: format(new Date(), 'dd-MM-yyyy_H_mm')
            })
            saveAs(blob, fileName);
            this.messageService.add({
              key: 'settings',
              severity: 'success',
              summary: this.ts.instant('settings.toast.qr_success.summary'),
              detail: this.ts.instant('settings.toast.qr_success.detail'),
            })
          },
          error: () => {
            this.messageService.add({
              key: 'settings',
              severity: 'error',
              summary: this.ts.instant('settings.toast.qr_error.summary'),
              detail: this.ts.instant('settings.toast.qr_error.detail'),
            })
          }
        })
      }
    })
  }

  onCategoryClick($event: SelectButtonOptionClickEvent, locId: string, locCategories: ICategory[], index: number) {
    const categoryId = $event.option.id;
    const selectedCategory = locCategories.filter((c: ICategory) => c.id === categoryId)[0];
    const state = selectedCategory ? 'disable' : 'enable';
    this.tenantService.toggleTenantCategoryByLocation(locId, categoryId, state).subscribe({
      next: () => {
        this.messageService.add({
          key: 'settings',
          severity: 'success',
          summary: this.ts.instant('settings.toast.cat_success.summary'),
          detail: this.ts.instant('settings.toast.cat_success.detail'),
        })
        this.initTenantLocations();
      },
      error: (_: HttpErrorResponse): void => {
        this.messageService.add({
          key: 'settings',
          severity: 'error',
          detail: this.ts.instant('commons.toast.category_not_disabled')
        })
        this.selectedCategories[index].push(selectedCategory.id);
        this.categories = [...this.categories];
      }
    })
  }

  saveCategoriesTranslations(categoriesTranslationsFormCtrl: FormGroup) {
    const formVal = categoriesTranslationsFormCtrl.value;
    const translations = formVal.categories.map((ct: { id: number, ro: string, en: string, tr: string }): ICategoryTranslation => {
      return {
        id: ct.id,
        name : {
          ro: ct.ro,
          en: ct.en,
          tr: ct.tr
        }
      }
    })
    this.tenantService.updateCategoryTranslations(translations).subscribe({
      next:() =>{
        this.messageService.add({
          key: 'settings',
          severity: 'success',
          summary: this.ts.instant('settings.toast.cat_translated_success.summary'),
          detail: this.ts.instant('settings.toast.cat_translated_success.detail'),
        })
        this.initTenantLocations();
      },
      error:(err: HttpErrorResponse): void => {
        this.messageService.add({
          key: 'settings',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
        })
      }
    })
  }

  private initTenantProfile(): void {
    this.tenantService.getTenantProfile().subscribe((response: ITenantProfile) => {
      this.tenantFormCtrl.setValue(response);
      this.tenantFormCtrl.disable();
    })
  }

  private initTenantLocations(): void {
    this.tenantService.getTenantLocations().subscribe((response: ITenant) => {
      this.locations = response.locations;
      this.categories = response.categories;
      this.locations.forEach((l: ILocation) => {
        const selectedCategoriesByLocation: number[] = l.categories.map((c: ICategory) => c.id);
        this.selectedCategories.push(selectedCategoriesByLocation)
        l.logo = l.logoImageContent ? `data:${l.logoImageType};base64,${l.logoImageContent}` : undefined;
        l.floors = l.floors.map((f: IFloor) => this.newLocationFloor(f))
        l.floors.push(this.newLocationFloor());
      })

    })
  }

  private initCategoriesTranslations(): void {
    this.tenantService.getCategoryTranslations().subscribe({
      next: (response: ICategoryTranslation[]) => {
        response.forEach((ct: ICategoryTranslation) => {
          this.categoriesFormArr.push(this.newCategoryTranslation(ct))
        })
      }
    })
  }


  private newCategoryTranslation(ct: ICategoryTranslation): FormGroup {
    return this.fb.group({
      id: [ct.id],
      ro: [ct.name.ro, Validators.required],
      en: [ct.name.en, Validators.required],
      tr: [ct.name.tr, Validators.required]
    })
  }

  private newLocationFloor(f?: IFloor): IFloor {
    return {
      name: f ? f.name : '',
      roomStartNumber: f ? padNumbers(f.roomStartNumber, 4) : '',
      roomEndNumber: f ? padNumbers(f.roomEndNumber, 4) : ''
    }
  }
}
