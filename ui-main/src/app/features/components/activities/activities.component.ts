import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { NoDataCardComponent } from '@app/features/dashboard/no-data-card/no-data-card.component';
import { IActivity } from '@app/core/models/activity/activity.model';
import { AvatarModule } from 'primeng/avatar';
import { WoStatusPipe } from '@app/core/pipes/wo-status/wo-status.pipe';
import { TranslateModule } from '@ngx-translate/core';
import { environment } from '@env/environment';

@Component({
  selector: 'app-activities',
  standalone: true,
  imports: [CommonModule,TranslateModule, NoDataCardComponent, AvatarModule, WoStatusPipe],
  templateUrl: './activities.component.html',
  styleUrls: ['./activities.component.scss']
})
export class ActivitiesComponent implements OnInit {
  @Input() activities: IActivity [] = []
  imagePath = environment.IMAGES_PUBLIC_URL;


  constructor(
    private workOrderService: WorkOrderService
  ) {
  }

  ngOnInit() {

  }

  onDisplayWorkOrder(id: number) {
    this.workOrderService.displayWorkOrderDetails = id;
  }
}
