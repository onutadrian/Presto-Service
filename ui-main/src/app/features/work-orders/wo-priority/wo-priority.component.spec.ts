import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WoPriorityComponent } from './wo-priority.component';

describe('WoPriorityComponent', () => {
  let component: WoPriorityComponent;
  let fixture: ComponentFixture<WoPriorityComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [WoPriorityComponent]
    });
    fixture = TestBed.createComponent(WoPriorityComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
