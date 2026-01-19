import { Component, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { SharedModule } from 'primeng/api';
import { TabViewChangeEvent, TabViewModule } from 'primeng/tabview';
import { IUserProfile } from '@app/core/models/user-profile/user.profile.model';
import { merge, Observable, Subscription } from 'rxjs';
import { IDatatable } from '@app/core/models/data-table/data-table.model';
import { IWorkOrder } from '@app/core/models/work-order/work-order.model';
import { WorkOrderStatus } from '@app/core/enums/work-order-status.enum';
import { toHttpParams } from '@app/core/helpers/query-params';
import { Priority } from '@app/core/enums/priority.enum';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { WorkerService } from '@app/core/services/worker/worker.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { IStatus } from '@app/core/models/status/status.model';
import { Router } from '@angular/router';
import { NoDataCardComponent } from '@app/features/dashboard/no-data-card/no-data-card.component';
import { IWorkOrderDetails } from '@app/core/models/work-order-details/work-order-details.model';
import { VisibilityService } from '@app/core/services/visibility/visibility.service';
import { UserRole } from '@app/core/enums/user-role.enum';
import { IsGrantedModule } from '@app/core/directives/is-granted/is-granted.module';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, ButtonModule, SharedModule, TabViewModule, NoDataCardComponent, TranslateModule, IsGrantedModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnDestroy {
  protected readonly UserRole = UserRole;
  refreshListener: Subscription = new Subscription();
  userProfile: IUserProfile | null = this.userProfileService.getLocalStoreUserProfile();
  woAssigned$: Observable<IDatatable<IWorkOrderDetails>> = this.ws.getWorkOrders(WorkOrderStatus.Assigned, toHttpParams({size: 100}));
  woAssignedNormal$: Observable<IDatatable<IWorkOrderDetails>> = this.ws.getWorkOrders(WorkOrderStatus.Assigned, toHttpParams({
    size: 100,
    priority: Priority.Normal
  }));
  woAssignedUrgent$: Observable<IDatatable<IWorkOrderDetails>> = this.ws.getWorkOrders(WorkOrderStatus.Assigned, toHttpParams({
    size: 100,
    priority: Priority.Urgent
  }));
  woResolved$: Observable<IDatatable<IWorkOrderDetails>> = this.ws.getWorkOrders(WorkOrderStatus.Resolved, toHttpParams({size: 100}));
  showHeader = true;

  tabActiveIndex: number = 0;
  newWorkOrders: number = 0;
  workOrderInProgress: null | IWorkOrder = null
  tabPanels: { header: string, count: number, workOrders: Observable<IDatatable<IWorkOrderDetails>> }[] = [];

  constructor(
    private userProfileService: UserProfileService,
    private ws: WorkerService,
    private visibilityService: VisibilityService,
    private ts: TranslateService,
    private router: Router,
  ) {
  }

  ngOnDestroy() {
    this.refreshListener.unsubscribe()
  }

  ngOnInit() {
    this.iniRefreshListener()
  }

  onTabChange(_: TabViewChangeEvent) {
    const tabviewPanel = document.querySelectorAll('.p-tabview-panels')[0] as HTMLDivElement;
    window.scrollTo(0, 0);
    tabviewPanel.scrollTop = 0;
    this.showHeader = true;
  }

  openWorkOrderDetails(id: number) {
    this.router.navigate(['worker', 'work-order-details', id]).then()
  }

  openMyProfile() {
    this.router.navigate(['profile']).then()
  }

  openMainDashboard() {
    this.router.navigate(['dashboard']).then()
  }

  private handleScroll(event: Event): any {
    const element = event.target as HTMLElement; // This is the element that has the scrollbar
    const upperThreshold = 200; // Threshold to hide the header
    const lowerThreshold = 75; // Threshold to show the header

    // Get the current scroll position
    const scrollTop = element.scrollTop;

    if (scrollTop > upperThreshold && this.showHeader) {
      // Hide the header
      this.showHeader = false;
      element.classList.remove('partial-height-content');
      element.classList.add('full-height-content');
    } else if (scrollTop <= lowerThreshold && !this.showHeader) {
      // Show the header
      this.showHeader = true;
      element.classList.add('partial-height-content');
      element.classList.remove('full-height-content');
    }
  }

  private iniRefreshListener(): void {
    this.refreshListener = merge(
      this.ws.onRefreshStats,
      this.visibilityService.isVisible$
    ).subscribe((response: boolean | Date) => {
      if (!response) {
        return;
      }
      this.initCurrentStatus();
      this.tabActiveIndex = 0;
    })
  }

  private initCurrentStatus(): void {
    this.ws.getCurrentStatus().subscribe({
      next: (response: IStatus) => {
        const tabs = response.tabs;
        this.newWorkOrders = response.newWorkOrders;
        this.workOrderInProgress = response.workOrderInProgress;
        this.initTabs(tabs);

      }
    })
  }

  private initTabs(tabs: { [key: string]: number }): void {
    this.tabPanels = [
      {
        header: this.ts.instant('commons.labels.waiting'),
        count: tabs['assigned'],
        workOrders: this.woAssigned$
      },
      {
        header: this.ts.instant('commons.labels.urgent'),
        count: tabs['urgent'],
        workOrders: this.woAssignedUrgent$
      },
      {
        header: this.ts.instant('commons.labels.standard'),
        count: tabs['normal'],
        workOrders: this.woAssignedNormal$
      },
      {
        header: this.ts.instant('commons.labels.resolved'),
        count: tabs['resolved'],
        workOrders: this.woResolved$
      }
    ]
    const tabviewPanel = document.querySelectorAll('.p-tabview-panels')[0] as HTMLDivElement;
    tabviewPanel.classList.add('partial-height-content')
    tabviewPanel.addEventListener('scroll', this.handleScroll.bind(this));
  }

  protected readonly Priority = Priority;
}
