import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { IWorkOrder } from '@app/core/models/work-order/work-order.model';
import { IDatatable } from '@app/core/models/data-table/data-table.model';
import { Priority } from '@app/core/enums/priority.enum';

@Injectable({
  providedIn: 'root'
})

export class WorkOrdersService {


  constructor(
    private http: HttpClient
  ) {
  }


  getWorkOrders(status: WorkOrderStatus, params?: HttpParams): Observable<IDatatable<IWorkOrder>> {
    return this.http.get<IDatatable<IWorkOrder>>(`${environment.BASE_URL}/work-orders?status=${status}`, {params})
  }

  markAsFinished(woIds: number[]): Observable<unknown>{
    return this.http.put(`${environment.BASE_URL}/work-orders/mark-finised`, {workOrders: woIds})
  }

  changePriority(woIds: number[], priority: Priority): Observable<unknown>{
    return this.http.put(`${environment.BASE_URL}/work-orders/change-priority`, {priority,workOrders: woIds})
  }

  deleteWorkOrders(woIds: number[]): Observable<unknown>{
    return this.http.put(`${environment.BASE_URL}/work-orders/delete`, {workOrders: woIds})
  }
}
