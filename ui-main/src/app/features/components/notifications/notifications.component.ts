import { Component, Input } from '@angular/core';
import { SidebarModule } from 'primeng/sidebar';
import { TranslateModule } from '@ngx-translate/core';
import { AvatarModule } from 'primeng/avatar';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [
    SidebarModule,
    TranslateModule,
    AvatarModule
  ],
  templateUrl: './notifications.component.html',
  styleUrl: './notifications.component.scss'
})
export class NotificationsComponent {
  @Input() displayNotifications: boolean = false;

}
