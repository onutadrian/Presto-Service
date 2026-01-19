import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '@env/environment';
import { map } from 'rxjs/operators';
import { UserRole } from '@app/core/enums/user-role.enum';
import { TranslateService } from '@ngx-translate/core';
import { DropdownItem, IApiDropdownItem } from '@app/core/models/dropdown/dropdown-item.model';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { Priority } from '@app/core/enums/priority.enum';

@Injectable({
  providedIn: 'root'
})

export class DropdownService {
  constructor(
    private http: HttpClient,
    private ts: TranslateService
  ) {
  }

  getReportTemplates(): Observable<Array<DropdownItem>> {
    return this.http.get<Array<IApiDropdownItem>>(`${environment.BASE_URL}/reports/templates`).pipe(map(this.mapDropdownItems))
  }

  getUsersByCategories(query?:HttpParams):Observable<Array<DropdownItem>>{
    return this.http.get<Array<IApiDropdownItem>>(`${environment.BASE_URL}/users/filter`,
      {params: query}).pipe(map(this.mapDropdownItems));
  }

  getDropdownList(type: string, query?: HttpParams): Observable<Array<DropdownItem>> {
    return this.http.get<Array<IApiDropdownItem>>(`${environment.BASE_URL}/${type}/search`,
      {params: query}).pipe(map(this.mapDropdownItems));
  }

  getTenantDropdownList(type: string, query?: HttpParams): Observable<Array<DropdownItem>> {
    return this.http.get<Array<IApiDropdownItem>>(`${environment.BASE_URL}/tenant/${type}/search`,
      {params: query}).pipe(map(this.mapDropdownItems));
  }

  get onboardingRoles(): Array<DropdownItem> {
    return [
      {
        value: UserRole.User,
        label: this.ts.instant('commons.role.user')
      },
      {
        value: UserRole.TeamLead,
        label: this.ts.instant('commons.role.team_lead')
      }
    ];
  }

  get roles(): Array<DropdownItem>{
    return [
      {
        value: UserRole.User,
        label: this.ts.instant('commons.role.user')
      },
      {
        value: UserRole.TeamLead,
        label: this.ts.instant('commons.role.team_lead')
      },
      {
        value: UserRole.Reception,
        label: this.ts.instant('commons.role.reception')
      },
      {
        value: UserRole.Administrator,
        label: this.ts.instant('commons.role.admin')
      },
    ];
  }

  get languages(): Array<DropdownItem> {
    return [
      {
        value: 'ro',
        label: this.ts.instant('commons.language.ro')
      },
      {
        value: 'en',
        label: this.ts.instant('commons.language.en')
      },
      {
        value: 'tr',
        label: this.ts.instant('commons.language.tr')
      }
    ]
  }

  get workOrderEditStatuses(): Array<DropdownItem>{
    return [
      {
        value: WorkOrderStatus.Started,
        label: this.ts.instant('commons.labels.in_progress')
      },
      {
        value: WorkOrderStatus.Late,
        label: this.ts.instant('commons.labels.late')
      },
      {
        value: WorkOrderStatus.Assigned,
        label: this.ts.instant('commons.labels.waiting')
      },
      {
        value: WorkOrderStatus.Resolved,
        label: this.ts.instant('commons.labels.resolved')
      }

    ]
  }

  get workOrderPriorities(): Array<DropdownItem>{
    return [
      {
        value: Priority.Urgent,
        label: this.ts.instant('commons.labels.urgent')
      },
      {
        value: Priority.Normal,
        label:  this.ts.instant('commons.labels.normal')
      }
    ]
  }

  private mapDropdownItems = (resp: Array<IApiDropdownItem>) => {
    return resp.map((i: IApiDropdownItem) => new DropdownItem(i));
  };
}
