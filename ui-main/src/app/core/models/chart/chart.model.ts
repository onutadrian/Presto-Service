import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { Priority } from '@app/core/enums/priority.enum';
import { TranslateService } from '@ngx-translate/core';

export interface IBarChart {
  barChartLabels: string[];
  barChartData: { data: string[], label: string }[]
}


export interface IDataset {
  label: string,
  data: string[];
}

export class BarChartDataset {
  label = '';
  status: string = '';
  borderRadius = 3;
  backgroundColor = '000';
  borderColor = '000';
  data: string[] = [];

  constructor(private ts: TranslateService, dto?: IDataset) {
    if (!dto) {
      return;
    }
    this.label = this.getLabelTranslation(dto.label);
    this.status = dto.label;
    this.backgroundColor = this.getBarColor();
    this.borderColor = this.getBarColor();
    this.data = dto.data;
  }

  getLabelTranslation(label: string): string {
    switch (label){
      case WorkOrderStatus.Assigned:
        return this.ts.instant('commons.labels.waiting');
      case WorkOrderStatus.Started:
        return this.ts.instant('commons.labels.in_progress');
      case WorkOrderStatus.Resolved:
        return this.ts.instant('commons.labels.resolved');
      case Priority.Normal:
        return this.ts.instant('commons.labels.normal');
      case Priority.Urgent:
        return this.ts.instant('commons.labels.urgent');
      default:
        return this.ts.instant('commons.labels.not_found');
    }
  }

  getBarColor(): string {
    const documentStyle = getComputedStyle(document.documentElement);
    let color;
    switch (this.status) {
      case WorkOrderStatus.Assigned:
        color = '--menteno-brown-primay-200';
        break;
      case WorkOrderStatus.Started:
        color = '--menteno-purple-500';
        break;
      case WorkOrderStatus.Resolved:
        color = '--menteno-beige-500';
        break;
      case Priority.Urgent:
        color = '--menteno-urgent-pill';
        break;
      case Priority.Normal:
        color = '--menteno-normal-pill';
        break;
      default:
        color = '--surface-200'
        break;
    }
    return documentStyle.getPropertyValue(color);
  }
}
