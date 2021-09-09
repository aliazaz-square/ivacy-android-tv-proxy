package com.ivacy.billing

interface PurchaseServiceListener : BillingServiceListener {
    override fun onPricesUpdated(iapKeyPrices: Map<String, String>)
    fun onProductPurchased(sku: String)
    fun onProductRestored(sku: String)
}