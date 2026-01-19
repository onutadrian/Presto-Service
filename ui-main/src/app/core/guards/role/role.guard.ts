import { ActivatedRouteSnapshot, CanActivateFn, RouterStateSnapshot } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '@app/core/services/auth/auth.service';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { IUserProfile } from '@app/core/models/user-profile/user.profile.model';
import { UserRole } from '@app/core/enums/user-role.enum';

export const roleGuard: CanActivateFn = (next: ActivatedRouteSnapshot, __: RouterStateSnapshot): boolean => {
  const profileService: UserProfileService = inject(UserProfileService);
  const authService: AuthService = inject(AuthService);
  const userProfile: IUserProfile = profileService.getLocalStoreUserProfile() as IUserProfile;
  const userRoles: UserRole[] = userProfile.roles;

  const routeGuardRoles = next.data['role'] as Array<UserRole>;

  if (routeGuardRoles && !routeGuardRoles.some((role: UserRole) => userRoles.includes(role))) {
    authService.logout();
    return false;
  }
  return true;
};



