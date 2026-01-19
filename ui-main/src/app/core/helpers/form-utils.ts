import { FormGroup } from '@angular/forms';

export function markControlsAsDirty(form: FormGroup) {
  const recursiveFunc = (form: FormGroup) => {
    Object.keys(form.controls).forEach(field => {
      const control = form.get(field)!;
      control.markAsDirty();
      if (control instanceof FormGroup) {
        recursiveFunc(control);
      }
    });
  };
  recursiveFunc(form);
}
