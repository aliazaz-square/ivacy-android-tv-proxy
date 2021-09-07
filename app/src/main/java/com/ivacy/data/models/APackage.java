
package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import org.jetbrains.annotations.Nullable;

public class APackage implements Parcelable
{

    @SerializedName("sPackageTitle")
    @Expose
    private String sPackageTitle;
    @SerializedName("dPackagePrice")
    @Expose
    private float dPackagePrice;
    @SerializedName("sPackageCurrency")
    @Expose
    private String sPackageCurrency;
    @SerializedName("sPackageCurrencySymbol")
    @Expose
    private String sPackageCurrencySymbol;
    @SerializedName("sPackageSubtitle")
    @Expose
    private String sPackageSubtitle;
    @SerializedName("iPackagePeriod")
    @Expose
    private int iPackagePeriod;
    @SerializedName("iIsPackageBilledPrice")
    @Expose
    private String iIsPackageBilledPrice;
    @SerializedName("dPackageBilledPrice")
    @Expose
    private float dPackageBilledPrice;
    @SerializedName("sPackageBilledSubtitle")
    @Expose
    private String sPackageBilledSubtitle;
    @SerializedName("iIsFeatured")
    @Expose
    private String iIsFeatured;
    @SerializedName("sFeaturedTitle")
    @Expose
    private String sFeaturedTitle;
    @SerializedName("sSKU")
    @Expose
    private String sSKU;
    @SerializedName("iIsSubscription")
    @Expose
    private int iIsSubscription;
    @SerializedName("iSortOrder")
    @Expose
    private int iSortOrder;
    @SerializedName("iIsBestSeller")
    @Expose
    private int iIsBestSeller;
    @SerializedName("sPackageDiscountText")
    @Expose
    private String sPackageDiscountText;
    @SerializedName("sPackageDescription")
    @Expose
    private String sPackageDescription;
    @SerializedName("bShowTrialProduct")
    @Expose
    private boolean bShowTrialProduct;

    private int iProductId;

    public final static Creator<APackage> CREATOR = new Creator<APackage>() {


        @SuppressWarnings({
                "unchecked"
        })
        public APackage createFromParcel(Parcel in) {
            return new APackage(in);
        }

        public APackage[] newArray(int size) {
            return (new APackage[size]);
        }

    };

    protected APackage(Parcel in) {
        this.sPackageTitle = ((String) in.readValue((String.class.getClassLoader())));
        this.dPackagePrice = ((float) in.readValue((String.class.getClassLoader())));
        this.sPackageCurrency = ((String) in.readValue((String.class.getClassLoader())));
        this.sPackageCurrencySymbol = ((String) in.readValue((String.class.getClassLoader())));
        this.sPackageSubtitle = ((String) in.readValue((String.class.getClassLoader())));
        this.iPackagePeriod = ((int) in.readValue((int.class.getClassLoader())));
        this.iIsPackageBilledPrice = ((String) in.readValue((String.class.getClassLoader())));
        this.dPackageBilledPrice = ((float) in.readValue((String.class.getClassLoader())));
        this.sPackageBilledSubtitle = ((String) in.readValue((String.class.getClassLoader())));
        this.iIsFeatured = ((String) in.readValue((String.class.getClassLoader())));
        this.sFeaturedTitle = ((String) in.readValue((String.class.getClassLoader())));
        this.sSKU = ((String) in.readValue((String.class.getClassLoader())));
        this.iIsSubscription = ((int) in.readValue((String.class.getClassLoader())));
        this.iSortOrder = ((int) in.readValue((Integer.class.getClassLoader())));
        this.iIsBestSeller = ((int) in.readValue((Integer.class.getClassLoader())));
        this.sPackageDiscountText = ((String) in.readValue((String.class.getClassLoader())));
        this.sPackageDescription = ((String) in.readValue((String.class.getClassLoader())));
        this.bShowTrialProduct = ((boolean) in.readValue((Boolean.class.getClassLoader())));
    }

    public APackage() {
    }

    public String getSPackageTitle() {
        return sPackageTitle;
    }

    public void setSPackageTitle(String sPackageTitle) {
        this.sPackageTitle = sPackageTitle;
    }

    public float getDPackagePrice() {
        return dPackagePrice;
    }

    public void setDPackagePrice(float dPackagePrice) {
        this.dPackagePrice = dPackagePrice;
    }

    public String getSPackageCurrency() {
        return sPackageCurrency;
    }

    public void setSPackageCurrency(String sPackageCurrency) {
        this.sPackageCurrency = sPackageCurrency;
    }

    public String getSPackageSubtitle() {
        return sPackageSubtitle;
    }

    public void setSPackageSubtitle(String sPackageSubtitle) {
        this.sPackageSubtitle = sPackageSubtitle;
    }

    public int getIPackagePeriod() {
        return iPackagePeriod;
    }

    public void setIPackagePeriod(int iPackagePeriod) {
        this.iPackagePeriod = iPackagePeriod;
    }

    public String getSIsPackageBilledPrice() {
        return iIsPackageBilledPrice;
    }

    public void setSIsPackageBilledPrice(String sIsPackageBilledPrice) {
        this.iIsPackageBilledPrice = sIsPackageBilledPrice;
    }

    public float getSPackageBilledPrice() {
        return dPackageBilledPrice;
    }

    public void setSPackageBilledPrice(float sPackageBilledPrice) {
        this.dPackageBilledPrice = sPackageBilledPrice;
    }

    public String getSPackageBilledSubtitle() {
        return sPackageBilledSubtitle;
    }

    public void setSPackageBilledSubtitle(String sPackageBilledSubtitle) {
        this.sPackageBilledSubtitle = sPackageBilledSubtitle;
    }

    public String getIIsFeatured() {
        return iIsFeatured;
    }

    public void setIIsFeatured(String iIsFeatured) {
        this.iIsFeatured = iIsFeatured;
    }

    public String getSFeaturedTitle() {
        return sFeaturedTitle;
    }

    public void setSFeaturedTitle(String sFeaturedTitle) {
        this.sFeaturedTitle = sFeaturedTitle;
    }

    public String getSSKU() {
        return sSKU;
    }

    public void setSSKU(String sSKU) {
        this.sSKU = sSKU;
    }

    public int getIIsSubscription() {
        return iIsSubscription;
    }

    public void setIIsSubscription(int iIsSubscription) {
        this.iIsSubscription = iIsSubscription;
    }

    public int getiSortOrder() {
        return iSortOrder;
    }

    public void setiSortOrder(int iSortOrder) {
        this.iSortOrder = iSortOrder;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(sPackageTitle);
        dest.writeValue(dPackagePrice);
        dest.writeValue(sPackageCurrency);
        dest.writeValue(sPackageCurrencySymbol);
        dest.writeValue(sPackageSubtitle);
        dest.writeValue(iPackagePeriod);
        dest.writeValue(iIsPackageBilledPrice);
        dest.writeValue(dPackageBilledPrice);
        dest.writeValue(sPackageBilledSubtitle);
        dest.writeValue(iIsFeatured);
        dest.writeValue(sFeaturedTitle);
        dest.writeValue(sSKU);
        dest.writeValue(iIsSubscription);
        dest.writeValue(iSortOrder);
        dest.writeValue(iIsBestSeller);
        dest.writeValue(sPackageDiscountText);
        dest.writeValue(sPackageDescription);
        dest.writeValue(bShowTrialProduct);
    }

    public int describeContents() {
        return  0;
    }

    public int getIIsBestSeller() {
        return iIsBestSeller;
    }

    public void setIIsBestSeller(int iIsBestSeller) {
        this.iIsBestSeller = iIsBestSeller;
    }

    public String getSPackageDiscountText() {
        return sPackageDiscountText;
    }

    public void setSPackageDiscountText(String sPackageDiscountText) {
        this.sPackageDiscountText = sPackageDiscountText;
    }

    public String getSPackageCurrencySymbol() {
        return sPackageCurrencySymbol;
    }

    public void setSPackageCurrencySymbol(String sPackageCurrencySymbol) {
        this.sPackageCurrencySymbol = sPackageCurrencySymbol;
    }

    public String getSPackageDescription() {
        return sPackageDescription;
    }

    public void setSPackageDescription(String sPackageDescription) {
        this.sPackageDescription = sPackageDescription;
    }

    public int getIProductId() {
        return iProductId;
    }

    public void setIProductId(int iProductId) {
        this.iProductId = iProductId;
    }

    public boolean isbShowTrialProduct() {
        return bShowTrialProduct;
    }

    public void setbShowTrialProduct(boolean bShowTrialProduct) {
        this.bShowTrialProduct = bShowTrialProduct;
    }
}
