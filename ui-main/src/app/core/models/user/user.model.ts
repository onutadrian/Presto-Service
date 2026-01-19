import { ILocationItem } from '@app/core/models/location/location.model';
import { UserRole } from '@app/core/enums/user-role.enum';
import { UserStatus } from '@app/core/enums/user-status.enum';

export interface IUser {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  role: string;
  locations: ILocationItem[];
}

export interface IUserItem {
    id: number;
    name: string;
    role: UserRole;
    profileImage: null;
    profileImageType: null;
    status: UserStatus;
    phone: null;
    email: string;
    waiting: number;
    urgent: number;
    normal: number;
}
