import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { environment } from '@env/environment';
import { IWorkOrderDetails } from '@app/core/models/work-order-details/work-order-details.model';
import { Priority } from '@app/core/enums/priority.enum';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';

@Injectable(
  {providedIn: 'root'}
)
export class WorkOrderService {
  constructor(
    private http: HttpClient
  ) {
  }

  private displayWorkOrder$: Subject<number> = new Subject<number>();
  displayWorkOrder: Observable<number> = this.displayWorkOrder$.asObservable();

  private createWorkOrder$: Subject<boolean> = new Subject<boolean>();
  displayCreateWorkOrder: Observable<boolean> = this.createWorkOrder$.asObservable();


  set displayWorkOrderDetails(id: number) {
    this.displayWorkOrder$.next(id);
  }

  set displayCreateNewWorkOrder(visible: boolean) {
    this.createWorkOrder$.next(visible)
  }

  createWorkOrder(workOrder: FormData): Observable<unknown> {
    return this.http.post(`${environment.BASE_URL}/work-orders`, workOrder)
  }

  updateWorkOrder(woId: number, body: {
    priority: Priority,
    status: WorkOrderStatus,
    team: string
  }): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/work-orders/${woId}`, body)
  }

  deleteWorkOrder(woId: number): Observable<unknown> {
    return this.http.delete(`${environment.BASE_URL}/work-orders/${woId}`)
  }

  updateWorkOrderCategory(woId: number, catId: number) {
    return this.http.put(`${environment.BASE_URL}/work-orders/${woId}/category/${catId}`, {})
  }

  getWorkOrder(id: number): Observable<IWorkOrderDetails> {
    return this.http.get<IWorkOrderDetails>(`${environment.BASE_URL}/work-orders/${id}`)
  }

  getWorkOrderImageThumbnail(id: number): Observable<Blob> {
    return this.http.get(`${environment.BASE_URL}/work-orders/photos/${id}/t`, {responseType: 'blob'})
  }

  getWorkOrderImage(id: number): Observable<Blob> {
    return this.http.get(`${environment.BASE_URL}/work-orders/photos/${id}/f`, {responseType: 'blob'})
  }

}
