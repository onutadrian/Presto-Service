import { Component } from '@angular/core';

import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { TranslateModule } from '@ngx-translate/core';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { DynamicDialogConfig, DynamicDialogRef } from 'primeng/dynamicdialog';
import { Priority } from '@app/core/enums/priority.enum';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-priority-dialog',
  standalone: true,
  imports: [ButtonModule, DropdownModule, TranslateModule, FormsModule],
  templateUrl: './priority-dialog.component.html'
})
export class PriorityDialogComponent {
  readonly priorities = this.dp.workOrderPriorities;
  priority: Priority = this.cfg.data.priority;

  constructor(
    public ref: DynamicDialogRef,
    public cfg: DynamicDialogConfig,
    private dp: DropdownService
  ) {
  }
}
