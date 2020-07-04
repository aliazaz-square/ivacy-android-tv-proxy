package com.purevpn.common.retrofit

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonQualifier
import com.squareup.moshi.ToJson


@Retention(AnnotationRetention.RUNTIME)
@JsonQualifier
annotation class isBoolean

class BooleanAdapter {
    @ToJson
    fun booleantoJson(@isBoolean value: Boolean): Boolean = value

    @FromJson
    @isBoolean
    fun fromJsontoBoolean(value: String): Boolean = value.toBoolean()

}