import { IWorkOrder } from '@app/core/models/work-order/work-order.model';

export interface ICalendarDay {
  date: Date;
  count: number | null;
  workOrders?: IWorkOrder[];
}
