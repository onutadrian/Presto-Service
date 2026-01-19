import { Pipe, PipeTransform } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { UserRole } from '@app/core/enums/user-role.enum';

@Pipe({
  name: 'role'
})
export class RolePipe implements PipeTransform {
  constructor(private ts: TranslateService) {
  }

  transform(value: string, ...args: unknown[]): string {
    switch (value) {
      case UserRole.Administrator:
        return this.ts.instant('commons.role.admin');
      case UserRole.SuperAdmin:
        return this.ts.instant('commons.role.super_user');
      case UserRole.Reception:
        return this.ts.instant( 'commons.role.reception');
      case UserRole.User:
        return this.ts.instant('commons.role.user')
      case UserRole.TeamLead:
        return this.ts.instant('commons.role.team_lead')
      default:
        return this.ts.instant('commons.role.not_found');
    }
  }

}
