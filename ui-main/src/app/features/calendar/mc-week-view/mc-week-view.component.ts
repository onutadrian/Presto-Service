import { Component, inject, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AvatarGroupModule } from 'primeng/avatargroup';
import { AvatarModule } from 'primeng/avatar';
import { ICalendarDay } from '@app/core/models/calendar/caledar-day.model';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { IWorkOrder } from '@app/core/models/work-order/work-order.model';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { TooltipModule } from 'primeng/tooltip';
import { environment } from '@env/environment';

@Component({
  selector: 'app-mc-week-view',
  standalone: true,
  imports: [CommonModule, TranslateModule, AvatarGroupModule, AvatarModule, TooltipModule],
  templateUrl: './mc-week-view.component.html',
  styleUrls: ['./mc-week-view.component.scss']
})
export class McWeekViewComponent {
  @Input() currentWeekDays: Date[]  = [];
  @Input() workOrdersByDate: ICalendarDay[] = [];
  readonly ts = inject(TranslateService);
  readonly locale = this.ts.currentLang;
  readonly imagePath = environment.IMAGES_PUBLIC_URL;



  constructor(
    private workOrderService: WorkOrderService
  ) {
  }

  displayWorkOrderDetails(workOrder: IWorkOrder): void {
    this.workOrderService.displayWorkOrderDetails = workOrder.id;
  }
}
