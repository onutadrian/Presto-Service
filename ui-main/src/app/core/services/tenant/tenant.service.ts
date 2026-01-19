import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';
import { ITenant, ITenantApi, ITenantItem, ITenantProfile } from '@app/core/models/tenant/tenant.model';
import { IDatatable } from '@app/core/models/data-table/data-table.model';
import { ICategory, ICategoryTranslation } from '@app/core/models/category/category.model';
import { IFloorApi } from '@app/core/models/floor/floor.model';
import { ILocationImageApi } from '@app/core/models/location/location.model';

@Injectable({
  providedIn: 'root'
})

export class TenantService {
  constructor(
    private http: HttpClient
  ) {
  }

  getTenants(params?: HttpParams): Observable<IDatatable<ITenantItem>> {
    return this.http.get<IDatatable<ITenantItem>>(`${environment.BASE_URL}/tenant`, {params})
  }

  getTenant(id: string): Observable<ITenantApi> {
    return this.http.get<ITenantApi>(`${environment.BASE_URL}/tenant/${id}`)
  }

  getCategoryTranslations(): Observable<ICategoryTranslation[]> {
    return this.http.get<ICategoryTranslation[]>(`${environment.BASE_URL}/categories/list`)
  }

  updateCategoryTranslations(translations: ICategoryTranslation[]): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/categories/list`, translations);
  }

  addTenant(tenant: ITenantApi): Observable<unknown> {
    return this.http.post(`${environment.BASE_URL}/tenant`, tenant);
  }

  addTenantCategory(category: { name: string }): Observable<ICategory> {
    return this.http.post<ICategory>(`${environment.BASE_URL}/tenant/categories`, category)
  }

  addTenantLocationFloor(locId: string, floor: IFloorApi): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/tenant/locations/${locId}/floors`, floor)
  }

  updateTenantLocationName(locId: string, name: string): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/tenant/locations/${locId}/name`, {name: name})
  }

  updateLocationLogo(id: string, body: FormData): Observable<ILocationImageApi> {
    return this.http.put<ILocationImageApi>(`${environment.BASE_URL}/tenant/locations/${id}/photo`, body)
  }

  deleteLocationLogo(id: string): Observable<unknown> {
    return this.http.delete(`${environment.BASE_URL}/tenant/locations/${id}/photo`)
  }

  removeTenantCategory(id: string | number): Observable<unknown> {
    return this.http.delete<unknown>(`${environment.BASE_URL}/tenant/categories/${id}`)
  }

  toggleTenantCategoryByLocation(locId: string, catId: number, state: 'enable' | 'disable'): Observable<unknown>{
    return this.http.put<unknown>(`${environment.BASE_URL}/tenant/category/${state}`, {
      locationId: locId,
      categoryId: catId
    })
  }

  updateTenant(tenant: ITenantApi): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/tenant/${tenant.id}`, tenant);
  }

  toggleTenant(id: string, state: 'enable' | 'disable'): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/tenant/${id}/${state}`, {})
  }

  getQrCodes(params: HttpParams): Observable<any> {
    return this.http.get(`${environment.BASE_URL}/tenant/download-qr`, {params, responseType: 'blob'})
  }

  getTenantLocations(): Observable<ITenant> {
    return this.http.get<ITenant>(`${environment.BASE_URL}/tenant/locations/setup`)
  }

  getTenantProfile(): Observable<ITenantProfile> {
    return this.http.get<ITenantProfile>(`${environment.BASE_URL}/tenant/profile`)
  }
}
