import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UserAvailabilityComponent } from './user-availability.component';

describe('AvailabilityDetailsComponent', () => {
  let component: UserAvailabilityComponent;
  let fixture: ComponentFixture<UserAvailabilityComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [UserAvailabilityComponent]
    });
    fixture = TestBed.createComponent(UserAvailabilityComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
