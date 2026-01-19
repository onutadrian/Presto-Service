import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';

export interface IActivity {
  date: string
  profileImage: null
  profileImageType: null
  resolutionTime: null
  userName: string
  workOrderId: number
  workOrderStatus: WorkOrderStatus
}
