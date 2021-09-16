package com.ivacy.modules

import android.app.Application
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import timber.log.Timber
import timber.log.Timber.DebugTree
import javax.inject.Singleton

//@InstallIn(SingletonComponent::class)
//@Module
//object ApplicationModule {
//
////    @Singleton
////    @Provides
////    fun getApplication(@ApplicationContext context: Context): Application {
////        Timber.plant(object : DebugTree() {
////            override fun createStackElementTag(element: StackTraceElement): String? {
////                return super.createStackElementTag(element) + " | " + element.lineNumber
////            }
////        })
////        return context as Application
////    }
//}