import { Component, Input } from '@angular/core';

import { AvatarGroupModule } from 'primeng/avatargroup';
import { AvatarModule } from 'primeng/avatar';
import { BadgeModule } from 'primeng/badge';
import { CardModule } from 'primeng/card';
import { TagModule } from 'primeng/tag';
import { IWorkOrder } from '@app/core/models/work-order/work-order.model';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { Priority } from '@app/core/enums/priority.enum';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { TooltipModule } from 'primeng/tooltip';
import { environment } from '@env/environment';

@Component({
  selector: 'app-work-order-card',
  standalone: true,
  imports: [AvatarGroupModule, AvatarModule, BadgeModule, CardModule, TagModule, TooltipModule],
  templateUrl: './work-order-card.component.html',
  styleUrls: ['./work-order-card.component.scss']
})
export class WorkOrderCardComponent {
  @Input() workOrder: IWorkOrder | undefined;
  readonly workOrderStatus = WorkOrderStatus;
  readonly priority = Priority;
  readonly imagePath = environment.IMAGES_PUBLIC_URL;


  constructor(
    private workOrderService: WorkOrderService
  ) {
  }

  displayWorkOrderDetails(workOrder?: IWorkOrder): void {
    this.workOrderService.displayWorkOrderDetails = workOrder!.id;
  }
}
