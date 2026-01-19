import { Component, EventEmitter, inject, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TableModule, TablePageEvent, TableRowSelectEvent, TableRowUnSelectEvent } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { Priority } from '@app/core/enums/priority.enum';
import { AvatarModule } from 'primeng/avatar';
import { ButtonModule } from 'primeng/button';
import { IWorkOrder } from '@app/core/models/work-order/work-order.model';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { Pagination } from '@app/core/models/pagination/pagination.model';
import { IDatatable } from '@app/core/models/data-table/data-table.model';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { HttpParams } from '@angular/common/http';
import { toHttpParams } from '@app/core/helpers/query-params';
import { WorkOrdersService } from '@app/core/services/work-orders/work-orders.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { AvatarGroupModule } from 'primeng/avatargroup';
import { TooltipModule } from 'primeng/tooltip';
import { environment } from '@env/environment';

@Component({
  selector: 'app-work-orders-table',
  standalone: true,
  imports: [CommonModule, TranslateModule, TableModule, TagModule, AvatarModule, ButtonModule, AvatarGroupModule, TooltipModule],
  templateUrl: './work-orders-table.component.html',
  styleUrls: ['./work-orders-table.component.scss']
})
export class WorkOrdersTableComponent implements OnInit, OnChanges {
  readonly ts = inject(TranslateService);
  readonly locale = this.ts.currentLang;
  readonly priority = Priority;
  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  @Input() workOrdersStatus: WorkOrderStatus | undefined;

  @Input() showWorkTimeColumn: boolean = false;
  @Output() onSelectWorkOrder = new EventEmitter<any>();

  @Input() selectedWorkOrders: IWorkOrder[] = [];
  @Input() refreshWorkOrders: string | undefined;

  @Input() params: HttpParams | undefined;

  pagination: Pagination = new Pagination();
  workOrders: IWorkOrder[] = [];

  constructor(
    private workOrderService: WorkOrderService,
    private workOrdersService: WorkOrdersService
  ) {
  }

  ngOnChanges(changes: SimpleChanges) {
    const isInitialization = Object.keys(changes).some((key: string): boolean => changes[key].isFirstChange());
    if (isInitialization) {
      return;
    }
    if (changes['refreshWorkOrders']) {
      this.initWorkOrders();
    }

    if (changes['params']) {
      this.initWorkOrders()
    }
  }

  ngOnInit() {
    this.initWorkOrders();
  }

  displayWorkOrderDetails(workOrder: IWorkOrder): void {
    this.workOrderService.displayWorkOrderDetails = workOrder.id;
  }

  onPage($event: TablePageEvent) {
    this.pagination.currentPage = $event.first / $event.rows;
    this.initWorkOrders();
  }

  initWorkOrders(): void {
    const params: HttpParams = toHttpParams({page: this.pagination.currentPage, size: this.pagination.size, ...this.params});
    this.workOrdersService.getWorkOrders(this.workOrdersStatus!, params).subscribe((response: IDatatable<IWorkOrder>): void => {
      this.workOrders = response.results;
      this.pagination.totalItems = response.totalItems;
    })
  }

  onRowSelect(_: TableRowSelectEvent) {
    this.onSelectWorkOrder.emit({status: this.workOrdersStatus, workOrders:this.selectedWorkOrders})
  }

  onRowUnselect(_: TableRowUnSelectEvent) {
    this.onSelectWorkOrder.emit({status: this.workOrdersStatus, workOrders:this.selectedWorkOrders})
  }
}
