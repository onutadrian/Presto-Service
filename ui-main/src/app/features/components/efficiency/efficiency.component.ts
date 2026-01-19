import { Component, Input } from '@angular/core';

import { IEfficiency } from '@app/core/models/efficiency/efficiency.model';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-efficiency',
  standalone: true,
  imports: [TranslateModule],
  templateUrl: './efficiency.component.html',
  styleUrls: ['./efficiency.component.scss']
})
export class EfficiencyComponent {
  @Input() efficiency: IEfficiency | undefined
}
