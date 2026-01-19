import { IWorkOrder } from '@app/core/models/work-order/work-order.model';

export interface ISummary {
  ASSIGNED: IWorkOrder[]
  RESOLVED: IWorkOrder[]
  STARTED: IWorkOrder[]
}
