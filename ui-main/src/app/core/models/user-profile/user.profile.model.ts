import { UserRole } from '@app/core/enums/user-role.enum';


export interface IUserProfile {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone: string;
  roles: UserRole[]
  locations: [];
  selectedLocation: null;
  unavailabilities: []; // what is this ?
  enabled: boolean;
  mfaEnabled: boolean;
  language: string;
  tenantId: string;
  profileImage: string;
  profileImageName: null |string;
  profileImageType: null | string;
  profileImageContent: null | string;
  onboardingCompleted: boolean;
}
