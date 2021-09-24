package com.ivacy.core.model

data class ProductModel(
    val aPackages: List<PackageModel>,
    val bShowTrialProduct: Boolean,
    val iProductId: Int,
    val iTrialPeriod: Int
)