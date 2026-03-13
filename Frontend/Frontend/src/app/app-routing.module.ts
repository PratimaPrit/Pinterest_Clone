import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './home/home.component';
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { ForgotPasswordComponent } from './auth/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './auth/reset-password/reset-password.component';
import { ProfileComponent } from './profile/profile.component';
import { EditProfileComponent } from './profile/edit-profile/edit-profile.component';
import { FollowersComponent } from './profile/followers/followers.component';
import { FollowingComponent } from './profile/following/following.component';
import { InvitationsComponent } from './profile/invitations/invitations.component';
import { CreatePinComponent } from './pin/create-pin/create-pin.component';
import { PinDetailComponent } from './pin/pin-detail/pin-detail.component';
import { BoardDetailComponent } from './board/board-detail/board-detail.component';
import { CreateBoardComponent } from './board/create-board/create-board.component';
import { SearchComponent } from './search/search.component';
import { AuthGuard } from './guards/auth.guard';

// Business components
import { BusinessListComponent } from './business/business-list/business-list.component';
import { BusinessProfileComponent } from './business/business-profile/business-profile.component';
import { AdsDiscoveryComponent } from './business/ads-discovery/ads-discovery.component';
import { CampaignListComponent } from './business/campaign-list/campaign-list.component';
import { CreateBusinessComponent } from './business/create-business/create-business.component';
import { CreateCampaignComponent } from './business/create-campaign/create-campaign.component';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'forgot-password', component: ForgotPasswordComponent },
  { path: 'reset-password', component: ResetPasswordComponent },
  { path: 'search', component: SearchComponent },
  { path: 'profile/:userId', component: ProfileComponent },
  { path: 'profile/:userId/edit', component: EditProfileComponent, canActivate: [AuthGuard] },
  { path: 'profile/:userId/followers', component: FollowersComponent },
  { path: 'profile/:userId/following', component: FollowingComponent },
  { path: 'profile/:userId/invitations', component: InvitationsComponent, canActivate: [AuthGuard] },
  { path: 'pin/create', component: CreatePinComponent, canActivate: [AuthGuard] },
  { path: 'pin/:id', component: PinDetailComponent },
  { path: 'board/create', component: CreateBoardComponent, canActivate: [AuthGuard] },
  { path: 'board/:id', component: BoardDetailComponent },
  // Business routes
  { path: 'business', component: BusinessListComponent },
  { path: 'business/create', component: CreateBusinessComponent, canActivate: [AuthGuard] },
  { path: 'business/:id', component: BusinessProfileComponent },
  { path: 'discover/ads', component: AdsDiscoveryComponent },
  { path: 'campaigns', component: CampaignListComponent, canActivate: [AuthGuard] },
  { path: 'campaign/create', component: CreateCampaignComponent, canActivate: [AuthGuard] },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
