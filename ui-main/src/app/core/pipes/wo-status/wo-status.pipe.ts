import { Pipe, PipeTransform } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';

@Pipe({
  name: 'woStatus',
  standalone: true
})
export class WoStatusPipe implements PipeTransform {
  constructor(
    private ts: TranslateService
  ) {
  }

  //TODO: this needs to be refactored
  transform(value: WorkOrderStatus, isAction: boolean): string {
    switch (value){
      case WorkOrderStatus.Assigned:
        if(!isAction){
          return this.ts.instant('commons.work_order_status.assigned')
        }
        return this.ts.instant('commons.work_order_action.assigned')
      case WorkOrderStatus.Started:
        if(!isAction){
          return this.ts.instant('commons.work_order_status.started');
        }
        return this.ts.instant('commons.work_order_action.started');
      case WorkOrderStatus.Resolved:
        if(!isAction){
          return this.ts.instant('commons.work_order_status.resolved');
        }
        return this.ts.instant('commons.work_order_action.resolved');
      default:
        return this.ts.instant('commons.status.not_found');
    }
  }

}
