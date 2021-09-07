package com.ivacy.data.retrofitResponses

import android.os.Parcel
import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.ivacy.data.models.Product

class ProductBody : Parcelable {
    @SerializedName("products")
    @Expose
    var products: List<Product?>? = null

    protected constructor(`in`: Parcel) {
        products?.let { `in`.readList(it, Product::class.java.getClassLoader()) }
    }

    /**
     * No args constructor for use in serialization
     *
     */
    constructor() {}

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeValue(products)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object {
        @JvmField val CREATOR: Parcelable.Creator<ProductBody?> = object : Parcelable.Creator<ProductBody?> {
            override fun createFromParcel(`in`: Parcel): ProductBody? {
                return ProductBody(`in`)
            }

            override fun newArray(size: Int): Array<ProductBody?> {
                return arrayOfNulls(size)
            }
        }
    }
}