import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WoStatsCardComponent } from './wo-stats-card.component';

describe('WoStatsCardComponent', () => {
  let component: WoStatsCardComponent;
  let fixture: ComponentFixture<WoStatsCardComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [WoStatsCardComponent]
    });
    fixture = TestBed.createComponent(WoStatsCardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
