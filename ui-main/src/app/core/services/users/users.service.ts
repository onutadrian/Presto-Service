import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';
import { IDatatable } from '@app/core/models/data-table/data-table.model';
import { IUser, IUserItem } from '@app/core/models/user/user.model';
import { IUserWorkOrderDetails } from '@app/core/models/user-work-order-details/user-work-order-details.model';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';

@Injectable({
  providedIn: 'root'
})


export class UsersService {

  constructor(
    private http: HttpClient
  ) {
  }

  getUsers(params?: HttpParams): Observable<IDatatable<IUserItem>> {
    return this.http.get<IDatatable<IUserItem>>(`${environment.BASE_URL}/users`, {params})
  }

  getUser(id: number): Observable<IUser> {
    return this.http.get<IUser>(`${environment.BASE_URL}/users/${id}`)
  }

  addUser(user: IUser): Observable<unknown> {
    return this.http.post(`${environment.BASE_URL}/users`, user)
  }

  updateUser(user: IUser): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/users/${user.id}`, user)
  }

  deleteUser(id: number): Observable<unknown> {
    return this.http.delete(`${environment.BASE_URL}/users/${id}`)
  }

  deleteUsers(ids: number[]): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/users`, {users: ids})
  }

  setUserUnavailability(id: number, range: { startDate: string, endDate: string }): Observable<unknown> {
    return this.http.post(`${environment.BASE_URL}/users/${id}/unavailabilities`, range);
  }

  removeUserUnavailability(userId: number, unId: number): Observable<unknown> {
    return this.http.delete(`${environment.BASE_URL}/users/${userId}/unavailabilities/${unId}`)
  }

  getUserUnavailability(id: number): Observable<{ id: number, startDate: string, endDate: string }[]> {
    return this.http.get<{
      id: number,
      startDate: string,
      endDate: string
    }[]>(`${environment.BASE_URL}/users/${id}/unavailabilities`)
  }

  getUserWorkOrder(id: number): Observable<IUserWorkOrderDetails> {
    return this.http.get<IUserWorkOrderDetails>(`${environment.BASE_URL}/users/${id}/work-orders`)
  }

  getUsersByCategory(query: string, id: number): Observable<ITeamMember[]> {
    return this.http.get<ITeamMember[]>(`${environment.BASE_URL}/users/search/details?name=${query}&category=${id}`)
  }

  getUsersByCategoryWithoutDetails(query: string, id: number): Observable<ITeamMember[]> {
    return this.http.get<ITeamMember[]>(`${environment.BASE_URL}/users/search?name=${query}&category=${id}`)
  }

  updateUserLocation(userId: number, locId: string): Observable<unknown> {
    return this.http.put(`${environment.BASE_URL}/users/${userId}/locations/select`, {locationId: locId})
  }
}
