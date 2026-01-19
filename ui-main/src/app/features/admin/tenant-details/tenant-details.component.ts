import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';

import { MessageService, SharedModule } from 'primeng/api';
import { SidebarModule } from 'primeng/sidebar';
import { TranslateModule } from '@ngx-translate/core';
import { PaginatorModule } from 'primeng/paginator';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { ButtonModule } from 'primeng/button';
import { TenantService } from '@app/core/services/tenant/tenant.service';
import { HttpErrorResponse } from '@angular/common/http';
import { ITenantApi } from '@app/core/models/tenant/tenant.model';
import { Patterns } from '@app/core/patterns/patterns';
import { PasswordRulesComponent } from '@app/features/components/password-rules/password-rules.component';

@Component({
  selector: 'app-tenant-details',
  standalone: true,
  imports: [SharedModule, SidebarModule, TranslateModule, PaginatorModule, ReactiveFormsModule, InputTextModule, PasswordModule, ButtonModule, PasswordRulesComponent],
  templateUrl: './tenant-details.component.html'
})
export class TenantDetailsComponent implements OnInit {
  @Input() id: string | undefined;
  @Input() displayUserDetails = false;
  @Output() closeTenantDetailsOverlay = new EventEmitter<boolean>;

  readonly languages = this.dp.languages;
  tenantFormCtrl: FormGroup = this.fb.group({});


  constructor(
    private fb: FormBuilder,
    private dp: DropdownService,
    private messageService: MessageService,
    private tenantService: TenantService
  ) {
  }

  ngOnInit() {
    this.initTenantForm();
  }

  get password(): FormControl {
    return <FormControl>this.tenantFormCtrl.controls['initialPassword'];
  }

  hide(): void {
    this.closeTenantDetailsOverlay.emit(false);
  }

  saveTenant(form: FormGroup): void {
    const tenant = form.value;
    this.tenantService.addTenant(tenant).subscribe({
      next: () => {
        this.closeTenantDetailsOverlay.emit(true);
      },

      error: (err: HttpErrorResponse): void => {
        this.messageService.add({
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
          key: 'tenants'
        });
      }
    })
  }

  updateTenant(form: FormGroup): void {
    const tenant = form.getRawValue();
    this.tenantService.updateTenant(tenant).subscribe({
      next: () => {
        this.closeTenantDetailsOverlay.emit(true);
      },
      error: (err: HttpErrorResponse): void => {
        this.messageService.add({
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
          key: 'tenants'
        });
      }
    })
  }

  private initTenantForm(): void {
    this.tenantFormCtrl = this.fb.group({
      id: [],
      name: ['', Validators.required],
      allowedLocations: [null, Validators.required],
      allowedRooms: [null, Validators.required],
      accountFirstName: ['', Validators.required],
      accountLastName: ['', Validators.required],
      contactPhone: ['', Validators.required],
      accountEmail: ['', [Validators.required, Validators.email]],
      billingAddress: [],
      enabled: [],
      initialPassword: ['',
        {
          nonNullable: true, validators: [
            Validators.minLength(8),
            Validators.pattern(Patterns.MIN_UPPER_MIN_LOWER),
            Validators.pattern(Patterns.SPECIAL_CHARACTERS)
          ]
        }],
      language: ['', Validators.required],
      vatId: ['', Validators.required],
    })
    this.setTenantData(this.id);
  }

  private setTenantData(id?: string): void {
    if (!id) {
      return;
    }
    this.tenantService.getTenant(id).subscribe((response: ITenantApi) => {
      this.tenantFormCtrl.setValue({...response, id})
      this.tenantFormCtrl.get('initialPassword')?.disable();
      // this.tenantFormCtrl.get('allowedLocations')?.disable();
      // this.tenantFormCtrl.get('allowedRooms')?.disable();
    })
  }
}
