import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { SharedModule } from 'primeng/api';
import { SidebarModule } from 'primeng/sidebar';
import { AvatarModule } from 'primeng/avatar';
import { DividerModule } from 'primeng/divider';
import { RouterLink } from '@angular/router';
import { UsersService } from '@app/core/services/users/users.service';
import { Observable } from 'rxjs';
import { IUserWorkOrderDetails } from '@app/core/models/user-work-order-details/user-work-order-details.model';
import { RolePipeModule } from '@app/core/pipes/role-pipe/role-pipe.module';
import { UserStatusPipe } from '@app/core/pipes/user-status/user-status.pipe';
import { WoStatusPipe } from '@app/core/pipes/wo-status/wo-status.pipe';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { TranslateModule } from '@ngx-translate/core';
import { UserStatus } from '@app/core/enums/user-status.enum';
import { environment } from '@env/environment';

@Component({
  selector: 'app-user-wo-details',
  standalone: true,
  imports: [CommonModule, ButtonModule, DropdownModule, FormsModule, InputTextModule, ReactiveFormsModule, SharedModule, SidebarModule, AvatarModule, DividerModule, RouterLink, RolePipeModule, UserStatusPipe, WoStatusPipe, TranslateModule],
  templateUrl: './user-wo-details.component.html',
  styleUrls: ['./user-wo-details.component.scss']
})
export class UserWoDetailsComponent implements OnInit {
  @Input() id: number = -1;
  @Input() displayUserWoDetails: boolean = false;

  @Output() closeUserWoDetailsOverlay = new EventEmitter<boolean>;

  protected readonly userStatus = UserStatus;

  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  userWorkOrder$: Observable<IUserWorkOrderDetails> | undefined;


  constructor(
    private usersService: UsersService,
    private workOrderService: WorkOrderService
  ) {
  }

  ngOnInit(): void {
    this.userWorkOrder$ = this.usersService.getUserWorkOrder(this.id);
  }

  hide(): void {
    this.closeUserWoDetailsOverlay.emit(false)
  }


  onDisplayWorkOrder(id: number) {
    this.workOrderService.displayWorkOrderDetails = id;
  }
}
