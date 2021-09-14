package com.ivacy.data.retrofitResponses

data class APackage(
    val bShowTrialProduct: Boolean,
    val dPackageBilledPrice: Double,
    val dPackagePrice: Double,
    val iIsBestSeller: Int,
    val iIsFeatured: Int,
    val iIsPackageBilledPrice: Int,
    val iIsSubscription: Int,
    val iPackagePeriod: Int,
    val iSortOrder: Int,
    val sEventTitle: String,
    val sFeaturedTitle: String,
    val sPackageBilledSubtitle: String,
    val sPackageCurrency: String,
    val sPackageCurrencySymbol: String,
    val sPackageDescription: String,
    val sPackageDiscountText: String,
    val sPackageSubtitle: String,
    val sPackageTitle: String,
    var sSKU: String
)