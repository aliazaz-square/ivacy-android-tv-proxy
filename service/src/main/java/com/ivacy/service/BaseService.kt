package com.ivacy.service

import android.content.Context
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

open class BaseService:KoinComponent {

    protected val context: Context by inject()

}