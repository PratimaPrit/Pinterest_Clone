import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { NavbarComponent } from './shared/components/navbar/navbar.component';
import { PinCardComponent } from './shared/components/pin-card/pin-card.component';
import { MasonryGridComponent } from './shared/components/masonry-grid/masonry-grid.component';
import { AuthInterceptor } from './interceptors/auth.interceptor';
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { HomeComponent } from './home/home.component';
import { PinDetailComponent } from './pin/pin-detail/pin-detail.component';
import { CreatePinComponent } from './pin/create-pin/create-pin.component';
import { ProfileComponent } from './profile/profile.component';
import { BoardDetailComponent } from './board/board-detail/board-detail.component';
import { ForgotPasswordComponent } from './auth/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './auth/reset-password/reset-password.component';
import { EditProfileComponent } from './profile/edit-profile/edit-profile.component';
import { CreateBoardComponent } from './board/create-board/create-board.component';
import { SearchComponent } from './search/search.component';
import { FollowersComponent } from './profile/followers/followers.component';
import { FollowingComponent } from './profile/following/following.component';
import { InvitationsComponent } from './profile/invitations/invitations.component';

// Business components
import { BusinessListComponent } from './business/business-list/business-list.component';
import { BusinessProfileComponent } from './business/business-profile/business-profile.component';
import { AdsDiscoveryComponent } from './business/ads-discovery/ads-discovery.component';
import { CampaignListComponent } from './business/campaign-list/campaign-list.component';
import { CreateBusinessComponent } from './business/create-business/create-business.component';
import { CreateCampaignComponent } from './business/create-campaign/create-campaign.component';

@NgModule({
  declarations: [
    AppComponent,
    NavbarComponent,
    PinCardComponent,
    MasonryGridComponent,
    LoginComponent,
    RegisterComponent,
    HomeComponent,
    PinDetailComponent,
    CreatePinComponent,
    ProfileComponent,
    BoardDetailComponent,
    ForgotPasswordComponent,
    ResetPasswordComponent,
    EditProfileComponent,
    CreateBoardComponent,
    SearchComponent,
    FollowersComponent,
    FollowingComponent,
    InvitationsComponent,
    // Business components
    BusinessListComponent,
    BusinessProfileComponent,
    AdsDiscoveryComponent,
    CampaignListComponent,
    CreateBusinessComponent,
    CreateCampaignComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
