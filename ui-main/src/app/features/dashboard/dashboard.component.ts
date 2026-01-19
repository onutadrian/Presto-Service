import { Component, OnDestroy, OnInit } from '@angular/core';
import { WorkOrderService } from '@app/core/services/work-order/work-order.service';
import { ICardStats, Stats } from '@app/core/models/stats/stats.model';
import { DashboardService } from '@app/core/services/dashboard/dashboard.service';
import { ISummary } from '@app/core/models/summary/summary.model';
import { HttpParams } from '@angular/common/http';
import { format } from 'date-fns';
import { HeaderService } from '@app/core/services/header/header.service';
import { ITeamActivity } from '@app/core/models/team-activity/team-activity.model';
import { IBarChart } from '@app/core/models/chart/chart.model';
import { IEfficiency } from '@app/core/models/efficiency/efficiency.model';
import { IActivity } from '@app/core/models/activity/activity.model';
import { ITeamMember } from '@app/core/models/team-member/team-member.model';
import {
  NavigationEnd,
  Router
} from '@angular/router';
import { Observable, Subject, Subscription, take, takeUntil } from 'rxjs';
import { ActivitiesService } from '@app/core/services/activities/activities.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
  animations: []
})
export class DashboardComponent implements OnInit, OnDestroy {
  readonly displayActivities$: Observable<boolean> = this.activitiesService.displayActivities;
  private destroy$: Subject<void> = new Subject<void>();
  stats: ICardStats[] = [];
  summary: ISummary | undefined;

  team: ITeamMember [] = [];

  activities: IActivity[] = [];

  currentDate: Date = new Date()

  severityChart: IBarChart | undefined;
  statusChart: IBarChart | undefined;

  efficiency: IEfficiency | undefined;
  routerEventsSubscription: Subscription | undefined;
  displayActivities: boolean = false;
  displayQRWarningBox: boolean = false;

  constructor(
    private router: Router,
    private dashboardService: DashboardService,
    private workOrderService: WorkOrderService,
    private activitiesService: ActivitiesService,
    private headerService: HeaderService,
  ) {
  }


  ngOnInit() {
    this.initReloadStream();
    this.initActivitiesStream();
    this.initDashboardStats();
    this.initDashboardSummary();
    this.initDashboardQRWarning();
    this.initDashboardTeamActivity();
    this.initDashboardStatusChart();
    this.initDashboardSeverityChart();
    this.initDashboardEfficiency();
  }

  ngOnDestroy() {
    this.routerEventsSubscription?.unsubscribe();
    this.destroy$.next();
    this.destroy$.complete();
  }


  onNewWorkOrder(): void {
    this.workOrderService.displayCreateNewWorkOrder = true;
  }

  onCalendarDateChange(date: Date) {
    this.currentDate = date;
    this.headerService.currentSelectedDate = date;
    this.reinitDashboardData();
  }

  private initReloadStream(): void {
    this.routerEventsSubscription = this.router.events.subscribe(event => {
      const lastUrl = this.router.url;
      if (event instanceof NavigationEnd) {
        // Check if the last URL was 'dashboard' and current is 'refresh'
        if (lastUrl.includes('dashboard') && event.url.includes('refresh')) {
          // Trigger reload logic
          this.reinitDashboardData()
        }
      }
    });
  }

  private initActivitiesStream() {
    this.displayActivities$.pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.displayActivities = true;
    })
  }

  private initDashboardStats(): void {
    const params = new HttpParams().append('date', format(this.currentDate, 'yyyy-MM-dd'));
    this.dashboardService.getDashboardStats(params).subscribe((response: Stats): void => {
      this.stats = response.getAllStats();
    })
  }

  private initDashboardSummary(): void {
    const params = new HttpParams().append('date', format(this.currentDate, 'yyyy-MM-dd'));
    this.dashboardService.getDashboardSummary(params).subscribe((response: { results: ISummary }) => {
      this.summary = response.results;
    })
  }

  private initDashboardTeamActivity(): void {
    const params = new HttpParams().append('date', format(this.currentDate, 'yyyy-MM-dd'));
    this.dashboardService.getDashboardTeamActivity(params).subscribe((response: ITeamActivity) => {
      this.activities = response.activities;
      this.team = response.team;
    })
  }

  private initDashboardStatusChart(): void {
    const params = new HttpParams().append('date', format(this.currentDate, 'yyyy-MM-dd'));
    this.dashboardService.getStatisticsByStatus(params).subscribe((response: IBarChart) => {
      this.statusChart = response;
    })
  }

  private initDashboardSeverityChart(): void {
    const params = new HttpParams().append('date', format(this.currentDate, 'yyyy-MM-dd'));
    this.dashboardService.getStatisticsBySeverity(params).subscribe((response: IBarChart) => {
      this.severityChart = response;
    })
  }

  private initDashboardEfficiency(): void {
    const params = new HttpParams().append('date', format(this.currentDate, 'yyyy-MM-dd'));
    this.dashboardService.getStatisticsByEfficiency(params).subscribe((response: IEfficiency) => {
      this.efficiency = response;
    })
  }

  private initDashboardQRWarning(): void {
    this.dashboardService.displayQRWarning.pipe(take(1)).subscribe((state: boolean) => {
      this.displayQRWarningBox = state;
    })
  }

  private reinitDashboardData(): void {
    this.initDashboardStats();
    this.initDashboardSummary();
    this.initDashboardTeamActivity();
    this.initDashboardStatusChart();
    this.initDashboardSeverityChart();
    this.initDashboardEfficiency();
  }
}
