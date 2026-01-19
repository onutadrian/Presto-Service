import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { ActivatedRoute, Router } from '@angular/router';
import { CarouselModule } from 'primeng/carousel';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { WorkerService } from '@app/core/services/worker/worker.service';
import { IWorkOrderDetails } from '@app/core/models/work-order-details/work-order-details.model';
import { IPhoto } from '@app/core/models/photo/photo.model';
import { forkJoin, Observable, timeout } from 'rxjs';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { NoDataCardComponent } from '@app/features/dashboard/no-data-card/no-data-card.component';
import { SliderModule } from 'primeng/slider';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { GalleriaModule } from 'primeng/galleria';
import { ImageModule } from 'primeng/image';
import { TieredMenuModule } from 'primeng/tieredmenu';
import { MenuItem, MenuItemCommandEvent, MessageService } from 'primeng/api';
import { DialogService, DynamicDialogRef } from 'primeng/dynamicdialog';
import { HttpErrorResponse } from '@angular/common/http';
import { AvatarModule } from 'primeng/avatar';
import { environment } from '@env/environment';
import { Priority } from '@app/core/enums/priority.enum';
import { TagModule } from 'primeng/tag';
import { IUserProfile } from '@app/core/models/user-profile/user.profile.model';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { InputTextModule } from 'primeng/inputtext';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { WorkerActionsDialogComponent } from '@app/worker/worker-actions-dialog/worker-actions-dialog.component';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';

@Component({
  selector: 'app-work-order-details',
  standalone: true,
  imports: [CommonModule, ButtonModule, CarouselModule, TranslateModule, NoDataCardComponent, SliderModule, FormsModule, GalleriaModule, ImageModule, TieredMenuModule, AvatarModule, TagModule, InputTextModule, ReactiveFormsModule, InputTextareaModule],
  templateUrl: './work-order-details.component.html',
  styleUrls: ['./work-order-details.component.scss'],
  providers: [DialogService]
})
export class WorkOrderDetailsComponent implements OnInit, OnDestroy {
  protected readonly WorkOrderStatus = WorkOrderStatus;
  protected readonly priority = Priority;
  readonly imagePath = environment.IMAGES_PUBLIC_URL;
  readonly userProfile: IUserProfile | null = this.userProfileService.getLocalStoreUserProfile();

  comment: string = '';

  workOrderId = this.route.snapshot.params['id'];
  workOrderDetails: IWorkOrderDetails | undefined;

  menuItems: MenuItem[] = [];
  ref: DynamicDialogRef | undefined;

  thumbnails: { file: IPhoto, url: string }[] = [];

  isDragging = false;
  buttonPosition = 0;
  startDragPosition = 0;


  displayCustom: boolean = false;

  activeIndex: number = 0;

  images: { file: IPhoto, url: string }[] = [];


  constructor(
    private router: Router,
    private ts: TranslateService,
    private route: ActivatedRoute,
    private ws: WorkerService,
    private wos: WorkOrderService,
    private userProfileService: UserProfileService,
    private dialogService: DialogService,
    private messageService: MessageService,
  ) {
  }

  ngOnDestroy() {
    this.ref?.close();
  }

  backToDashboard() {
    this.router.navigate(['worker', 'dashboard']).then();
  }

  ngOnInit() {
    this.initWorkOrderDetails();
  }

  onImageClick(image: { file: IPhoto, url: string }) {
    const photos = this.workOrderDetails?.photos
    if (!photos) {
      return
    }
    this.fetchImages(image.file.id, photos);
  }


  onDragStart(event: MouseEvent | TouchEvent) {
    // Determine the start position based on event type
    const eventType = event.type.startsWith('touch') ? 'touch' : 'mouse';
    this.isDragging = true;
    this.startDragPosition = eventType === 'touch' ? (event as TouchEvent).touches[0].clientX - this.buttonPosition : (event as MouseEvent).clientX - this.buttonPosition;
    event.preventDefault(); // Prevent text selection
  }

  onDrag(event: MouseEvent | TouchEvent) {
    const eventType = event.type.startsWith('touch') ? 'touch' : 'mouse';
    const sliderContainer: HTMLElement = document.getElementsByClassName("slider-container")[0] as HTMLElement;
    const sliderContainerWidth = sliderContainer.offsetWidth;
    if (this.isDragging) {
      const newPosition = eventType === 'touch' ? (event as TouchEvent).touches[0].clientX - this.startDragPosition : (event as MouseEvent).clientX - this.startDragPosition;
      const maxPosition = sliderContainerWidth - 80; // Adjust based on the slider's width - button's width
      this.buttonPosition = Math.min(Math.max(0, newPosition), maxPosition);

      if (this.buttonPosition === maxPosition) {
        this.onDragEnd(true);
      }
    }
  }

  onDragEnd(completed = false) {
    this.isDragging = false;
    if (!completed) {
      this.buttonPosition = 0; // Reset button if action not completed
      return
    }
    if (this.workOrderDetails?.status === WorkOrderStatus.Started) {
      this.ws.finishWorkOrder(this.workOrderId, this.comment).subscribe({
        next: () => {
          this.initWorkOrderDetails();
        }
      })
      return;
    }
    this.ws.startWorkOrder(this.workOrderId).subscribe({
      next: () => {
        this.initWorkOrderDetails();
      },
      error: (err): void => {
        this.messageService.add({
          key: 'worker',
          severity: 'error',
          summary: err.error.status,
          detail: err.error.message,
        })
      }
    })
  }

  private initWorkOrderDetails(): void {
    this.ws.getWorkOrder(this.workOrderId).subscribe({
      next: (response: IWorkOrderDetails): void => {
        this.workOrderDetails = response;
        this.initWorkOrderMenu(response.id);
        this.fetchThumbnails(response.photos)
      }
    })
  }

  private fetchThumbnails(photos: IPhoto[]) {
    const photoObs: Observable<Blob>[] = photos.map((p: IPhoto) => this.wos.getWorkOrderImageThumbnail(p.id));
    forkJoin(photoObs).pipe(timeout(10000)).subscribe((response: Blob[]): void => {
      this.thumbnails = response.map((t: Blob, index: number) => {
        const url: string = URL.createObjectURL(t); // Create a preview URL for the image file
        return {file: photos[index], url}
      })

    })
  }

  private fetchImages(imgId: number, photos: IPhoto[]) {
    const photoObs: Observable<Blob>[] = photos.map((p: IPhoto) => this.wos.getWorkOrderImage(p.id));
    forkJoin(photoObs).pipe(timeout(10000)).subscribe((response: Blob[]): void => {
      this.images = response.map((t: Blob, index: number) => {
        const url: string = URL.createObjectURL(t); // Create a preview URL for the image file
        return {file: photos[index], url}
      });
      this.activeIndex = this.images.findIndex((img: { file: IPhoto, url: string }) => img.file.id === imgId);
      this.displayCustom = true;
    })
  }

  private initWorkOrderMenu(woId: number): void {
    console.log(this.workOrderDetails);
    this.menuItems = [
      {
        icon: 'isax isax-refresh text-xl',
        disabled: [WorkOrderStatus.Resolved,WorkOrderStatus.Started].includes(this.workOrderDetails!.status),
        label: this.ts.instant('commons.actions.change_category'),
        command: (_: MenuItemCommandEvent) => {
          this.changeWorkOrderCategory(woId)
        }
      },
      {
        icon: 'isax isax-profile-add text-xl',
        disabled: [WorkOrderStatus.Resolved].includes(this.workOrderDetails!.status),
        label: this.ts.instant('commons.actions.add_colleague'),
        command: (_: MenuItemCommandEvent): void => {
          this.editTeam(woId);
        },
      },
      {
        icon: 'isax isax-edit text-xl',
        disabled: [WorkOrderStatus.Resolved].includes(this.workOrderDetails!.status),
        label: this.ts.instant('commons.actions.change_priority'),
        command: (_: MenuItemCommandEvent): void => {
          this.changeWorkOrderPriority(woId);
        },
      }
    ];
  }


  editTeam(woId: number): void {
    this.ref = this.dialogService.open(WorkerActionsDialogComponent, {
      header: this.ts.instant('work-order.labels.team'),
      width: '90%',
      height: '40vh',
      modal: true,
      data: {
        dialogType: 'team',
        categoryId: this.workOrderDetails!.category.id,
        team: this.workOrderDetails!.team
      }
    });
    this.ref.onClose.subscribe((response: { submitted: boolean, team: ITeamMember[] }): void => {
      if (!response) {
        return;
      }
      const team: string = response.team.map((m: ITeamMember) => m.id).toString()
      this.ws.updateWorkOrderTeam(woId, team).subscribe({
        next: () => {
          this.messageService.add({
            key: 'worker',
            severity: 'success',
            summary: this.ts.instant('work-order.toaster.wo_updated.summary'),
            detail: this.ts.instant('work-order.toaster.wo_updated.detail'),
          })
          this.initWorkOrderDetails();
        },
        error: (err: HttpErrorResponse) => {
          this.messageService.add({
            key: 'worker',
            severity: 'error',
            summary: err.error.status,
            detail: err.error.message,
          })
        }
      })
    })
  }

  private changeWorkOrderCategory(woId: number): void {
    this.ref = this.dialogService.open(WorkerActionsDialogComponent, {
      header: this.ts.instant('commons.labels.change_category'),
      width: '90%',
      height: '40vh',
      modal: true,
      data: {
        dialogType: 'category',
        workOrderId: this.workOrderDetails?.id,
        categoryId: this.workOrderDetails!.category.id,
      }
    });
    this.ref.onClose.subscribe((response: { submitted: boolean, categoryId: number }): void => {
      if (!response) {
        return;
      }
      this.ws.updateWorkOrderCategory(woId, response.categoryId).subscribe({
        next: () => {
          this.messageService.add({
            key: 'worker',
            severity: 'success',
            summary: this.ts.instant('work-order.toaster.wo_updated.summary'),
            detail: this.ts.instant('work-order.toaster.wo_updated.detail'),
          })
          this.backToDashboard();
        },
        error: (err: HttpErrorResponse) => {
          this.messageService.add({
            key: 'worker',
            severity: 'error',
            summary: err.error.status,
            detail: err.error.message,
          })
        }
      })
    })
  }

  private changeWorkOrderPriority(woId: number): void {
    this.ref = this.dialogService.open(WorkerActionsDialogComponent, {
      header: this.ts.instant('commons.actions.change_priority'),
      width: '90%',
      height: '40vh',
      modal: true,
      data: {
        dialogType: 'priority',
        priority: this.workOrderDetails!.priority
      }
    });
    this.ref.onClose.subscribe((response: { submitted: boolean, priority: string }): void => {
      if (!response) {
        return;
      }
      this.ws.changeWorkOrderPriority(woId, response.priority).subscribe({
        next: () => {
          this.messageService.add({
            key: 'worker',
            severity: 'success',
            summary: this.ts.instant('work-order.toaster.wo_updated.summary'),
            detail: this.ts.instant('work-order.toaster.wo_updated.detail'),
          })
          this.initWorkOrderDetails();
        },
        error: (err: HttpErrorResponse) => {
          this.messageService.add({
            key: 'worker',
            severity: 'error',
            summary: err.error.status,
            detail: err.error.message,
          })
        }
      })
    })
  }

}
