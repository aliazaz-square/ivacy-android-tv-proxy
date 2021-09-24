package com.ivacy.core.helper

import com.ivacy.core.model.Resource
import com.squareup.moshi.Moshi
import java.lang.reflect.ParameterizedType


object Utilities {
    fun <T> mapModel(t: T, response: String, type: ParameterizedType): Resource<T> {
        return try {
            val moshi = Moshi.Builder().build()
            val adapter = moshi.adapter<T>(type)
            val fromJson = adapter.fromJson(response)
            if (fromJson != null) {
                Resource.Success(fromJson)
            } else {
                Resource.Error(java.lang.Exception("Something went wrong"))
            }

        } catch (e: Exception) {
            Resource.Error(e)
        }

    }
}