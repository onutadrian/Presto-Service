import { IActivity } from '@app/core/models/activity/activity.model';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';

export interface ITeamActivity {
  team: ITeamMember[];
  activities: IActivity[];
}
