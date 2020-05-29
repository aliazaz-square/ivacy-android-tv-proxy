package com.ivacy.ui.pricing.packagesListBinder;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.amulyakhare.textdrawable.TextDrawable;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.views.slidetounlock.ISlideChangeListener;
import com.ivacy.common.views.TextThumbSeekBar;
import com.ivacy.common.views.slidetounlock.ISlideListener;
import com.ivacy.common.views.slidetounlock.IosSlider;
import com.ivacy.common.views.slidetounlock.SlideLayout;
import com.ivacy.data.models.APackage;
import com.ivacy.databinding.ItemPackageBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.authentication.signUp.SignUpActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.locations.LocationsFragment;
import com.ivacy.ui.main.locations.citiesListBinder.CitiesListModel;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.ivacy.ui.pricing.BuyConfirmDialog;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.ui.pricing.PricingPresenter;
import com.ivacy.ui.splitTunneling.splitTunnelingListBinder.SplitTunnelingAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by munib on 9/26/17.
 */


public class PackagesAdapter extends BaseAdapter {

    private Context context;
    public List<APackage> plansList;
    private LayoutInflater inflater = null;
    private Activity activity;
    int minProgress;
    int maxProgess;
    ViewHolderItem viewHolder;
    PricingActivity pricingActivity;
    public boolean isPopupVisible;
    Typeface typeface;
    boolean isFirstTime = true;
    int width ;
    int height;


    public PackagesAdapter(Activity activity, Context context, List<APackage> plansList) {
        this.activity = activity;
        this.pricingActivity = (PricingActivity) activity;
        this.context = context;
        this.plansList = new ArrayList<APackage>();
        this.plansList.addAll(plansList);
        inflater = (LayoutInflater) context.
                getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        typeface = Typeface.createFromAsset(activity.getAssets(),
                "fonts/Muli-Regular.ttf");
        minProgress = activity.getResources().getInteger(R.integer.progress);
        maxProgess = 100 - minProgress;

    }

    @Override
    public int getCount() {
        return plansList.size();
    }

    @Override
    public APackage getItem(int position) {
        return plansList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        final APackage aPackage = getItem(position);
        // Check if an existing view is being reused, otherwise inflate the view
        if (convertView == null) {

            viewHolder = new ViewHolderItem();
            // inflate the layout
            LayoutInflater inflater = ((Activity) context).getLayoutInflater();

            convertView = inflater.inflate(R.layout.item_package, parent, false);

            viewHolder.tvYearFree = convertView.findViewById(R.id.tvYearFree);
            viewHolder.lblBilledAmount = convertView.findViewById(R.id.lblBilled);
            viewHolder.billedAmount = convertView.findViewById(R.id.billedAmount);
            viewHolder.price = convertView.findViewById(R.id.price);
            viewHolder.perMonth = convertView.findViewById(R.id.perMonth);
            viewHolder.isSelected = convertView.findViewById(R.id.isSelected);
            viewHolder.seekBar = convertView.findViewById(R.id.packageUnlockSeekBar);
            viewHolder.priceLay = convertView.findViewById(R.id.priceLay);
            // store the holder with the view.

            convertView.setTag(viewHolder);

        } else {
            // we've just avoided calling findViewById() on resource everytime
            // just use the viewHolder
            viewHolder = (ViewHolderItem) convertView.getTag();
        }


        viewHolder.seekBar.setTag(position);
        // Lookup view for data population

        viewHolder.seekBar.setProgress(minProgress);

        viewHolder.seekBar.setOnSeekBarChangeListener(seekBarChangeListener);

        // Populate the data into the template view using the data object
        if (aPackage.getIIsFeatured().equals("1")) {
            viewHolder.tvYearFree.setVisibility(View.VISIBLE);
            viewHolder.tvYearFree.setText(aPackage.getSFeaturedTitle());
            viewHolder.tvYearFree.setTypeface(typeface);
        } else {
            viewHolder.tvYearFree.setVisibility(View.GONE);
        }

        if (aPackage.getSIsPackageBilledPrice().equals("1")) {
            viewHolder.lblBilledAmount.setVisibility(View.VISIBLE);
            viewHolder.lblBilledAmount.setTypeface(typeface);

            viewHolder.billedAmount.setVisibility(View.VISIBLE);
            String pricefloat = String.format("%.2f", aPackage.getSPackageBilledPrice());
            viewHolder.billedAmount.setText(pricefloat);
            viewHolder.billedAmount.setText(aPackage.getSPackageBilledPrice() + "");
            viewHolder.billedAmount.setTypeface(typeface);

        } else {
            viewHolder.lblBilledAmount.setVisibility(View.INVISIBLE);
            viewHolder.billedAmount.setVisibility(View.INVISIBLE);
        }

        viewHolder.price.setText(aPackage.getDPackagePrice() + " " + aPackage.getSPackageCurrency());
        viewHolder.price.setTypeface(typeface);

        viewHolder.perMonth.setText(aPackage.getSPackageSubtitle());
        viewHolder.perMonth.setTypeface(typeface);


        viewHolder.priceLay.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                viewHolder.priceLay.getViewTreeObserver().removeOnPreDrawListener(this);
                width = viewHolder.priceLay.getWidth();
                height = viewHolder.priceLay.getHeight();

                for (int i = 0; i < getCount(); i++) {
                    viewHolder = (ViewHolderItem) pricingActivity.binding.packages.getChildAt(i).getTag();
                    viewHolder.seekBar.setThumb(getThumb(typeface, width, height, plansList.get(i).getSPackageTitle(), R.color.orange_color));
                    viewHolder.seekBar.setProgress(minProgress);
                    viewHolder.priceLay.setGravity(Gravity.END);
                }
                // put your code here
                return false;
            }
        });


        if (viewHolder.seekBar.getProgress() <= minProgress) {
            viewHolder.seekBar.setThumb(getThumb(typeface,width, height, aPackage.getSPackageTitle(), R.color.orange_color));
            viewHolder.seekBar.setProgress(minProgress);
            viewHolder.priceLay.setGravity(Gravity.END);
        } else {
            viewHolder.seekBar.setThumb(getThumb(typeface,width, height, aPackage.getSPackageTitle() + " selected", R.color.green_color));
            viewHolder.seekBar.setProgress(maxProgess);
            viewHolder.priceLay.setGravity(Gravity.START);
        }

        viewHolder.seekBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final int position = pricingActivity.binding.packages.getPositionForView((View) viewHolder.seekBar.getParent());

            }
        });


        return convertView;
    }

    class ViewHolderItem {

        TextView tvYearFree;
        TextView lblBilledAmount;
        TextView billedAmount;
        TextView price;
        TextView perMonth;
        TextView isSelected;
        SeekBar seekBar;
        LinearLayout priceLay;
    }


    private SeekBar.OnSeekBarChangeListener seekBarChangeListener = new SeekBar.OnSeekBarChangeListener() {
        @Override
        public void onProgressChanged(final SeekBar seekBar, int progress, boolean fromUser) {

//            if(fromUser) {
//                if (progress <= minProgress) {
//                    seekBar.setEnabled(false);
//
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            seekBar.setEnabled(true);
//                        }
//                    }, 5);
//                }
//
//                if (progress >= maxProgess) {
//                    seekBar.setEnabled(false);
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            seekBar.setEnabled(true);
//                        }
//                    }, 5);
//                }
//            }

//            if(fromUser) {
//                final int position = pricingActivity.binding.packages.getPositionForView((View) seekBar.getParent());
//                if(progress<=minProgress){
//                    APackage aPackage = (APackage) pricingActivity.binding.packages.getItemAtPosition(position);
//                    viewHolder = (ViewHolderItem) pricingActivity.binding.packages.getChildAt(position).getTag();
//                    viewHolder.seekBar.setThumb(getThumb(typeface,viewHolder.priceLay.getWidth(), viewHolder.priceLay.getHeight(), aPackage.getSPackageTitle(), R.color.orange_color));
//                    viewHolder.seekBar.setProgress(minProgress);
//                    viewHolder.priceLay.setGravity(Gravity.END);
//                }else if(progress<=maxProgess){
//                    APackage aPackage = (APackage) pricingActivity.binding.packages.getItemAtPosition(position);
//                    viewHolder = (ViewHolderItem) pricingActivity.binding.packages.getChildAt(position).getTag();
//                    viewHolder.seekBar.setThumb(getThumb(typeface,viewHolder.priceLay.getWidth(), viewHolder.priceLay.getHeight(), aPackage.getSPackageTitle() + " selected", R.color.green_color));
//                    viewHolder.seekBar.setProgress(maxProgess);
//                    viewHolder.priceLay.setGravity(Gravity.START);
//                }
//
//            }

        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {

        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {

            final int position = pricingActivity.binding.packages.getPositionForView((View) seekBar.getParent());

            if (seekBar.getProgress() >= maxProgess) {
                for (int i = 0; i < pricingActivity.binding.packages.getAdapter().getCount(); i++) {
                    if (position != i) {

                        APackage aPackage = (APackage) pricingActivity.binding.packages.getItemAtPosition(i);
                        viewHolder = (ViewHolderItem) pricingActivity.binding.packages.getChildAt(i).getTag();
                        viewHolder.seekBar.setThumb(getThumb(typeface, width, height, aPackage.getSPackageTitle(), R.color.orange_color));
                        //viewHolder.seekBar.setProgress(minProgress);
                        animateSeek(viewHolder.seekBar,minProgress);
                        viewHolder.priceLay.setGravity(Gravity.END);

                    } else {
                        APackage aPackage = (APackage) pricingActivity.binding.packages.getItemAtPosition(i);
                        viewHolder = (ViewHolderItem) pricingActivity.binding.packages.getChildAt(i).getTag();
                        viewHolder.seekBar.setThumb(getThumb(typeface, width, height, aPackage.getSPackageTitle() + " selected", R.color.green_color));
                        //viewHolder.seekBar.setProgress(maxProgess);
                        viewHolder.priceLay.setGravity(Gravity.START);

                        animateSeek(viewHolder.seekBar,maxProgess);

                        if (!isPopupVisible) {
                            if (ConnectionProfile.getConnectingProfile().getiIsPremium() == 1) {
                                PricingActivity.ssku = plansList.get(position).getSSKU();
                                PricingActivity.package_period = plansList.get(position).getIPackagePeriod();
                                PricingActivity.currency = plansList.get(position).getSPackageCurrency();
                                PricingActivity.price = plansList.get(position).getSPackageBilledPrice();

                                if(pricingActivity!=null && !pricingActivity.isFinishing()) {
                                    BuyConfirmDialog buyConfirmDialog = new BuyConfirmDialog(pricingActivity, pricingActivity.binding.packages.getAdapter(), position);
                                    buyConfirmDialog.show();
                                }

                            } else {
                                PricingActivity.ssku = plansList.get(position).getSSKU();
                                PricingActivity.package_period = plansList.get(position).getIPackagePeriod();
                                PricingActivity.currency = plansList.get(position).getSPackageCurrency();
                                PricingActivity.price = plansList.get(position).getSPackageBilledPrice();

                                isPopupVisible = true;
                                if (!Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)) {
                                    Intent intent = new Intent(activity, SignUpActivity.class);
                                    activity.startActivityForResult(intent, Constants.LOGIN_REQUEST_CODE);
                                    isPopupVisible = false;
                                } else {
                                    ((PricingActivity) activity).proceedToPurchase(plansList.get(position).getSSKU(), PricingActivity.hashSku);
                                    isPopupVisible = false;
                                }
                            }
                        }

                    }
                }
            } else {


                    if(seekBar.getProgress()>=maxProgess){
                        APackage aPackage = (APackage) pricingActivity.binding.packages.getItemAtPosition(position);
                        viewHolder = (ViewHolderItem) pricingActivity.binding.packages.getChildAt(position).getTag();
                        viewHolder.seekBar.setThumb(getThumb(typeface, width, height, aPackage.getSPackageTitle(), R.color.orange_color));
                        //viewHolder.seekBar.setProgress(minProgress);
                        animateSeek(viewHolder.seekBar,minProgress);
                        viewHolder.priceLay.setGravity(Gravity.END);
                        isPopupVisible =false;
                    }
                    else {
                        APackage aPackage = (APackage) pricingActivity.binding.packages.getItemAtPosition(position);
                        viewHolder = (ViewHolderItem) pricingActivity.binding.packages.getChildAt(position).getTag();
                        viewHolder.seekBar.setThumb(getThumb(typeface, width, height, aPackage.getSPackageTitle() + " selected", R.color.green_color));
                        //viewHolder.seekBar.setProgress(maxProgess);
                        animateSeek(viewHolder.seekBar,maxProgess);

                        viewHolder.priceLay.setGravity(Gravity.START);

                        if (!isPopupVisible) {
                            if (ConnectionProfile.getConnectingProfile().getiIsPremium() == 1) {

                                PricingActivity.ssku = plansList.get(position).getSSKU();
                                PricingActivity.package_period = plansList.get(position).getIPackagePeriod();
                                PricingActivity.currency = plansList.get(position).getSPackageCurrency();
                                PricingActivity.price = plansList.get(position).getSPackageBilledPrice();

                                if(pricingActivity!=null) {
                                    BuyConfirmDialog buyConfirmDialog = new BuyConfirmDialog(pricingActivity, pricingActivity.binding.packages.getAdapter(), position);
                                    buyConfirmDialog.show();
                                }

                            } else {
                                PricingActivity.ssku = plansList.get(position).getSSKU();
                                PricingActivity.package_period = plansList.get(position).getIPackagePeriod();
                                PricingActivity.currency = plansList.get(position).getSPackageCurrency();
                                PricingActivity.price = plansList.get(position).getSPackageBilledPrice();

                                isPopupVisible = true;
                                if (!Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)) {
                                    Intent intent = new Intent(activity, SignUpActivity.class);
                                    activity.startActivityForResult(intent, Constants.LOGIN_REQUEST_CODE);
                                    isPopupVisible = false;
                                } else {
                                    ((PricingActivity) activity).proceedToPurchase(plansList.get(position).getSSKU(), PricingActivity.hashSku);
                                    isPopupVisible = false;
                                }
                            }
                        }
                    }
                }



        }
    };

    private void animateSeek(final SeekBar mSeek, final int toVal) {
        new Thread(new Runnable() {
            @Override
            public void run() {

                while (true) {
                    if (mSeek.getProgress() == toVal) {
                        break;
                    }
                    int mProgress = mSeek.getProgress();
                    if (mProgress < toVal) {
                        mProgress++;

                    } else if (mProgress > toVal) {
                        mProgress--;
                    }

                    mSeek.setProgress(mProgress);

                    try {
                        Thread.sleep(5);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }


    private Drawable getThumb(Typeface typeface, int width, int height, String text, int color) {
        int size = activity.getResources().getInteger(R.integer.thumb_text_size);

        int newWidth = width / (int) 2.5;
        newWidth = newWidth - 60;
        TextDrawable drawable = TextDrawable.builder()
                .beginConfig()
                .width(newWidth)  // width in px
                .height(height)
                .useFont(typeface)
                .fontSize(size)
                .endConfig()
                .buildRoundRect(text, ContextCompat.getColor(context, color), 100);

        return drawable;
    }


    private void showConfirmationDialog(final Activity activity, final int position) {

        AlertDialog alertDialog = new AlertDialog.Builder(
                activity).create();

        // Setting Dialog Title
        alertDialog.setTitle(activity.getString(R.string.label_notice));

        // Setting Dialog Message
        alertDialog.setMessage(activity.getString(R.string.label_notice_desc));

        alertDialog.setCanceledOnTouchOutside(false);

        // Setting OK Button
        alertDialog.setButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                // Write your code here to execute after dialog closed
                PricingActivity.ssku = plansList.get(position).getSSKU();
                PricingActivity.package_period = plansList.get(position).getIPackagePeriod();
                PricingActivity.currency = plansList.get(position).getSPackageCurrency();
                PricingActivity.price = plansList.get(position).getSPackageBilledPrice();

                isPopupVisible = true;
                if (!Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)) {
                    Intent intent = new Intent(activity, SignUpActivity.class);
                    activity.startActivityForResult(intent, Constants.LOGIN_REQUEST_CODE);
                    isPopupVisible = false;
                } else {
                    ((PricingActivity) activity).proceedToPurchase(plansList.get(position).getSSKU(), PricingActivity.hashSku);
                    isPopupVisible = false;
                }
            }
        });

        // Showing Alert Message
        alertDialog.show();
    }


}