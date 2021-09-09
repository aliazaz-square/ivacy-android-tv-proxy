package com.ivacy.billing

interface SubscriptionServiceListener :BillingServiceListener{
    fun onSubscriptionRestored(sku: String?)
    fun onSubscriptionPurchased(sku: String?)
}