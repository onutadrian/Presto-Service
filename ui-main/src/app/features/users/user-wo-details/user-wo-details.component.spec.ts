import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UserWoDetailsComponent } from './user-wo-details.component';

describe('UserWoDetailsComponent', () => {
  let component: UserWoDetailsComponent;
  let fixture: ComponentFixture<UserWoDetailsComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [UserWoDetailsComponent]
    });
    fixture = TestBed.createComponent(UserWoDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
