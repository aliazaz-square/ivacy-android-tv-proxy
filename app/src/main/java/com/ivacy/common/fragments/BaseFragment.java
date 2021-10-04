/*
 * Copyright (c) 2012-2015 Arne Schwabe
 * Distributed under the GNU GPL v2 with additional terms. For full terms see the file doc/LICENSE.txt
 */

package com.ivacy.common.fragments;


import static org.koin.java.KoinJavaComponent.inject;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ivacy.R;
import com.ivacy.data.source.IvacyRepository;
import com.squareup.picasso.Picasso;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import kotlin.Lazy;

@AndroidEntryPoint
public abstract class BaseFragment extends Fragment {

    public static boolean sDisableFragmentAnimations = false;

    Lazy<IvacyRepository> lazyIvacyRepository = inject(IvacyRepository.class);
    IvacyRepository ivacyRepository = lazyIvacyRepository.getValue();

    @Inject
    Picasso picasso;

    protected void setTitle(String title) {
        getActionBar().setTitle(title);
        /*Tracker tracker = AppController.getInstance().getTracker(AppController.TrackerName.APP_TRACKER);
        tracker.setScreenName(title);
        tracker.send(new HitBuilders.ScreenViewBuilder().build());*/
    }

    /**
     * Translate Animation between fragments.
     *
     * //@param fragment
     * //@param tag
     */
//    protected void changeFragment(Fragment fragment, String tag) {
//        getActivity().getSupportFragmentManager().beginTransaction()
//                .setCustomAnimations(R.anim.enter, R.anim.exit, R.anim.pop_enter, R.anim.pop_exit)
//                        //.setCustomAnimations(R.animator.enter, R.animator.exit, R.animator.pop_enter, R.animator.pop_exit)
//                .replace(R.id.container, fragment, tag).addToBackStack("back." + tag).commit();
//    }
//
//    protected void changeFragmentWithoutAnimation(Fragment fragment, String tag) {
//        getActivity().getSupportFragmentManager().beginTransaction()
//                //.setCustomAnimations(R.anim.enter, R.anim.exit, R.anim.pop_enter, R.anim.pop_exit)
//                //.setCustomAnimations(R.animator.enter, R.animator.exit, R.animator.pop_enter, R.animator.pop_exit)
//                .replace(R.id.container, fragment, tag).addToBackStack("back." + tag).commit();
//    }

//    protected Fragment getAttachFragment() {
//        return getFragmentManager().findFragmentById(R.id.container);
//    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setHasOptionsMenu(true);


    }


    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
    }

    /**
     * Translate Animation between fragments.
     *
     * @param fragment
     * @param tag
     */
//    protected void changeFragmentWithoutBackStack(Fragment fragment, String tag) {
//        getActivity().getSupportFragmentManager().beginTransaction()
//                .setCustomAnimations(R.anim.enter, R.anim.exit, R.anim.pop_enter, R.anim.pop_exit)
//                        // .setCustomAnimations(R.animator.enter, R.animator.exit, R.animator.pop_enter, R.animator.pop_exit)
//                .replace(R.id.container, fragment, tag).commit();
//    }


    /**
     * Translate Animation between Activities with data.
     *
     * @param cls
     * @param data
     */
    protected <T> void changeActivity(Class<T> cls, Bundle data) {
        Intent resultIntent = new Intent(getActivity(), cls);
        if (data != null)
            resultIntent.putExtras(data);
        startActivity(resultIntent);
        getActivity().overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    protected <T> void changeActivity(Intent intent) {
        startActivity(intent);
        getActivity().overridePendingTransition(R.anim.enter, R.anim.exit);
        getActivity().finish();
    }

    protected <T> void changeActivity(Class<T> cls) {
        Intent resultIntent = new Intent(getActivity(), cls);
        startActivity(resultIntent);
        getActivity().overridePendingTransition(R.anim.enter, R.anim.exit);
        getActivity().finish();
    }

    protected <T> void changeActivity(Class<T> cls, boolean is_finish) {
        Intent resultIntent = new Intent(getActivity(), cls);
        startActivity(resultIntent);
        getActivity().overridePendingTransition(R.anim.enter, R.anim.exit);

    }

    public android.app.ActionBar getActionBar() {
        return getActivity().getActionBar();
    }

    protected void showDialog(String message, String done, DialogClickListener listener) {
        try{
            AlertDialogFragment fragment = AlertDialogFragment.newInstance(message, done, listener);
            fragment.show(getFragmentManager(), "Dialog");
        }
        catch (Exception ex){}

    }

}
