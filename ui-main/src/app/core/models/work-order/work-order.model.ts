import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { Priority } from '@app/core/enums/priority.enum';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';

export interface IWorkOrder {
  id: number;
  category: string;
  creationDateTime: string;
  currentWorkTime: string;
  startDateTime: string;
  resolutionTime: string;
  description: string;
  priority: Priority;
  status: WorkOrderStatus;
  team: ITeamMember[];
}
