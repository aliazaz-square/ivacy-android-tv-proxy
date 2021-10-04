package com.ivacy.modules.koin

import android.content.Context
import android.util.Log
import com.datalayermodule.db.dataLayer.LocalDataSource
import com.ivacy.AppController
import com.ivacy.common.ssl.IgnoreSSLTrustManager
import com.ivacy.common.ssl.Tls12SocketFactory
import com.ivacy.core.INetwork.IAccessTokenNetwork
import com.ivacy.core.INetwork.IAuthenticationNetwork
import com.ivacy.core.INetwork.INetworkApi
import com.ivacy.core.INetwork.IProductPlansNetwork
import com.ivacy.core.IService.IAuthenticationService
import com.ivacy.core.IService.IProductPlansService
import com.ivacy.core.helper.WebRequestHelper
import com.ivacy.data.models.daynamicUrls.ApiUrls
import com.ivacy.data.source.IvacyApi
import com.ivacy.data.source.IvacyRepository
import com.ivacy.data.source.remote.RemoteDataSource
import com.ivacy.modules.IvacyNetworkModule
import com.ivacy.network.AccessTokenNetwork
import com.ivacy.network.AuthenticationNetworkImpl
import com.ivacy.network.ProductPlansNetworkImpl
import com.ivacy.service.AuthenticationService
import com.ivacy.service.ProductPlansServiceImpl
import com.jakewharton.picasso.OkHttp3Downloader
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import com.squareup.picasso.Picasso
import okhttp3.Cache
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.TlsVersion
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.adapter.rxjava.RxJavaCallAdapterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
import timber.log.Timber
import java.io.File
import java.lang.Exception
import java.util.ArrayList
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext

object KoinModules {

    var okHttpClient: OkHttpClient? = null

    val koinModules = module {
        single { makeRetrofitService() }
        single { WebRequestHelper() }
        factory<IProductPlansNetwork> { ProductPlansNetworkImpl() }
        factory<IProductPlansService> { ProductPlansServiceImpl() }
        factory<IAuthenticationNetwork> { AuthenticationNetworkImpl() }
        factory<IAuthenticationService> { AuthenticationService() }
        factory<IAccessTokenNetwork> { AccessTokenNetwork() }
    }

    val ivacyApiModule = module {
        single { makeIvacyApiInstance() }
    }

    val dataSourceModules = module {
        single { getAppContext() }
        single { LocalDataSource(get()) }
        single { RemoteDataSource(get(), get()) }
        single { IvacyRepository(get(), get(), get()) }
        single { ApiUrls.getInstance(get()) }
    }

    val picassoModule = module {
        single { makePicassoInstance() }
    }


    private fun makePicassoInstance(): Picasso {
        return Picasso.Builder(getAppContext())
            .downloader(
                okHttpDownloader(
                    getOkHttpClient(
                        httpLoggingInterceptor(logger()),
                        cache()
                    )
                )
            )
            .build()
    }


    private fun getAppContext(): Context {
        return AppController.getInstance()
    }

    private fun makeRetrofitService(): INetworkApi {
        val okHttpClient = OkHttpClient().newBuilder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .cache(null)
            .build()
        return Retrofit.Builder()
            .baseUrl(com.ivacy.core.helper.ApiUrls.BASE_URL)
            .addConverterFactory(moshiConverterFactory())
            .addCallAdapterFactory(CoroutineCallAdapterFactory())
            .client(okHttpClient)
            .build().create(INetworkApi::class.java)
    }

    private fun makeIvacyApiInstance(): IvacyApi {
        return Retrofit.Builder()
            .baseUrl(com.ivacy.core.helper.ApiUrls.BASE_URL)
            .addConverterFactory(moshiConverterFactory())
            .addCallAdapterFactory(rxJavaCallAdapterFactory())
            .client(getOkHttpClient(httpLoggingInterceptor(logger()), cache()))
            .build().create(IvacyApi::class.java)
    }

    private fun cache(): Cache = Cache(getCacheFile(getAppContext()), 10 * 1000 * 1000)

    private fun logger(): HttpLoggingInterceptor.Logger {
        return object : HttpLoggingInterceptor.Logger {
            override fun log(message: String) {
                Timber.d(message)
            }
        }
    }

    private fun getOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        cache: Cache
    ): OkHttpClient {
        val client = OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .cache(cache)
            .addInterceptor(loggingInterceptor)
        IvacyNetworkModule.okHttpClient = enableTls12OnPreLollipop(client).build();
        return IvacyNetworkModule.okHttpClient as OkHttpClient
    }

    private fun httpLoggingInterceptor(logger: HttpLoggingInterceptor.Logger): HttpLoggingInterceptor {
        val interceptor = HttpLoggingInterceptor(logger)
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        return interceptor
    }

    private fun getCacheFile(context: Context): File {
        val cacheFile = File(context.cacheDir, "Okhttp-cache")
        cacheFile.mkdirs()
        return cacheFile
    }

    private fun enableTls12OnPreLollipop(client: OkHttpClient.Builder): OkHttpClient.Builder {
        try {
            val sc = SSLContext.getInstance("TLSv1.2")
            sc.init(null, null, null)
            client.sslSocketFactory(Tls12SocketFactory(sc.socketFactory), IgnoreSSLTrustManager())
            val cs = ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
                .tlsVersions(TlsVersion.TLS_1_2)
                .build()
            val specs: MutableList<ConnectionSpec> = ArrayList()
            specs.add(cs)
            specs.add(ConnectionSpec.COMPATIBLE_TLS)
            specs.add(ConnectionSpec.CLEARTEXT)
            client.connectionSpecs(specs)
        } catch (exc: Exception) {
            Log.e("OkHttpTLSCompat", "Error while setting TLS 1.2", exc)
        }
        return client
    }

    private fun rxJavaCallAdapterFactory(): RxJavaCallAdapterFactory =
        RxJavaCallAdapterFactory.create()

    private fun moshiConverterFactory(): MoshiConverterFactory = MoshiConverterFactory.create()

    private fun okHttpDownloader(okHttpClient: OkHttpClient): OkHttp3Downloader {
        return OkHttp3Downloader(okHttpClient)
    }

}