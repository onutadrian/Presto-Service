import { Component } from '@angular/core';
import { DropdownChangeEvent } from 'primeng/dropdown';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { saveAs } from 'file-saver';
import { ReportsService } from '@app/core/services/reports/reports.service';
import { format } from 'date-fns';
import { Observable } from 'rxjs';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { IReport } from '@app/core/models/report/report.model';
import { HttpErrorResponse } from '@angular/common/http';
import { MessageService } from 'primeng/api';
import { MultiSelectChangeEvent } from 'primeng/multiselect';
import { DropdownItem } from '@app/core/models/dropdown/dropdown-item.model';
import { toHttpParams } from '@app/core/helpers/query-params';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-reports',
  templateUrl: './reports.component.html',
  styleUrls: ['./reports.component.scss'],
  providers: [MessageService]
})
export class ReportsComponent {
  users$: Observable<any> = this.dp.getDropdownList('users')
  categories$: Observable<any> = this.dp.getDropdownList('categories')

  reportFormCtrl: FormGroup = new FormGroup({
    users: new FormControl(null),
    categories: new FormControl(null),
    range: new FormControl([], Validators.required)
  })

  createReportLoading = false;

  constructor(
    private reportsService: ReportsService,
    private ts: TranslateService,
    private dp: DropdownService,
    private messageService: MessageService
  ) {
  }

  generateReport(): void {
    const formVal = this.reportFormCtrl.getRawValue();
    const startDate = formVal.range[0];
    const endDate = formVal.range[1] ? formVal.range[1] : formVal.range[0];
    const params: IReport = {
      users: formVal.users,
      categories: formVal.categories,
      startDate: format(startDate, 'yyyy-MM-dd'),
      endDate: format(endDate, 'yyyy-MM-dd')
    }
    this.createReportLoading = true

    this.reportsService.generateReport(params).subscribe({
      next: (blob: Blob): void => {
        this.createReportLoading = false;
        saveAs(blob, `Raport_menteno_generate_${format(new Date(), 'dd-MM-yyyy_hh_mm')}`);
        this.messageService.add({
          key: 'reports',
          severity: 'success',
          summary: this.ts.instant('reports.toast.success.summary'),
          detail: this.ts.instant('reports.toast.success.detail'),
        })
      },
      error: (_: HttpErrorResponse) => {
        this.createReportLoading = false;
        this.messageService.add({
          key: 'reports',
          severity: 'error',
          summary: this.ts.instant('reports.toast.error.summary'),
          detail: this.ts.instant('reports.toast.error.detail'),
        })
      }
    })

  }

  onSelectCategories($event: DropdownChangeEvent): void {
    const categories = $event.value;
    if (categories.length) {
      this.reportFormCtrl.get(`users`)?.disable();
      return;
    }
    this.reportFormCtrl.get(`users`)?.enable();
  }


  onSelectUsers($event: MultiSelectChangeEvent): void {
    const users = $event.value;
    if (users.length) {
      this.reportFormCtrl.get(`categories`)?.disable();
      return
    }
    this.reportFormCtrl.get(`categories`)?.enable();
  }

  onUsersPanelHide() {
    const users = this.reportFormCtrl.get('users')?.value as number[];
    const params = toHttpParams({users: [...users]});
    this.dp.getDropdownList('categories', params).subscribe((response: DropdownItem[]) => {
      const categories = response.map((c: DropdownItem) => c.value);
      this.reportFormCtrl.get('categories')?.setValue(categories);
    })
  }

}
