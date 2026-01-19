import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RippleModule } from 'primeng/ripple';
import { StyleClassModule } from 'primeng/styleclass';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { INavItem } from '@app/core/models/nav-item/nav-item.model';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { RolePipeModule } from '@app/core/pipes/role-pipe/role-pipe.module';
import { DropdownChangeEvent, DropdownModule } from 'primeng/dropdown';
import { PaginatorModule } from 'primeng/paginator';
import { ReactiveFormsModule } from '@angular/forms';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { Observable, Subscription, switchMap } from 'rxjs';
import { UsersService } from '@app/core/services/users/users.service';
import { AvatarModule } from 'primeng/avatar';
import { IUserProfile } from '@app/core/models/user-profile/user.profile.model';
import { PermissionsService } from '@app/core/services/permissions/permissions.service';
import { UserRole } from '@app/core/enums/user-role.enum';
import { environment } from '@env/environment';
import { ButtonModule } from 'primeng/button';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, TranslateModule, RippleModule, StyleClassModule, RouterLinkActive, RouterLink, RolePipeModule, DropdownModule, PaginatorModule, ReactiveFormsModule, AvatarModule, ButtonModule],
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.scss']
})
export class SidebarComponent implements OnInit, OnDestroy {
  protected readonly environment = environment;
  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  readonly locations$: Observable<any> = this.dp.getTenantDropdownList('locations');
  userProfileSub = new Subscription();
  userProfile: IUserProfile | null = this.userProfileService.getLocalStoreUserProfile();
  selectedLocationId: string | null = this.userProfile?.selectedLocation ?? null;


  navItems: INavItem[] = [
    {
      label: 'dashboard.title',
      icon: 'isax isax-activity text-2xl',
      url: 'dashboard',
      display: this.ps.isGranted([UserRole.Administrator,UserRole.Reception, UserRole.TeamLead]),
    },
    {
      label: 'work-orders.title',
      url: 'work-orders',
      icon: 'isax isax-clipboard-text text-2xl',
      display: this.ps.isGranted([UserRole.Administrator, UserRole.Reception]),
    },
    {
      label: 'calendar.title',
      url: 'calendar',
      icon: 'isax isax-calendar text-2xl',
      display: this.ps.isGranted([UserRole.Administrator]),
    },
    {
      label: 'users.title',
      url: 'users',
      icon: 'isax isax-people text-2xl',
      display: this.ps.isGranted([UserRole.Administrator]),
    },
    {
      label: 'reports.title',
      url: 'reports',
      icon: 'isax isax-favorite-chart text-2xl',
      display: this.ps.isGranted([UserRole.Administrator]),
    },
    {
      label: 'settings.title',
      url: 'settings',
      icon: 'isax isax-setting-3 text-2xl',
      display: this.ps.isGranted([UserRole.Administrator]),
    },
    {
      label: 'admin.title',
      url: 'admin',
      icon: 'isax isax-setting-2 text-2xl',
      display: this.ps.isGranted([UserRole.SuperAdmin]),
    }
  ]


  constructor(
    private dp: DropdownService,
    private ps: PermissionsService,
    private usersService: UsersService,
    private router: Router,
    private userProfileService: UserProfileService
  ) {

  }

  ngOnDestroy() {
    this.userProfileSub.unsubscribe();
  }

  ngOnInit(): void {
    this.userProfileSub = this.userProfileService.userProfileBS$.subscribe((response: IUserProfile | null): void => {
      if (!response) {
        return;
      }
      this.userProfile = response;
    })
  }

  onLocationChange($event: DropdownChangeEvent): void {
    if (!this.userProfile) {
      return;
    }
    const userId = this.userProfile.id;
    const locationId = $event.value;

    this.usersService.updateUserLocation(userId, locationId).pipe(
      switchMap(() => this.userProfileService.getUserProfile())).subscribe({
      next: (): void => {
        let currentUrl: string = this.router.url;
        this.userProfile = this.userProfileService.getLocalStoreUserProfile();
        this.router.navigateByUrl('/refresh', { skipLocationChange: true }).then(() => {
          this.router.navigateByUrl(currentUrl).then();
        });
      }
    });
  }
}
