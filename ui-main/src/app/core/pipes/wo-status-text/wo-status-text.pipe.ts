import { Pipe, PipeTransform } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';

@Pipe({
  name: 'woStatusText',
  standalone: true
})
export class WoStatusTextPipe implements PipeTransform {
  constructor(
    private ts: TranslateService
  ) {
  }

  transform(value: WorkOrderStatus): string {
    switch (value) {
      case WorkOrderStatus.Assigned:
        return this.ts.instant('commons.labels.waiting')
      case WorkOrderStatus.Started:
        return this.ts.instant('commons.labels.in_progress');
      case WorkOrderStatus.Resolved:
        return this.ts.instant('commons.labels.resolved');
      case WorkOrderStatus.Late:
        return this.ts.instant('commons.labels.late');
      default:
        return this.ts.instant('commons.status.not_found');
    }
  }

}
