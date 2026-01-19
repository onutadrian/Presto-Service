import { ComponentFixture, TestBed } from '@angular/core/testing';

import { McWeekViewComponent } from './mc-week-view.component';

describe('McWeekViewComponent', () => {
  let component: McWeekViewComponent;
  let fixture: ComponentFixture<McWeekViewComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [McWeekViewComponent]
    });
    fixture = TestBed.createComponent(McWeekViewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
