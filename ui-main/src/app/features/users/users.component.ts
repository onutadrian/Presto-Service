import { Component, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { UserDetailsComponent } from '@app/features/users/user-details/user-details.component';
import { UserAvailabilityComponent } from '@app/features/users/user-availability/user-availability.component';
import { ConfirmationService, MenuItem, MenuItemCommandEvent, MessageService } from 'primeng/api';
import { Pagination } from '@app/core/models/pagination/pagination.model';
import { TablePageEvent } from 'primeng/table';
import { UsersService } from '@app/core/services/users/users.service';
import { IDatatable } from '@app/core/models/data-table/data-table.model';
import { IUserItem } from '@app/core/models/user/user.model';
import { toHttpParams } from '@app/core/helpers/query-params';
import { HttpParams } from '@angular/common/http';
import { TranslateService } from '@ngx-translate/core';
import { TieredMenu } from 'primeng/tieredmenu';
import { UserWoDetailsComponent } from '@app/features/users/user-wo-details/user-wo-details.component';
import { UserStatus } from '@app/core/enums/user-status.enum';
import { environment } from '@env/environment';

@Component({
  selector: 'app-users',
  templateUrl: './users.component.html',
  styleUrls: ['./users.component.scss'],
  providers: [ConfirmationService, MessageService]
})
export class UsersComponent implements OnInit {
  @ViewChild('userOverlayContainer', {read: ViewContainerRef})
  readonly userOverlayContainer!: ViewContainerRef;
  readonly userStatus = UserStatus;
  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  users: IUserItem[] = [];
  selectedUsers: IUserItem[] = [];

  pagination: Pagination = new Pagination();
  menuItems: MenuItem[] = [];

  constructor(
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private usersService: UsersService,
    private ts: TranslateService
  ) {
  }

  ngOnInit(): void {
    this.initUsers();
  }

  addUser(): void {
    this.initUserDetails();
  }

  deleteUsers(users: IUserItem[]): void {
    const usersIds = users.map((u: IUserItem) => u.id);
    this.confirmUsersDeletion(usersIds);
  }

  onPage($event: TablePageEvent) {
    this.pagination.currentPage = $event.first / $event.rows;
    this.initUsers();
  }


  showUserMenu($event: MouseEvent, menu: TieredMenu, user: IUserItem): void {
    this.initUserMenuItems(user.id);
    menu.toggle($event);
  }

  private initUsers(): void {
    const params: HttpParams = toHttpParams({page: this.pagination.currentPage, size: this.pagination.size});
    this.usersService.getUsers(params).subscribe((response: IDatatable<IUserItem>): void => {
      this.users = response.results;
      this.pagination.totalItems = response.totalItems;
    })
  }

  private initUserMenuItems(userId: number): void {
    this.menuItems = [
      {
        icon: 'isax isax-edit text-lg',
        label: this.ts.instant('commons.labels.edit'),
        command: (_: MenuItemCommandEvent): void => {
          this.initUserDetails(userId);
        }
      },
      {
        icon: 'isax isax-profile-delete text-lg',
        label: this.ts.instant('commons.labels.unavailability'),
        command: (_: MenuItemCommandEvent): void => {
          this.userOverlayContainer.clear();
          const componentRef = this.userOverlayContainer.createComponent(UserAvailabilityComponent);
          componentRef.instance.id = userId
          componentRef.instance.displayAvailability = true;
          componentRef.instance.closeAvailabilityOverlay.subscribe((submitted: boolean) => {
            if (!submitted) {
              return;
            }
            this.userOverlayContainer.clear();
          })
        }
      },
      {
        icon: 'isax isax-clipboard-text text-lg',
        label: this.ts.instant('commons.labels.work_order_details'),
        command: (_: MenuItemCommandEvent): void => {
          this.userOverlayContainer.clear();
          const componentRef = this.userOverlayContainer.createComponent(UserWoDetailsComponent);
          componentRef.instance.id = userId
          componentRef.instance.displayUserWoDetails = true;
          componentRef.instance.closeUserWoDetailsOverlay.subscribe((submitted: boolean) => {
            if (!submitted) {
              return;
            }
            this.userOverlayContainer.clear();
          })
        }
      },
      {
        icon: 'isax isax-trash text-lg text-red-500',
        label: this.ts.instant('commons.labels.delete'),
        command: (_: MenuItemCommandEvent) => {
          this.confirmUserDeletion(userId);
        }
      }
    ];
  }
  private initUserDetails(id?: number) : void {
    const componentRef = this.userOverlayContainer.createComponent(UserDetailsComponent);
    componentRef.instance.id = id;
    componentRef.instance.displayUserDetails = true;
    componentRef.instance.closeUserDetailsOverlay.subscribe((submitted: boolean) => {
      if (!submitted) {
        return;
      }
      const userId = componentRef.instance.id;

      this.messageService.add({
        severity: 'success',
        summary: this.ts.instant('users.dialog.confirm_summary'),
        detail: userId ? this.ts.instant('users.dialog.edit_detail') : this.ts.instant('users.dialog.add_detail'),
        key: 'users'
      });
      this.userOverlayContainer.clear();
      this.initUsers();
    })
  }

  private confirmUsersDeletion(ids: number[]): void {
    this.confirmationService.confirm({
      message: this.ts.instant('users.dialog.delete_msg_multiple'),
      header: this.ts.instant('users.dialog.delete_header'),
      rejectButtonStyleClass: 'p-button-outlined',
      acceptLabel: this.ts.instant('commons.labels.yes'),
      rejectLabel: this.ts.instant('commons.labels.no'),
      icon: 'pi pi-info-circle text-red-500',
      accept: () => {
        this.usersService.deleteUsers(ids).subscribe(() => {
          this.messageService.add({
            severity: 'info',
            summary: this.ts.instant('users.dialog.confirm_summary'),
            detail: this.ts.instant('users.dialog.confirm_detail_multiple'),
            key: 'users'
          });
        })
      },
    });
  }
  private confirmUserDeletion(id: number): void {
    this.confirmationService.confirm({
      message: this.ts.instant('users.dialog.delete_msg'),
      header: this.ts.instant('users.dialog.delete_header'),
      rejectButtonStyleClass: 'p-button-outlined',
      acceptLabel: this.ts.instant('commons.labels.yes'),
      rejectLabel: this.ts.instant('commons.labels.no'),
      icon: 'pi pi-info-circle text-red-500',
      accept: () => {
        this.userOverlayContainer.clear();
        this.deleteUser(id);
      }
    });
  }

  private deleteUser(id: number): void {
    this.usersService.deleteUser(id).subscribe(() => {
      this.messageService.add({
        severity: 'info',
        summary: this.ts.instant('users.dialog.confirm_summary'),
        detail: this.ts.instant('users.dialog.confirm_detail'),
        key: 'users'
      });
      this.initUsers();
    })
  }
}
