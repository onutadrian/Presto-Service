import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SidebarModule } from 'primeng/sidebar';
import { RadioButtonModule } from 'primeng/radiobutton';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CalendarModule } from 'primeng/calendar';
import { UsersService } from '@app/core/services/users/users.service';
import { eachDayOfInterval, format } from 'date-fns';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-user-availability',
  standalone: true,
  imports: [CommonModule, TranslateModule, SidebarModule, RadioButtonModule, FormsModule, CalendarModule, ReactiveFormsModule],
  templateUrl: './user-availability.component.html',
  styleUrls: ['./user-availability.component.scss']
})
export class UserAvailabilityComponent implements OnInit {
  @Input() id: number = -1;
  @Input() displayAvailability: boolean = false;

  @Output() closeAvailabilityOverlay = new EventEmitter<boolean>;

  minDate: Date = new Date();
  selectedPeriodType: string = 'RANGE';
  selectedPeriod: string[] = [];

  unavailabilityDates: {
    id: number,
    startDate: Date,
    endDate: Date
  }[] = [];
  disabledDates: Date[] = [];

  constructor(
    private usersService: UsersService
  ) {
  }

  ngOnInit() {

    this.initUserUnavailability();
  }

  hide(): void {
    this.closeAvailabilityOverlay.emit(false);
  }

  saveUnavailability(): void {
    const id = this.id;
    const today = new Date();
    const range = {startDate: format(today, 'yyyy-MM-dd'), endDate: format(today, 'yyyy-MM-dd')};

    if (this.selectedPeriodType === 'RANGE') {
      const startDate = this.selectedPeriod[0];
      const endDate = this.selectedPeriod[1] ? this.selectedPeriod[1] : this.selectedPeriod[0];

      range.startDate = format(new Date(startDate), 'yyyy-MM-dd');
      range.endDate = format(new Date(endDate), 'yyyy-MM-dd');
    }
    this.usersService.setUserUnavailability(id, range).subscribe((): void => {
      this.initUserUnavailability();
      this.selectedPeriod = [];
      //TODO add error handling and success handling;
    })
  }


  removeUnavailability(id: number) {
    const userId = this.id;
    this.usersService.removeUserUnavailability(userId, id).subscribe(() => {
      this.initUserUnavailability();
      //TODO: add success toast
    })
  }

  private initUserUnavailability(): void {
    this.usersService.getUserUnavailability(this.id).subscribe((response: {
      id: number,
      startDate: string,
      endDate: string
    }[]): void => {
      this.unavailabilityDates = response.map((date: { id: number, startDate: string, endDate: string }) => {
        return {
          id: date.id,
          startDate: new Date(date.startDate),
          endDate: new Date(date.endDate)
        }
      });

      this.unavailabilityDates.forEach((d: any) => {
        const disabledPeriod = eachDayOfInterval({ start: d.startDate, end: d.endDate });
        this.disabledDates = [...this.disabledDates, ...disabledPeriod];
      })
    })
  }
}
