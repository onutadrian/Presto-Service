import { Injectable } from "@angular/core";
import { AuthService } from "@app/core/services/auth/auth.service";

@Injectable({
  providedIn: 'root'
})

export class PermissionsService {
  constructor() {
  }

  get role(): string | null {
    return localStorage.getItem(AuthService.USER_ROLE);
  }

  isGranted(roles: Array<string>): boolean {
    return !!this.role && roles.length > 0 && roles.includes(this.role);
  }
}
