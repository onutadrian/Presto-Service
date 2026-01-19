import { Component, EventEmitter, OnInit, Output } from '@angular/core';

import { ButtonModule } from 'primeng/button';
import { SelectButtonModule } from 'primeng/selectbutton';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { OnboardingService } from '@app/core/services/onboarding/onboarding.service';
import { ICategory } from '@app/core/models/category/category.model';
import { SkeletonModule } from 'primeng/skeleton';

import { OverlayPanelModule } from 'primeng/overlaypanel';
import { InputTextModule } from 'primeng/inputtext';
import { ChipsModule } from 'primeng/chips';
import { HttpErrorResponse } from '@angular/common/http';
import { MessageService } from 'primeng/api';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-step-two',
  standalone: true,
  imports: [ButtonModule, TranslateModule, SelectButtonModule, FormsModule, SkeletonModule, OverlayPanelModule, InputTextModule, ReactiveFormsModule, ChipsModule],
  templateUrl: './step-two.component.html',
  styleUrls: ['./step-two.component.scss']
})
export class StepTwoComponent implements OnInit {
  @Output() nextStep = new EventEmitter<void>();
  categories: ICategory[] = [];
  selectedCategories: ICategory[] = [];
  isCategoriesLoading: boolean = true;

  tempCategory: string = '';


  constructor(
    private os: OnboardingService,
    private ts: TranslateService,
    private messageService: MessageService
  ) {
  }

  ngOnInit() {
    this.initCategories();
  }

  clearTempCategories(): void {
    this.tempCategory = '';
  }

  addCategories(): void {
    this.isCategoriesLoading = true;
    const categories = [
      {name: this.tempCategory}
    ]

    this.os.createCategories(categories).subscribe((): void => {
      this.initCategories();
      this.clearTempCategories();
    })
  }

  removeCategory(category: ICategory): void {
    this.isCategoriesLoading = true;
    this.os.deleteCategory(category).subscribe({
      next: () => {
        this.initCategories();
        this.clearTempCategories();
      },
      error: (_: HttpErrorResponse) => {
        this.messageService.add({
          key: 'onboarding',
          severity: 'error',
          detail: this.ts.instant('commons.toast.category_not_removable')
        })
      }
    })
  }

  private initCategories(): void {
    this.os.getCategories().subscribe((response: ICategory[]): void => {
      this.isCategoriesLoading = false;
      this.categories = response;
      this.selectedCategories = this.categories.filter((c: ICategory) => c.selected);
    })
  }

}
