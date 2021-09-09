package com.ivacy.billing

interface BillingServiceListener {
    fun onPricesUpdated(iapKeyPrices: Map<String, String>)
}