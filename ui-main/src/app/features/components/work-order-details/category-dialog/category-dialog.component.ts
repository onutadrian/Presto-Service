import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Observable } from 'rxjs';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { HttpParams } from '@angular/common/http';
import { DropdownService } from '@app/core/services/dropdown/dropdown.service';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { TranslateModule } from '@ngx-translate/core';
import { FormsModule } from '@angular/forms';
import { DynamicDialogConfig, DynamicDialogRef } from 'primeng/dynamicdialog';

@Component({
  selector: 'app-category-dialog',
  standalone: true,
  imports: [CommonModule, ButtonModule, DropdownModule, TranslateModule, FormsModule],
  templateUrl: './category-dialog.component.html'
})
export class CategoryDialogComponent implements OnInit{
  readonly userProfile = this.userProfileService.getLocalStoreUserProfile();
  categoryId: number = this.cfg.data.categoryId;
  categories$: Observable<any> = new Observable<any>();

  constructor(
    public ref: DynamicDialogRef,
    public cfg: DynamicDialogConfig,
    private userProfileService: UserProfileService,
    private dp: DropdownService
  ) {
  }

  ngOnInit() {
    const params = new HttpParams().append('location', this.userProfile?.selectedLocation!)
    this.categories$ = this.dp.getDropdownList('categories', params)
  }
}
