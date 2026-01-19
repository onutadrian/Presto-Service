import { Pipe, PipeTransform } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { UserStatus } from '@app/core/enums/user-status.enum';

@Pipe({
  name: 'userStatus',
  standalone: true
})
export class UserStatusPipe implements PipeTransform {
  constructor(
    private ts: TranslateService
  ) {
  }

  transform(value: UserStatus, ...args: unknown[]): string {
    switch (value){
      case UserStatus.Available:
        return this.ts.instant('commons.status.available')
      case UserStatus.Busy:
        return this.ts.instant('commons.status.busy');
      case UserStatus.Inactive:
        return this.ts.instant('commons.status.inactive');
      default:
        return this.ts.instant('commons.status.not_found');
    }
  }

}
