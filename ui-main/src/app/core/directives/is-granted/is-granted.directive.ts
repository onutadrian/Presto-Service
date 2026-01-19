import { Directive, Input, TemplateRef, ViewContainerRef } from '@angular/core';
import { PermissionsService } from "@app/core/services/permissions/permissions.service";

@Directive({
  selector: '[appIsGranted]'
})
export class IsGrantedDirective {

  constructor(
    private templateRef: TemplateRef<any>,
    private viewContainer: ViewContainerRef,
    private permissionService: PermissionsService
  ) {
  }

  @Input() set appIsGranted(roles: Array<string>) {
    this.isGranted(roles);
  }

  private isGranted(roles: Array<string>): void {
    if (this.permissionService.isGranted(roles)) {
      this.viewContainer.createEmbeddedView(this.templateRef);
    } else {
      this.viewContainer.clear();
    }
  }

}
