import { Component, HostListener, OnInit } from '@angular/core';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { WorkOrdersService } from '@app/core/services/work-orders/work-orders.service';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { forkJoin, Observable, switchMap } from 'rxjs';
import { IDatatable } from '@app/core/models/data-table/data-table.model';
import { IWorkOrder } from '@app/core/models/work-order/work-order.model';
import { toHttpParams } from '@app/core/helpers/query-params';
import { TranslateService } from '@ngx-translate/core';
import { ConfirmationService } from 'primeng/api';
import { Priority } from '@app/core/enums/priority.enum';
import { DialogService, DynamicDialogRef } from 'primeng/dynamicdialog';
import { WoPriorityComponent } from '@app/features/work-orders/wo-priority/wo-priority.component';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { HttpParams } from '@angular/common/http';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { FormArray, FormBuilder, FormControl, FormGroup } from '@angular/forms';
import { DropdownItem } from '@app/core/models/dropdown/dropdown-item.model';
import { MultiSelectChangeEvent } from 'primeng/multiselect';

@Component({
  selector: 'app-work-orders',
  templateUrl: './work-orders.component.html',
  styleUrls: ['./work-orders.component.scss'],
  providers: [ConfirmationService]
})
export class WorkOrdersComponent implements OnInit {
  protected readonly WorkOrderStatus = WorkOrderStatus;
  protected readonly Priority = Priority;
  readonly userProfile = this.userProfileService.getLocalStoreUserProfile();

  @HostListener('scroll', ['$event'])
  onScroll(event: Event, status: WorkOrderStatus, type: string): void {
    const element = event.target as HTMLElement;
    // const offset = 10; // Adjust this value as needed
    if (element.scrollHeight - element.scrollTop === element.clientHeight) {
      this.fetchNextPage(status, type);
    }
  }

  currentWorkOrdersStatus: WorkOrderStatus | undefined;
  currentSelectedWorkOrders: IWorkOrder[] = [];


  markAsDoneAction: boolean = false;
  changePriorityAction: boolean = false;
  deleteAction: boolean = false

  workOrders: { [key: string]: { items: IWorkOrder[], currentPage: number } } = {
    woAssigned: {
      items: [],
      currentPage: 0
    },
    woStarted: {
      items: [],
      currentPage: 0
    },
    woResolved: {
      items: [],
      currentPage: 0
    },
    woLate: {
      items: [],
      currentPage: 0
    },
  }

  displayType: 'grid' | 'table' = 'grid';

  tabActiveIndex = 0;
  tabPanels = [
    {
      header: this.ts.instant('commons.labels.in_progress'),
      status: WorkOrderStatus.Started,
      woKey: 'woStarted',
      showWorkTimeColumn: true
    },
    {
      header: this.ts.instant('commons.labels.waiting'),
      status: WorkOrderStatus.Assigned,
      woKey: 'woAssigned',
      showWorkTimeColumn: false
    },
    {
      header: this.ts.instant('commons.labels.resolved'),
      status: WorkOrderStatus.Resolved,
      woKey: 'woResolved',
      showWorkTimeColumn: true
    },
    {
      header: this.ts.instant('commons.labels.late'),
      status: WorkOrderStatus.Late,
      woKey: 'woLate',
      showWorkTimeColumn: false
    }
  ]

  refreshWorkOrders = new Date().toUTCString();

  ref: DynamicDialogRef | undefined;

  displayFilters: boolean = false;


  filtersFormCtrl: FormGroup = this.fb.group({
    team: new FormControl(null),
    priority: new FormControl(null),
    category: new FormControl(null)
  });

  categories: DropdownItem[] = [];
  users: DropdownItem[] = [];
  priority: Priority | undefined;

  constructor(
    public dialogService: DialogService,
    private userProfileService: UserProfileService,
    private fb: FormBuilder,
    private dp: DropdownService,
    private workOrderService: WorkOrderService,
    private workOrdersService: WorkOrdersService,
    private confirmationService: ConfirmationService,
    private ts: TranslateService
  ) {
  }

  get category(): FormArray {
    return this.filtersFormCtrl.get('category') as FormArray;
  }

  ngOnInit(): void {
    this.initCategoriesAndUsers();
  }

  fetchNextPage(status: WorkOrderStatus, type: string): void {
    const page = this.workOrders[type].currentPage + 1;
    const formVal = this.filtersFormCtrl.getRawValue();
    const params: HttpParams = toHttpParams({
      team: formVal.team && formVal.team.length ? formVal.team : undefined,
      priority: formVal.priority ?? null,
      category: formVal.category && formVal.category.length ? formVal.category : undefined,
      page: page, size: 10
    });
    this.workOrdersService.getWorkOrders(status, params).subscribe((response: IDatatable<IWorkOrder>) => {
      this.workOrders[type].items = this.workOrders[type].items.concat(response.results);
      this.workOrders[type].currentPage = response.currentPage;
    });
  }

  hasFilterValues(): boolean {
    return Object.values(this.filtersFormCtrl.value).some(value => {
      if (value === null || value === undefined) {
        return false;
      }
      if (Array.isArray(value)) {
        return value.length > 0;
      }
      if (typeof value === 'string') {
        return value.trim().length > 0;
      }
      return true;
    });
  }

  onNewWorkOrder() {
    this.workOrderService.displayCreateNewWorkOrder = true;
  }

  onWorkOrderSelect({status, workOrders}: { status: WorkOrderStatus, workOrders: IWorkOrder[] }) {
    this.currentWorkOrdersStatus = status;
    this.currentSelectedWorkOrders = workOrders

    this.markAsDoneAction = [WorkOrderStatus.Started].includes(status);
    this.changePriorityAction = [WorkOrderStatus.Started, WorkOrderStatus.Late, WorkOrderStatus.Assigned].includes(status);
    this.deleteAction = [WorkOrderStatus.Started, WorkOrderStatus.Resolved].includes(status);
  }

  markAsDone(currentSelectedWorkOrders: IWorkOrder[]) {
    const woIds = currentSelectedWorkOrders.map((wo: IWorkOrder) => wo.id);
    this.confirmBulkAction(woIds, 'mark-finished');
  }

  deleteWorkOrders(currentSelectedWorkOrders: IWorkOrder[]) {
    const woIds = currentSelectedWorkOrders.map((wo: IWorkOrder) => wo.id);
    this.confirmBulkAction(woIds, 'delete');
  }

  changePriority(currentSelectedWorkOrders: IWorkOrder[]) {
    const woIds = currentSelectedWorkOrders.map((wo: IWorkOrder) => wo.id);
    this.ref = this.dialogService.open(WoPriorityComponent, {
      header: this.ts.instant('work-orders.dialog.change_priority_title'),
      width: '27rem',
      height: '17rem',
      baseZIndex: 10000,
    });

    this.ref.onClose.subscribe((response: { submitted: boolean, priority: Priority }) => {
      if (!response) {
        return;
      }
      this.confirmBulkAction(woIds, 'change-priority', response.priority);
    });
  }

  applyFilters(): void {
    const formVal = this.filtersFormCtrl.getRawValue();
    const params: HttpParams = toHttpParams({
      team: formVal.team && formVal.team.length ? formVal.team : undefined,
      priority: formVal.priority ?? null,
      category: formVal.category && formVal.category.length ? formVal.category : undefined
    });
    this.initWorkOrders(params);
  }

  openFilters() {
    this.displayFilters = true;
  }

  clearFilters(): void {
    this.filtersFormCtrl.reset();
    this.filtersFormCtrl.enable();
    this.priority = undefined;
    this.initCategoriesAndUsers();
  }

  onSelectUsers($event: MultiSelectChangeEvent) {
    const users = $event.value;
    users.length ? this.filtersFormCtrl.get(`category`)?.disable() : this.filtersFormCtrl.get(`category`)?.enable();
    this.applyFilters();
  }

  onUsersPanelHide() {
    const users = this.filtersFormCtrl.get('team')?.value as number[];
    if(!users){
      return
    }
    const params = toHttpParams({users: users.length ? users.toString() : undefined});
    this.dp.getDropdownList('categories', params).subscribe((response: DropdownItem[]) => {
      const categories = response.map((c: DropdownItem) => c.value);
      this.filtersFormCtrl.get('category')?.setValue(categories);
    })
  }

  onSelectCategories($event: MultiSelectChangeEvent) {
    let categories = $event.value;
    categories.length ? this.filtersFormCtrl.get(`team`)?.disable() : this.filtersFormCtrl.get(`team`)?.enable();
    this.applyFilters();
  }

  filterWorkOrderByPriority(priority?: Priority): void {
    this.priority = priority;
    this.filtersFormCtrl.patchValue({priority});
    this.applyFilters();
  }

  private initWorkOrders(params?: HttpParams): void {
    forkJoin([
      this.workOrdersService.getWorkOrders(WorkOrderStatus.Assigned, params),
      this.workOrdersService.getWorkOrders(WorkOrderStatus.Started, params),
      this.workOrdersService.getWorkOrders(WorkOrderStatus.Resolved, params),
      this.workOrdersService.getWorkOrders(WorkOrderStatus.Late, params),
    ]).subscribe((response: IDatatable<IWorkOrder>[]) => {
      this.workOrders['woAssigned'].items = response[0].results;
      this.workOrders['woStarted'].items = response[1].results;
      this.workOrders['woResolved'].items = response[2].results;
      this.workOrders['woLate'].items = response[3].results;
    })
  }

  private initCategoriesAndUsers(params?: HttpParams): void {
    this.dp.getDropdownList('categories', params).pipe(
      switchMap((categories: DropdownItem[]) => {
        this.categories = categories;
        const params = toHttpParams({categories: categories.map((c: DropdownItem) => c.value)})
        return this.dp.getUsersByCategories(params)
      })
    ).subscribe((response: DropdownItem[]) => {
      this.users = response;
      this.initWorkOrders(params);
    })
  }

  private confirmBulkAction(woIds: number[], action: 'change-priority' | 'mark-finished' | 'delete', priority?: Priority): void {
    let header = '';
    let message = '';
    let service = new Observable();
    switch (action) {
      case "change-priority":
        header = this.ts.instant('work-orders.dialog.change_priority_header');
        message = this.ts.instant('work-orders.dialog.change_priority_message');
        service = this.workOrdersService.changePriority(woIds, priority!);
        break;
      case "mark-finished":
        header = this.ts.instant('work-orders.dialog.mark_finished_header');
        message = this.ts.instant('work-orders.dialog.mark_finished_message');
        service = this.workOrdersService.markAsFinished(woIds);
        break;
      case "delete":
        header = this.ts.instant('work-orders.dialog.delete_header');
        message = this.ts.instant('work-orders.dialog.delete_message');
        service = this.workOrdersService.deleteWorkOrders(woIds);
        break;
      default:
        break;
    }

    this.confirmationService.confirm({
      header: header,
      message: message,
      rejectButtonStyleClass: 'p-button-outlined',
      acceptLabel: this.ts.instant('commons.labels.yes'),
      rejectLabel: this.ts.instant('commons.labels.no'),
      icon: 'pi pi-info-circle text-red-500',
      accept: () => {
        service.subscribe(() => {
          this.currentSelectedWorkOrders = [];
          this.refreshWorkOrders = new Date().toUTCString();
        })
      }
    });
  }
}
