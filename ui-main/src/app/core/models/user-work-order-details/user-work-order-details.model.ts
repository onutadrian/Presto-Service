import { UserRole } from '@app/core/enums/user-role.enum';
import { UserStatus } from '@app/core/enums/user-status.enum';
import { IActivity } from '@app/core/models/activity/activity.model';

export interface IUserWorkOrderDetails {
  activities: IActivity[],
  id: number;
  firstName: string;
  lastName: string;
  role: UserRole;
  phone: number;
  profileImage: null;
  profileImageType: null;
  status: UserStatus;
  resolved: number;
  assigned: number;
  timeToStartWork: string;
  timeToResolveUrgent: string;
  timeToResolveNormal: string;
}
