import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AutoCompleteCompleteEvent, AutoCompleteModule } from 'primeng/autocomplete';
import { AvatarModule } from 'primeng/avatar';
import { ButtonModule } from 'primeng/button';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { DropdownModule } from 'primeng/dropdown';
import { DynamicDialogConfig, DynamicDialogRef } from 'primeng/dynamicdialog';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { Priority } from '@app/core/enums/priority.enum';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { environment } from '@env/environment';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';
import { MessageService } from 'primeng/api';
import { UsersService } from '@app/core/services/users/users.service';
import { WorkerService } from '@app/core/services/worker/worker.service';

@Component({
  selector: 'app-worker-actions-dialog',
  standalone: true,
  imports: [CommonModule, AutoCompleteModule, AvatarModule, ButtonModule, TranslateModule, DropdownModule, FormsModule],
  templateUrl: './worker-actions-dialog.component.html',
})
export class WorkerActionsDialogComponent {
  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  readonly userProfile = this.userProfileService.getLocalStoreUserProfile();
  readonly priorities = this.dp.workOrderPriorities;
  readonly categories$: Observable<any> = this.workerService.getCategoriesByWorkOrder(this.cfg.data.workOrderId)

  dialogType: 'team' | 'category' | 'priority' = this.cfg.data.dialogType;
  priority: Priority = this.cfg.data.priority;

  categoryId: number = this.cfg.data.categoryId;

  team: ITeamMember[] = this.cfg.data.team;

  suggestions: ITeamMember[] = [];
  selectedMember: ITeamMember | undefined;


  constructor(
    public ref: DynamicDialogRef,
    public cfg: DynamicDialogConfig,
    private dp: DropdownService,
    private ts: TranslateService,
    private workerService: WorkerService,
    private userProfileService: UserProfileService,
    private messageService: MessageService,
    private usersService: UsersService,
  ) {
  }

  searchMember($event: AutoCompleteCompleteEvent) {
    const query: string = $event.query;
    const categoryId = this.cfg.data.categoryId;
    this.usersService.getUsersByCategoryWithoutDetails(query, categoryId).subscribe((response: ITeamMember[]): void => {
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
        key: 'worker',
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
