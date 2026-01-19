import { Component } from '@angular/core';

import { ButtonModule } from 'primeng/button';
import { TabViewModule } from 'primeng/tabview';
import { InputTextModule } from 'primeng/inputtext';
import { InputMaskModule } from 'primeng/inputmask';
import { FormsModule } from '@angular/forms';
import { ChipsModule } from 'primeng/chips';
import { SelectButtonModule } from 'primeng/selectbutton';
import { AvatarModule } from 'primeng/avatar';
import { DropdownModule } from 'primeng/dropdown';
import { DividerModule } from 'primeng/divider';
import { StepOneComponent } from '@app/onboarding/onboarding-wizard/step-one/step-one.component';
import { StepThreeComponent } from '@app/onboarding/onboarding-wizard/step-three/step-three.component';
import { StepFourComponent } from '@app/onboarding/onboarding-wizard/step-four/step-four.component';
import { StepTwoComponent } from '@app/onboarding/onboarding-wizard/step-two/step-two.component';
import { StepFiveComponent } from '@app/onboarding/onboarding-wizard/step-five/step-five.component';
import { DynamicDialogRef } from 'primeng/dynamicdialog';
import { ToastModule } from 'primeng/toast';
import { MessageService } from 'primeng/api';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-onboarding-wizard',
  standalone: true,
  imports: [ButtonModule, TabViewModule, InputTextModule, InputMaskModule, FormsModule, ChipsModule, SelectButtonModule, AvatarModule, DropdownModule, DividerModule, StepOneComponent, StepThreeComponent, StepFourComponent, StepTwoComponent, StepFiveComponent, ToastModule, TranslateModule],
  templateUrl: './onboarding-wizard.component.html',
  providers: [MessageService]
})
export class OnboardingWizardComponent {
  currentStep: number = 1;


  constructor(
    public ref: DynamicDialogRef
  ) {
  }

  prevStep(): void {
    if (this.currentStep > 1) {
      this.currentStep--;
    }
  }

  nextStep(): void {
    if (this.currentStep < 5) {
      this.currentStep++;
    }
  }

  finish(): void {
    this.ref.close();
  }

}
