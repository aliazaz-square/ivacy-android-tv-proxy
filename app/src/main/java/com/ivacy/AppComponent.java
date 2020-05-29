package com.ivacy;

import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.pushNotification.InstanceIdService;
import com.ivacy.data.pushNotification.MessagingService;
import com.ivacy.modules.DataSourceModule;
import com.ivacy.modules.PicassoModule;
import com.ivacy.modules.SharedPrefModule;
import com.ivacy.ui.aboutIvacy.AboutIvacyActivity;
import com.ivacy.ui.authentication.AuthenticationActivity;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.authentication.resetPassword.ResetPasswordActivity;
import com.ivacy.ui.authentication.signUp.SignUpActivity;
import com.ivacy.ui.feedback.FeedbackActivity;
import com.ivacy.ui.forceupdate.ForceUpdateActivity;
import com.ivacy.ui.help.HelpActivity;
import com.ivacy.ui.language.LanguageActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.locations.LocationsFragment;
import com.ivacy.ui.main.purposes.PurposesFragment;
import com.ivacy.ui.main.quickConnect.QuickConnectFragment;
import com.ivacy.ui.multiPort.MultiPortActivity;
import com.ivacy.ui.popularChannels.PopularChannelsActivity;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.ui.profile.ProfileActivity;
import com.ivacy.ui.protocols.ProtocolsActivity;
import com.ivacy.ui.purposeDetails.PurposeDetailsActivity;
import com.ivacy.ui.splash.SplashActivity;
import com.ivacy.ui.splitTunneling.SplitTunnelingActivity;
import com.ivacy.ui.supportTicket.SupportTicketActivity;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.authentication.resetpassword.ResetPasswordTVActivity;
import com.ivacy.uiTV.feedback.FeedbackTVActivity;
import com.ivacy.uiTV.help.HelpTVActivity;
import com.ivacy.uiTV.location.LocationTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.uiTV.profile.ProfileTVActivity;
import com.ivacy.uiTV.protocols.ProtocolsTVActivity;
import com.ivacy.uiTV.splash.SplashTVActivity;
import com.ivacy.uiTV.supportTicket.SupportTicketTVActivity;

import dagger.Component;

@Singleton
@Component(modules = {PicassoModule.class, DataSourceModule.class, SharedPrefModule.class})
public interface AppComponent {

    void injectActionBarActivity(BaseActionBarActivity activity);

    void injectSplashActivity(SplashActivity activity);

    void injectMessagingService(MessagingService messagingService);

    void injectMainActivity(MainActivity activity);

    void injectQuickConnectFragment(QuickConnectFragment fragment);

    void injectPurposesFragment(PurposesFragment fragment);

    void injectLocationsFragment(LocationsFragment fragment);

    void injectSplitTunnelingActivity(SplitTunnelingActivity activity);

    void injectMultiPortActivity(MultiPortActivity activity);

    void injectProtocolsActivity(ProtocolsActivity activity);

    void injectLanguageActivity(LanguageActivity activity);

    void injectAboutIvacyActivity(AboutIvacyActivity activity);

    void injectFeedbackActivity(FeedbackActivity activity);

    void injectHelpActivity(HelpActivity activity);

    void injectSupportTicketActivity(SupportTicketActivity activity);

    void injectProfileActivity(ProfileActivity activity);

    void injectPurposeDetailsActivity(PurposeDetailsActivity activity);

    void injectPopularChannelsActivity(PopularChannelsActivity activity);

    void injectLoginActivity(LoginActivity activity);

    void injectResetPasswordActivity(ResetPasswordActivity activity);

    void injectSignUpActivity(SignUpActivity activity);

    void injectAuthenticationActivity(AuthenticationActivity activity);

    void injectPricingActivity(PricingActivity activity);

    void injectForceUpdateActivity(ForceUpdateActivity activity);

    void injectInstanceIdService(InstanceIdService instanceIdService);


    void injectLoginTVActivity(LoginTVActivity activity);
    void injectSplashTVActivity(SplashTVActivity activity);
    void injectMainTVActivity(MainTVActivity activity);
    void injectResetPasswordTVActivity(ResetPasswordTVActivity activity);
    void injectProfileTVActivity(ProfileTVActivity activity);
    void injectProtocolsTVActivity(ProtocolsTVActivity activity);
    void injectHelpTVActivity(HelpTVActivity activity);
    void injectLocationTVActivity(LocationTVActivity activity);
    void injectSupportTicketTVActivity(SupportTicketTVActivity activity);
    void injectFeedbackTVActivity(FeedbackTVActivity activity);

}