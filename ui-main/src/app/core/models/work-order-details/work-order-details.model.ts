import { ICategory } from '@app/core/models/category/category.model';
import { IPhoto } from '@app/core/models/photo/photo.model';
import { IRoom } from '@app/core/models/room/room.model';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';
import { Priority } from '@app/core/enums/priority.enum';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';

export interface IWorkOrderDetails {
  assignDate: string;
  category: ICategory;
  priority: Priority;
  creationDateTime?: string;
  status: WorkOrderStatus;
  createdDate: string;
  description: string;
  history: null;
  id: number;
  lastModified: string;
  photos: IPhoto[];
  comment?: string;
  lastModifiedBy?: string;
  locationName?: string;
  team: ITeamMember[];
  room: IRoom;
}
