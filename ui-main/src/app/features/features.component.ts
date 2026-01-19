import { Component, OnDestroy, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { Observable, Subject, switchMap, takeUntil } from 'rxjs';
import { DialogService, DynamicDialogRef } from 'primeng/dynamicdialog';
import { NewWorkOrderComponent } from '@app/features/components/new-work-order/new-work-order.component';
import { WorkOrderDetailsComponent } from '@app/features/components/work-order-details/work-order-details.component';
import { OnboardingWizardComponent } from '@app/onboarding/onboarding-wizard/onboarding-wizard.component';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { Router } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { ConfirmationService, MessageService, PrimeNGConfig } from 'primeng/api';
import { NotificationTokenService } from '@app/core/services/notification-token/notification-token.service';
import { NotificationsComponent } from '@app/features/components/notifications/notifications.component';
import { NotificationsService } from '@app/core/services/notifications/notifications.service';
import { DashboardService } from '@app/core/services/dashboard/dashboard.service';


@Component({
  selector: 'app-features',
  templateUrl: './features.component.html',
  styleUrls: ['./features.component.scss'],
  providers: [DialogService, MessageService, ConfirmationService]
})
export class FeaturesComponent implements OnInit, OnDestroy {
  @ViewChild('workOrderDetailsContainer', { read: ViewContainerRef })
  workOrderDetailsContainer!: ViewContainerRef;
  @ViewChild('notificationContainer', { read: ViewContainerRef })
  notificationContainer!: ViewContainerRef;

  private destroy$: Subject<void> = new Subject<void>();

  readonly userProfile = this.userProfileService.getLocalStoreUserProfile();

  displayWorkOrder$: Observable<number> = this.workOrderService.displayWorkOrder;
  displayNotifications$: Observable<boolean> = this.notificationsService.displayNotifications;
  createWorkOrder$: Observable<boolean> = this.workOrderService.displayCreateWorkOrder;

  ref: DynamicDialogRef | undefined;

  constructor(
    public dialogService: DialogService,
    private ts: TranslateService,
    private config: PrimeNGConfig,
    private router: Router,
    private dashboardService: DashboardService,
    private notificationsService: NotificationsService,
    private ntService: NotificationTokenService,
    private workOrderService: WorkOrderService,
    private userProfileService: UserProfileService
  ) {
  }

  ngOnInit(): void {
    this.ts.use(<string>this.userProfile?.language  ?? this.ts.defaultLang); // Use profile language.
    this.ts.get('primeng').subscribe(res => this.config.setTranslation(res));
    this.initOnboardingWizard();
    this.initWorkOrderDetailsStream();
    this.initCreateWorkOrderStream();
    this.initNotificationsStream();
    this.updateServiceWorkerToken();
  }

  ngOnDestroy() {
    this.ref?.close();
    this.destroy$.next();
    this.destroy$.complete();
  }

  private initOnboardingWizard(): void {
    const onboardingComplete: boolean | undefined = this.userProfile?.onboardingCompleted;
    if (onboardingComplete) {
      return;
    }
    this.ref = this.dialogService.open(OnboardingWizardComponent, {
      width: '70rem',
      height: '90dvh',
      style: { 'max-width': '70rem' },
      closable: false,
      baseZIndex: 10000,
      contentStyle: { overflow: 'auto' }
    })

    this.ref.onClose.pipe(switchMap(() => this.userProfileService.getUserProfile())).subscribe(() => {
      this.refreshCurrentComponent();
      this.dashboardService.displayQRWarningBox=true;
    })
  }

  private initWorkOrderDetailsStream(): void {
    this.displayWorkOrder$.pipe(takeUntil(this.destroy$)).subscribe((id: number) => {
      this.workOrderDetailsContainer.clear();
      const componentRef = this.workOrderDetailsContainer.createComponent(WorkOrderDetailsComponent).instance;
      componentRef.displayWorkOrder = true;
      componentRef.id = id;
      componentRef.closeWorkOrderDetailsOverlay.subscribe((submitted: boolean) => {
        if (!submitted) {
          return;
        }
        this.workOrderDetailsContainer.clear();
        this.refreshCurrentComponent();
      })
    })
  }

  private initCreateWorkOrderStream(): void {
    this.createWorkOrder$.pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.ref = this.dialogService.open(NewWorkOrderComponent, {
        header: this.ts.instant('work-order.new_work_order.title'),
        width: '50vw',
        breakpoints: {
          '960px': '75vw',
          '640px': '90vw'
        },
        baseZIndex: 10000,
        contentStyle: { overflow: 'auto' }
      })

      this.ref.onClose.subscribe((submitted: boolean) => {
        if (!submitted) {
          return;
        }
        this.refreshCurrentComponent();
      })
    })
  }

  private initNotificationsStream(): void {
    this.displayNotifications$.pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.notificationContainer.clear();
      const componentRef = this.notificationContainer.createComponent(NotificationsComponent).instance;
      componentRef.displayNotifications = true;
    })
  }

  private updateServiceWorkerToken(): void {
    const id = this.userProfile?.id;
    this.ntService.updateServiceWorkerToken(id).subscribe({
      next: () => {
      },
      error: (err) => {
        alert(err);
      }
    })
  }


  private refreshCurrentComponent(): void {
    let currentUrl = this.router.url;
    this.router.navigateByUrl('/refresh', { skipLocationChange: true }).then(() => {
      this.router.navigateByUrl(currentUrl).then();
    });
  }

}
