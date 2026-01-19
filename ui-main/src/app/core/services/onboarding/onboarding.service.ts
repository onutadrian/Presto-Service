import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';
import { ICategory } from '@app/core/models/category/category.model';
import { ITenant } from '@app/core/models/tenant/tenant.model';
import { IUser } from '@app/core/models/user/user.model';
import { ILocationImageApi } from '@app/core/models/location/location.model';

@Injectable({
  providedIn: 'root'
})

export class OnboardingService {

  constructor(
    private http: HttpClient
  ) {
  }

  getCategories(): Observable<ICategory[]> {
    return this.http.get<ICategory[]>(`${environment.BASE_URL}/onboarding/categories`)
  }

  updateCategories(categories: ICategory[]): Observable<void> {
    return this.http.put<void>(`${environment.BASE_URL}/onboarding/categories`, {categories})
  }

  createCategories(categories: { name: string }[]): Observable<void> {
    return this.http.post<void>(`${environment.BASE_URL}/onboarding/categories`, categories)
  }

  deleteCategory(category: ICategory): Observable<void> {
    return this.http.delete<void>(`${environment.BASE_URL}/onboarding/categories/${category.id}`)
  }

  getLocations(): Observable<ITenant> {
    return this.http.get<ITenant>(`${environment.BASE_URL}/onboarding/locations`)
  }

  updateLocation(id: string, body: any): Observable<ITenant> {
    return this.http.put<any>(`${environment.BASE_URL}/onboarding/locations/${id}`, body)
  }

  updateLocationLogo(id: string, body: FormData): Observable<ILocationImageApi> {
    return this.http.put<ILocationImageApi>(`${environment.BASE_URL}/onboarding/locations/${id}/photo`, body)
  }

  deleteLocationLogo(id: string): Observable<unknown> {
    return this.http.delete(`${environment.BASE_URL}/onboarding/locations/${id}/photo`)
  }

  getUsers(): Observable<IUser[]> {
    return this.http.get<IUser[]>(`${environment.BASE_URL}/onboarding/users`)
  }

  addUser(user: IUser): Observable<unknown> {
    return this.http.post(`${environment.BASE_URL}/onboarding/users`, user)
  }

  updateUser(user: IUser): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/onboarding/users/${user.id}`, user)
  }

  deleteUser(user: IUser): Observable<unknown> {
    return this.http.delete(`${environment.BASE_URL}/onboarding/users/${user.id}`)
  }

  finishOnboarding(): Observable<unknown> {
    return this.http.post(`${environment.BASE_URL}/onboarding/finish`, {})
  }
}
