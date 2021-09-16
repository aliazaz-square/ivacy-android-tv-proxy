package com.ivacy;

import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.pushNotification.MessagingService;
import com.ivacy.modules.DataSourceModule;
import com.ivacy.modules.PicassoModule;
import com.ivacy.ui.aboutIvacy.AboutIvacyActivity;
import com.ivacy.ui.authentication.AuthenticationActivity;
import com.ivacy.ui.authentication.resetPassword.ResetPasswordActivity;
import com.ivacy.ui.forceupdate.ForceUpdateActivity;
import com.ivacy.ui.language.LanguageActivity;
import com.ivacy.ui.main.quickConnect.QuickConnectFragment;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.authentication.resetpassword.ResetPasswordTVActivity;
import com.ivacy.uiTV.authentication.signup.SignUpTVRepository;
import com.ivacy.uiTV.channels.ChannelsTVActivity;
import com.ivacy.uiTV.feedback.FeedbackTVActivity;
import com.ivacy.uiTV.help.HelpTVActivity;
import com.ivacy.uiTV.location.LocationTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.uiTV.plans.PaymentPlansTVRepository;
import com.ivacy.uiTV.profile.ProfileTVActivity;
import com.ivacy.uiTV.splash.SplashTVActivity;
import com.ivacy.uiTV.supportTicket.SupportTicketTVActivity;

import dagger.Component;

//@Singleton
//@Component(modules = {PicassoModule.class, DataSourceModule.class, SharedPrefModule.class})
//public interface AppComponent {
//
//    void injectActionBarActivity(BaseActionBarActivity activity);
//
//    void injectMessagingService(MessagingService messagingService);
//
//    void injectQuickConnectFragment(QuickConnectFragment fragment);
//
//
//    void injectLanguageActivity(LanguageActivity activity);
//
//    void injectAboutIvacyActivity(AboutIvacyActivity activity);
//
//    void injectResetPasswordActivity(ResetPasswordActivity activity);
//
//    void injectAuthenticationActivity(AuthenticationActivity activity);
//
//    void injectForceUpdateActivity(ForceUpdateActivity activity);
//
//    //void injectInstanceIdService(InstanceIdService instanceIdService);
//
//
//    void injectLoginTVActivity(LoginTVActivity activity);
//    void injectSplashTVActivity(SplashTVActivity activity);
//    void injectMainTVActivity(MainTVActivity activity);
//    void injectResetPasswordTVActivity(ResetPasswordTVActivity activity);
//    void injectProfileTVActivity(ProfileTVActivity activity);
//    void injectHelpTVActivity(HelpTVActivity activity);
//    void injectLocationTVActivity(LocationTVActivity activity);
//    void injectSupportTicketTVActivity(SupportTicketTVActivity activity);
//    void injectFeedbackTVActivity(FeedbackTVActivity activity);
//
//    void injectChannelsTVActivity(ChannelsTVActivity activity);
//
//    void injectSignUpTVRepository(SignUpTVRepository repository);
//
//    void injectPaymentPlansRepository(PaymentPlansTVRepository repository);
//
//}