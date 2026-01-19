import { UserStatus } from '@app/core/enums/user-status.enum';

export interface ITeamMember {
  id: number;
  name: string;
  profileImage: null;
  profileImageType: null;
  status: UserStatus
}
