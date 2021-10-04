package com.purevpn.common.retrofit

import okhttp3.ResponseBody
import retrofit2.Converter


class EnvelopeConverter<T>(private val converter: Converter<ResponseBody, Envelope<T>>) : Converter<ResponseBody, T> {
    override fun convert(value: ResponseBody): T {
        val response = converter.convert(value)

        if (response?.header?.code == "0") {

            if (response.body != null)
                return response.body

        }
        // RxJava will call onError with this exception
        throw ApiError(response?.header?.message, response?.header?.code)
    }
}