import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule, NgOptimizedImage } from '@angular/common';
import { SidebarModule } from 'primeng/sidebar';
import { ButtonModule } from 'primeng/button';
import { TieredMenuModule } from 'primeng/tieredmenu';
import { ConfirmationService, MenuItem, MenuItemCommandEvent, MessageService } from 'primeng/api';
import { AvatarGroupModule } from 'primeng/avatargroup';
import { AvatarModule } from 'primeng/avatar';
import { BadgeModule } from 'primeng/badge';
import { CarouselModule } from 'primeng/carousel';
import { Priority } from '@app/core/enums/priority.enum';
import { TagModule } from 'primeng/tag';
import { DropdownModule } from 'primeng/dropdown';
import { PaginatorModule } from 'primeng/paginator';
import { ReactiveFormsModule } from '@angular/forms';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { DialogService, DynamicDialogRef } from 'primeng/dynamicdialog';
import { TeamDialogComponent } from '@app/features/components/work-order-details/team-dialog/team-dialog.component';
import { forkJoin, Observable, timeout } from 'rxjs';

import { IPhoto } from '@app/core/models/photo/photo.model';
import { IWorkOrderDetails } from '@app/core/models/work-order-details/work-order-details.model';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';
import { HttpErrorResponse } from '@angular/common/http';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { WoStatusPipe } from '@app/core/pipes/wo-status/wo-status.pipe';
import { WoStatusTextPipe } from '@app/core/pipes/wo-status-text/wo-status-text.pipe';
import {
  CategoryDialogComponent
} from '@app/features/components/work-order-details/category-dialog/category-dialog.component';
import { environment } from '@env/environment';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { IUserProfile } from '@app/core/models/user-profile/user.profile.model';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';

@Component({
  selector: 'app-work-order-details',
  standalone: true,
  imports: [CommonModule, SidebarModule, ButtonModule, TieredMenuModule, AvatarGroupModule, AvatarModule, BadgeModule, CarouselModule, TagModule, DropdownModule, PaginatorModule, ReactiveFormsModule, TranslateModule, NgOptimizedImage, WoStatusPipe, WoStatusTextPipe, InputTextareaModule],
  templateUrl: './work-order-details.component.html',
  styleUrls: ['./work-order-details.component.scss'],
  providers: [DialogService]
})
export class WorkOrderDetailsComponent implements OnInit {
  @Input() id: number = -1;
  @Input() displayWorkOrder: boolean = false;

  @Output() closeWorkOrderDetailsOverlay = new EventEmitter<boolean>;
  readonly locale = this.ts.currentLang;
  protected readonly WorkOrderStatus = WorkOrderStatus;
  readonly priority = Priority;

  readonly priorities = this.dp.workOrderPriorities;
  readonly woStatuses = this.dp.workOrderEditStatuses;

  readonly imagePath = environment.IMAGES_PUBLIC_URL;

  userProfile: IUserProfile | null = this.userProfileService.getLocalStoreUserProfile();

  isEditMode = false;

  workOrderDetails: IWorkOrderDetails | undefined;

  menuItems: MenuItem[] = [];

  ref: DynamicDialogRef | undefined;
  thumbnails: { file: IPhoto, url: string }[] = [];


  constructor(
    public dialogService: DialogService,
    private ts: TranslateService,
    private dp: DropdownService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private workOrderService: WorkOrderService,
    private userProfileService: UserProfileService,
  ) {
  }

  ngOnInit() {
    this.initOrderDetails();
  }

  saveWorkOrder(): void {
    if(!this.workOrderDetails){
      return;
    }
    const woId = this.workOrderDetails.id;
    const woBody = {
      priority: this.workOrderDetails.priority,
      status: this.workOrderDetails.status,
      team: this.workOrderDetails.team.map((m: ITeamMember) => m.id).toString()
    }

    this.workOrderService.updateWorkOrder(woId, woBody).subscribe({
      next: () => {
        this.messageService.add({
          key: 'feat',
          severity: 'success',
          summary: this.ts.instant('work-order.toaster.wo_updated.summary'),
          detail: this.ts.instant('work-order.toaster.wo_updated.detail'),
        })
        this.isEditMode = false;
        this.closeWorkOrderDetailsOverlay.emit(true)
      },
      error: (err: HttpErrorResponse) => {
        this.messageService.add({
          key: 'feat',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
        })
      }
    })
  }

  editTeam(): void {
    this.ref = this.dialogService.open(TeamDialogComponent, {
      header: this.ts.instant('work-order.labels.team'),
      width: '30vw',
      height: '40vh',
      modal: true,
      data: {
        categoryId: this.workOrderDetails!.category.id,
        team: this.workOrderDetails!.team
      }
    });
  }


  private initWorkOrderMenu(woId: number): void {
    this.menuItems = [
      {
        icon: 'pi pi-file-edit',
        label: this.ts.instant('commons.actions.edit'),
        command: (_: MenuItemCommandEvent) => {
          this.isEditMode = true;
        }
      },
      {
        icon: 'pi pi-th-large',
        disabled: this.workOrderDetails?.status === WorkOrderStatus.Started,
        label: this.ts.instant('commons.actions.change_category'),
        command: (_: MenuItemCommandEvent): void  => {
          this.changeWorkOrderCategory(woId);
        },
      },
      {
        icon: 'pi pi-trash text-red-500',
        label: this.ts.instant('commons.actions.delete'),
        command: (_: MenuItemCommandEvent): void  => {
          this.confirmWorkOrderDeletion(woId);
        },
      }
    ];
  }

  private initOrderDetails(): void {
    this.workOrderService.getWorkOrder(this.id).subscribe((response: IWorkOrderDetails): void => {
      const woId = response.id;
      this.workOrderDetails = response;
      this.fetchThumbnails(response.photos)
      this.initWorkOrderMenu(woId);
    })

  }

  private fetchThumbnails(photos: IPhoto[]) {
    const photoObs: Observable<Blob>[] = photos.map((p: IPhoto) => this.workOrderService.getWorkOrderImageThumbnail(p.id));
    forkJoin(photoObs).pipe(timeout(10000)).subscribe((response: Blob[]): void => {
      this.thumbnails = response.map((t: Blob, index: number) => {
        const url: string = URL.createObjectURL(t); // Create a preview URL for the image file
        return {file: photos[index], url}
      })
    })
  }

  private changeWorkOrderCategory(woId: number): void {
    this.ref = this.dialogService.open(CategoryDialogComponent, {
      header: this.ts.instant('commons.labels.change_category'),
      width: '30vw',
      height: '40vh',
      modal: true,
      data: {
        categoryId: this.workOrderDetails!.category.id,
      }
    });
    this.ref.onClose.subscribe((response: {submitted: boolean, categoryId: number}): void => {
      if(!response){
        return;
      }
    this.workOrderService.updateWorkOrderCategory(woId, response.categoryId).subscribe({
      next: () => {
        this.messageService.add({
          key: 'feat',
          severity: 'success',
          summary: this.ts.instant('work-order.toaster.wo_updated.summary'),
          detail: this.ts.instant('work-order.toaster.wo_updated.detail'),
        })
        this.initOrderDetails();
      },
      error: (err: HttpErrorResponse) => {
        this.messageService.add({
          key: 'feat',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
        })
      }
    })
    })

  }

  private confirmWorkOrderDeletion(woId: number): void {
    this.confirmationService.confirm({
      message: this.ts.instant('work-order.dialog.delete_work_order.message'),
      header: this.ts.instant('work-order.dialog.delete_work_order.header'),
      rejectButtonStyleClass: 'p-button-outlined',
      acceptLabel: this.ts.instant('commons.labels.yes'),
      rejectLabel: this.ts.instant('commons.labels.no'),
      icon: 'pi pi-info-circle text-red-500',
      accept: () => {
        this.workOrderService.deleteWorkOrder(woId).subscribe({
          next: () => {
            this.messageService.add({
              key: 'feat',
              severity: 'success',
              summary: this.ts.instant('work-order.toaster.wo_delete.summary'),
              detail: this.ts.instant('work-order.toaster.wo_delete.detail'),
            })
            this.closeWorkOrderDetailsOverlay.emit(true);
          },
          error: (err: HttpErrorResponse) => {
            this.messageService.add({
              key: 'feat',
              severity: 'error',
              summary: err.error.status,
              detail: err.error.message,
            })
          }
        })

      }
    });
  }
}
