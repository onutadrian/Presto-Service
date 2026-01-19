import { Component, Input } from '@angular/core';

import { ICardStats } from '@app/core/models/stats/stats.model';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-wo-stats-card',
  standalone: true,
  imports: [TranslateModule],
  templateUrl: './wo-stats-card.component.html',
  styleUrls: ['./wo-stats-card.component.scss']
})
export class WoStatsCardComponent {
  @Input() cardStats: ICardStats | undefined;

}
