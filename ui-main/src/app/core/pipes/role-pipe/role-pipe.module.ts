import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RolePipe } from '@app/core/pipes/role-pipe/role.pipe';

@NgModule({
  declarations: [
    RolePipe
  ],
  exports: [
    RolePipe
  ],
  imports: [
    CommonModule
  ]
})
export class RolePipeModule { }
