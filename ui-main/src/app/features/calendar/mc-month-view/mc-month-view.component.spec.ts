import { ComponentFixture, TestBed } from '@angular/core/testing';

import { McMonthViewComponent } from './mc-month-view.component';

describe('McMonthViewComponent', () => {
  let component: McMonthViewComponent;
  let fixture: ComponentFixture<McMonthViewComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [McMonthViewComponent]
    });
    fixture = TestBed.createComponent(McMonthViewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
