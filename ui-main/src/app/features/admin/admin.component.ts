import { Component, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { TablePageEvent } from 'primeng/table';
import { Pagination } from '@app/core/models/pagination/pagination.model';

import { HttpParams } from '@angular/common/http';
import { toHttpParams } from '@app/core/helpers/query-params';
import { IDatatable } from '@app/core/models/data-table/data-table.model';
import { TenantService } from '@app/core/services/tenant/tenant.service';
import { ITenantItem } from '@app/core/models/tenant/tenant.model';
import { ConfirmationService, MenuItem, MenuItemCommandEvent, MessageService } from 'primeng/api';
import { TranslateService } from '@ngx-translate/core';
import { TieredMenu } from 'primeng/tieredmenu';
import { TenantDetailsComponent } from '@app/features/admin/tenant-details/tenant-details.component';

@Component({
  selector: 'app-admin',
  templateUrl: './admin.component.html',
  styleUrls: ['./admin.component.scss'],
  providers: [MessageService, ConfirmationService]
})
export class AdminComponent implements OnInit {
  @ViewChild('tenantOverlayContainer', {read: ViewContainerRef})
  readonly tenantOverlayContainer!: ViewContainerRef;
  tenants: ITenantItem[] = [];
  pagination: Pagination = new Pagination();
  menuItems: MenuItem[] = [];

  constructor(
    private ts: TranslateService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private tenantService: TenantService
  ) {
  }

  ngOnInit(): void {
    this.initTenants();
  }

  showTenantMenu($event: MouseEvent, menu: TieredMenu, tenant: ITenantItem): void {
    this.initTenantMenuItems(tenant.id, tenant.enabled);
    menu.toggle($event);
  }

  onAddTenant(): void {
    this.initTenantDetails();
  }

  onPage($event: TablePageEvent) {
    this.pagination.currentPage = $event.first / $event.rows;
    this.initTenants();
  }

  private initTenants(): void {
    const params: HttpParams = toHttpParams({page: this.pagination.currentPage, size: this.pagination.size});
    this.tenantService.getTenants(params).subscribe((response: IDatatable<ITenantItem>): void => {
      this.tenants = response.results;
      this.pagination.totalItems = response.totalItems;
    })
  }

  private initTenantMenuItems(tenantId: string, enabled: boolean): void {
    this.menuItems = [
      {
        icon: 'isax isax-edit text-lg',
        label: this.ts.instant('commons.labels.edit'),
        command: (_: MenuItemCommandEvent): void => {
          this.initTenantDetails(tenantId);
        }
      },
      {
        icon: 'isax isax-profile-delete text-lg',
        label: enabled ? this.ts.instant('commons.labels.deactivate'): this.ts.instant('commons.labels.activate'),
        command: (_: MenuItemCommandEvent): void => {
          this.confirmTenantAction(tenantId, enabled)
        }
      },
    ];
  }

  private confirmTenantAction(id: string, enabled: boolean): void { //TODO: add action type
    this.confirmationService.confirm({
      message: enabled  ? this.ts.instant('admin.dialog.deactivate_client.message') : this.ts.instant('admin.dialog.activate_client.message'),
      header: enabled  ? this.ts.instant('admin.dialog.deactivate_client.header') : this.ts.instant('admin.dialog.activate_client.header'),
      rejectButtonStyleClass: 'p-button-outlined',
      acceptLabel: this.ts.instant('commons.labels.yes'),
      rejectLabel: this.ts.instant('commons.labels.no'),
      icon: 'pi pi-info-circle',
      accept: () => {
        this.tenantService.toggleTenant(id,enabled ? 'disable' : 'enable').subscribe((): void => {
          this.messageService.add({
            severity: 'success',
            summary: this.ts.instant('admin.toast.toggle.summary'),
            detail: enabled ? this.ts.instant('admin.toast.toggle.disable') : this.ts.instant('admin.toast.toggle.enabled'),
            key: 'tenants'
          });
          this.initTenants();
        })
      }
    });
  }

  private initTenantDetails(id?: string): void {
    const componentRef = this.tenantOverlayContainer.createComponent(TenantDetailsComponent);
    componentRef.instance.id = id;
    componentRef.instance.displayUserDetails = true;
    componentRef.instance.closeTenantDetailsOverlay.subscribe((submitted: boolean) => {
      if (!submitted) {
        return;
      }
      const tenantId = componentRef.instance.id;

      this.messageService.add({
        severity: 'success',
        summary: this.ts.instant('admin.toast.add_edit.summary'),
        detail: tenantId ? this.ts.instant('admin.toast.add_edit.update_detail') : this.ts.instant('admin.toast.add_edit.add_detail'),
        key: 'tenants'
      });
      this.tenantOverlayContainer.clear();
      this.initTenants();
    })
  }
}
