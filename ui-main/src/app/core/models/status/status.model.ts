import { IWorkOrder } from '@app/core/models/work-order/work-order.model';

export interface IStatus {
  newWorkOrders: number;
  tabs: {[key: string] : number},
  workOrderInProgress: IWorkOrder | null;
}
