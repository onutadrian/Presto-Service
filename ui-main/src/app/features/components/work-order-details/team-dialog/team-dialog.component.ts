import { Component } from '@angular/core';

import { AutoCompleteCompleteEvent, AutoCompleteModule } from 'primeng/autocomplete';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { AvatarModule } from 'primeng/avatar';
import { DynamicDialogConfig } from 'primeng/dynamicdialog';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';
import { UsersService } from '@app/core/services/users/users.service';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { environment } from '@env/environment';

@Component({
  selector: 'app-team-dialog',
  standalone: true,
  imports: [TranslateModule, AutoCompleteModule, FormsModule, ButtonModule, TranslateModule, AvatarModule, ToastModule],
  templateUrl: './team-dialog.component.html',
  styleUrls: ['./team-dialog.component.scss'],
})
export class TeamDialogComponent {
  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  selectedMember: ITeamMember | undefined;

  suggestions: ITeamMember[] = [];
  team: ITeamMember[] = this.dialogConfig.data.team;

  constructor(
    public dialogConfig: DynamicDialogConfig,
    private ts: TranslateService,
    private usersService: UsersService,
    private messageService: MessageService
  ) {
  }

  searchMember($event: AutoCompleteCompleteEvent) {
    const query: string = $event.query;
    const categoryId = this.dialogConfig.data.categoryId;
    this.usersService.getUsersByCategory(query, categoryId).subscribe((response: ITeamMember[]): void => {
      this.suggestions = response;
    })
  }

  addMember(member?: ITeamMember): void {
    if (!member) {
      return;
    }
    const isAlreadyAdded = this.team.filter((m: ITeamMember) => m.id === member.id)[0];

    if (isAlreadyAdded) {
      this.messageService.add({
        key: 'feat',
        severity: 'error',
        summary: this.ts.instant('work-order.toaster.team_member_err.summary'),
        detail: this.ts.instant('work-order.toaster.team_member_err.detail', {member: member.name}),
      })
      return;
    }

    this.team.push(member);
    this.selectedMember = undefined;
  }

  removeMember(i: number): void {
    this.team.splice(i, 1);
  }
}
