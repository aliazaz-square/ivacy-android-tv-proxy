package com.ivacy.core.INetwork

import com.ivacy.core.model.Resource
import java.lang.reflect.ParameterizedType

interface IBaseNetwork {

    var apiUrl: String
    val apiEndPoint: String
    var apiErrorMessage: String
    val apiSuccessCode: Int
    var apiParams: HashMap<String, String>
    var apiRequestString: String
    var apiHttpHeaders: HashMap<String, String>
    var apiHttpResponse: String
    var apiMethod: String
    var apiHttpResponseCode: Int


    suspend fun <T> get(
        baseUrl: String,
        endPoint: String,
        headers: HashMap<String, String>,
        params: HashMap<String, String>,
        type: T,
        parameterizedType: ParameterizedType,
        retry:Boolean
    ): Resource<T>

    suspend fun <T> post(
        baseUrl: String,
        endPoint: String,
        headers: HashMap<String, String>,
        body: String,
        type: T,
        parameterizedType: ParameterizedType,
        retry:Boolean
    ): Resource<T>

}