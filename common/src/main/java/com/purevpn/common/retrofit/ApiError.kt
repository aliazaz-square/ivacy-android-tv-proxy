package com.purevpn.common.retrofit

class ApiError(val errorMessage: String?, val code: String?) : Throwable(errorMessage)