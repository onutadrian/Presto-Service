import { Component, DestroyRef, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BadgeModule } from 'primeng/badge';
import { InputTextModule } from 'primeng/inputtext';
import { RippleModule } from 'primeng/ripple';
import { StyleClassModule } from 'primeng/styleclass';
import { DividerModule } from 'primeng/divider';
import { ActivatedRoute, Data, Router, RouterLink, Scroll } from '@angular/router';
import { filter, Observable, take } from 'rxjs';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { AuthService } from '@app/core/services/auth/auth.service';
import { HeaderService } from '@app/core/services/header/header.service';
import { DropdownModule } from 'primeng/dropdown';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { IsGrantedModule } from '@app/core/directives/is-granted/is-granted.module';
import { UserRole } from '@app/core/enums/user-role.enum';
import { ActivitiesService } from '@app/core/services/activities/activities.service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule, TranslateModule, BadgeModule, InputTextModule, RippleModule, StyleClassModule, DividerModule, DropdownModule, ReactiveFormsModule, FormsModule, IsGrantedModule, RouterLink],
  templateUrl: './header.component.html',
})
export class HeaderComponent implements OnInit {
  protected readonly UserRole = UserRole;
  private readonly destroyRef = inject(DestroyRef);
  readonly ts = inject(TranslateService);
  locale: string = this.ts.currentLang;
  pageTitle: string = '';
  displayDate = false;
  displayActivitiesToggle = false;
  currentDate$: Observable<Date> = this.headerService.selectedDate;
  today: Date = new Date();

  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private auth: AuthService,
    private headerService: HeaderService,
    private activitiesService: ActivitiesService
  ) {
  }

  ngOnInit(): void {
    this.ts.onLangChange.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(changeEvent => this.locale = changeEvent.lang)
    this.router.events.pipe(filter(e => e instanceof Scroll))
      .subscribe((): void => {
        this.route.firstChild?.data.pipe(take(1)).subscribe((d: Data) => {
          this.displayDate = d['displayDate'];
          this.displayActivitiesToggle = d['displayActivitiesToggle'];
          this.pageTitle = d['title']
        });
      })
  }

  logOut(): void {
    this.auth.logout();
  }

  displayActivities() {
    this.activitiesService.displayActivitiesContainer = true;
  }
}
