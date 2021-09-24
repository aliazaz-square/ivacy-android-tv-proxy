package com.ivacy.core.INetwork

import com.ivacy.core.model.Resource
import java.lang.reflect.ParameterizedType

interface IBaseNetwork {
    var apiUrl: String
    val apiEndPoint: String
    var apiErrorMessage: String
    val apiSuccessCode: Int
    var apiParams: HashMap<String, String>
    var apiHttpHeaders: HashMap<String, String>
    var apiHttpResponse: String
    var apiMethod: String
    var apiHttpResponseCode: Int


    suspend fun <T> get(
        url: String,
        params: HashMap<String, String>,
        headers: HashMap<String, String>,
        type: T,
        parameterizedType: ParameterizedType
    ): Resource<T>

//
//    suspend fun <T> getWithoutAuth(
//        url: String,
//        type: T,
//        parameterizedType: ParameterizedType
//    ): Resource<T>

}