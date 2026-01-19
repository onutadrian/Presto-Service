import { Component, Input } from '@angular/core';
import { Priority } from '@app/core/enums/priority.enum';
import { AvatarGroupModule } from 'primeng/avatargroup';
import { AvatarModule } from 'primeng/avatar';
import { NgClass } from '@angular/common';
import { TooltipModule } from 'primeng/tooltip';
import { ICalendarDay } from '@app/core/models/calendar/caledar-day.model';
import { environment } from '@env/environment';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { IWorkOrder } from '@app/core/models/work-order/work-order.model';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-mc-day-view',
  standalone: true,
  imports: [
    TranslateModule,
    AvatarGroupModule,
    AvatarModule,
    NgClass,
    TooltipModule
  ],
  templateUrl: './mc-day-view.component.html',
  styleUrl: './mc-day-view.component.scss'
})
export class McDayViewComponent {
  protected readonly Priority = Priority;
  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  @Input() workOrdersByDay: ICalendarDay | undefined;

  constructor(
    private workOrderService: WorkOrderService
  ) {
  }

  displayWorkOrderDetails(workOrder: IWorkOrder): void {
    this.workOrderService.displayWorkOrderDetails = workOrder.id;
  }
}
