import { Component } from '@angular/core';

import { DropdownModule } from 'primeng/dropdown';
import { FormsModule } from '@angular/forms';
import { Priority } from '@app/core/enums/priority.enum';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { ButtonModule } from 'primeng/button';
import { TranslateModule } from '@ngx-translate/core';
import { DynamicDialogRef } from 'primeng/dynamicdialog';

@Component({
  selector: 'app-wo-priority',
  standalone: true,
  imports: [DropdownModule, FormsModule, ButtonModule, TranslateModule],
  templateUrl: './wo-priority.component.html',
  styleUrls: ['./wo-priority.component.scss']
})
export class WoPriorityComponent {
  readonly priorities = this.dp.workOrderPriorities;
  priority: Priority = Priority.Normal;

  constructor(
    public ref: DynamicDialogRef,
    private dp: DropdownService
  ) {
  }

}
