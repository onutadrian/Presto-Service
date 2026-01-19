import { Component, OnInit } from '@angular/core';
import { MessageService } from 'primeng/api';
import { UserProfileService } from '@app/core/services/profile/user-profile.service';
import { NotificationTokenService } from '@app/core/services/notification-token/notification-token.service';

@Component({
  selector: 'app-worker',
  templateUrl: './worker.component.html',
  styleUrls: ['./worker.component.scss'],
  providers: [MessageService]
})
export class WorkerComponent implements OnInit {
  readonly userProfile = this.userProfileService.getLocalStoreUserProfile();

  constructor(
    private ntService: NotificationTokenService,
    private userProfileService: UserProfileService
  ) {
  }

  ngOnInit() {
    const id = this.userProfile?.id;
    this.ntService.updateServiceWorkerToken(id).subscribe({
      next: ()  => {},
      error: (err) => {
        alert(err);
      }
    })
  }
}
