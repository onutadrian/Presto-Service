import { Component, Input } from '@angular/core';

import { AvatarModule } from 'primeng/avatar';
import { BadgeModule } from 'primeng/badge';
import { UserStatus } from '@app/core/enums/user-status.enum';
import { RouterLink } from '@angular/router';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';
import { TranslateModule } from '@ngx-translate/core';
import { environment } from '@env/environment';
import { IsGrantedModule } from '@app/core/directives/is-granted/is-granted.module';
import { UserRole } from '@app/core/enums/user-role.enum';

@Component({
  selector: 'app-team',
  standalone: true,
  imports: [TranslateModule, AvatarModule, BadgeModule, RouterLink, IsGrantedModule],
  templateUrl: './team.component.html',
  styleUrls: ['./team.component.scss']
})
export class TeamComponent {
  @Input() team: ITeamMember[] = [];
  protected readonly UserStatus = UserStatus;
  protected readonly imagePath = environment.IMAGES_PUBLIC_URL;
  protected readonly UserRole = UserRole;
}
