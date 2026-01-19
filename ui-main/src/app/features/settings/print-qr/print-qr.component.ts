import { Component } from '@angular/core';

import { AutoCompleteModule } from 'primeng/autocomplete';
import { AvatarModule } from 'primeng/avatar';
import { ButtonModule } from 'primeng/button';
import { InputMaskModule } from 'primeng/inputmask';
import { FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { DynamicDialogRef } from 'primeng/dynamicdialog';
import { TranslateModule } from '@ngx-translate/core';
import { InputTextModule } from 'primeng/inputtext';
import { DropdownModule } from 'primeng/dropdown';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';

@Component({
  selector: 'app-print-qr',
  standalone: true,
  imports: [TranslateModule, AutoCompleteModule, AvatarModule, ButtonModule, InputMaskModule, FormsModule, InputTextModule, ReactiveFormsModule, DropdownModule],
  templateUrl: './print-qr.component.html',
  styleUrls: ['./print-qr.component.scss']
})
export class PrintQrComponent {
  readonly languages = this.dp.languages;

  qrFormControl: FormGroup = new FormGroup<any>({
    language: new FormControl(null, Validators.required),
    roomStartNumber: new FormControl('', [Validators.required]),
    roomEndNumber: new FormControl('', [Validators.required])
  })

  constructor(
    public ref: DynamicDialogRef,
    private dp: DropdownService
  ) {
  }

  printCodes(qrFormControl: FormGroup): void {
    const formVal = qrFormControl.value;
    this.ref.close({...formVal, submitted: true})
  }
}
