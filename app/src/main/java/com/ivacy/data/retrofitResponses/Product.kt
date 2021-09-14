package com.ivacy.data.retrofitResponses

data class Product(
    val aPackages: List<APackage>,
    val bShowTrialProduct: Boolean,
    val iProductId: Int,
    val iTrialPeriod: Int
)