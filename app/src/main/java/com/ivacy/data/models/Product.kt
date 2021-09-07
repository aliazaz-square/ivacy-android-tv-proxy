package com.ivacy.data.models

import android.os.Parcel
import android.os.Parcelable
import android.os.Parcelable.Creator
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Product : Parcelable {
    @SerializedName("iProductId")
    @Expose
    var iProductId: Int? = null

    @SerializedName("iTrialPeriod")
    @Expose
    var iTrialPeriod: Int? = null

    @SerializedName("aPackages")
    @Expose
    var aPackages: List<APackage?>? = null

    protected constructor(`in`: Parcel) {
        iProductId = `in`.readValue(Int::class.java.classLoader) as Int?
        iTrialPeriod = `in`.readValue(Int::class.java.classLoader) as Int?
        aPackages?.let { `in`.readList(it, APackage::class.java.classLoader) }
    }

    constructor() {}

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeValue(iProductId)
        dest.writeValue(iTrialPeriod)
        dest.writeList(aPackages)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object {
        @JvmField val CREATOR: Creator<Product?> = object : Creator<Product?> {
            override fun createFromParcel(`in`: Parcel): Product? {
                return Product(`in`)
            }

            override fun newArray(size: Int): Array<Product?> {
                return arrayOfNulls(size)
            }
        }
    }
}