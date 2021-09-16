package com.ivacy.modules

import android.content.Context
import android.util.Log
import com.ivacy.common.ssl.IgnoreSSLTrustManager
import com.ivacy.common.ssl.Tls12SocketFactory
import com.ivacy.data.models.daynamicUrls.ApiUrls
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.TlsVersion
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.adapter.rxjava.RxJavaCallAdapterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
import timber.log.Timber
import java.io.File
import java.lang.Exception
import java.util.ArrayList
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton
import javax.net.ssl.SSLContext


@InstallIn(SingletonComponent::class)
@Module
object IvacyNetworkModule {

    var okHttpClient: OkHttpClient? = null

    @Singleton
    @Named("ivacy")
    @Provides
    fun retrofit(@ApplicationContext context: Context,
                 httpClient: OkHttpClient,
                 moshiConverterFactory: MoshiConverterFactory,
                 rxJavaCallAdapterFactory: RxJavaCallAdapterFactory
    ): Retrofit {
        return Retrofit.Builder()
                .baseUrl(ApiUrls.getInstance(context).baseUrl)
                .addConverterFactory(moshiConverterFactory)
                .addCallAdapterFactory(rxJavaCallAdapterFactory)
                .client(httpClient)
                .build();
    }

    @Singleton
    @Provides
    fun moshiConverterFactory(): MoshiConverterFactory = MoshiConverterFactory.create()

    @Singleton
    @Provides
    fun rxJavaCallAdapterFactory(): RxJavaCallAdapterFactory = RxJavaCallAdapterFactory.create()

    @Singleton
    @Provides
    fun okHttpClient(loggingInterceptor: HttpLoggingInterceptor, cache: Cache): OkHttpClient {
        val client = OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .retryOnConnectionFailure(true)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .cache(cache)
                .addInterceptor(loggingInterceptor)
        okHttpClient = enableTls12OnPreLollipop(client).build();
        return okHttpClient as OkHttpClient
    }

    @Singleton
    @Provides
    fun logger(): HttpLoggingInterceptor.Logger {
        return object : HttpLoggingInterceptor.Logger {
            override fun log(message: String) {
                Timber.d(message)
            }
        }
    }

    @Singleton
    @Provides
    fun httpLoggingInterceptor(logger: HttpLoggingInterceptor.Logger): HttpLoggingInterceptor {
        val interceptor = HttpLoggingInterceptor(logger)
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        return interceptor
    }

    @Singleton
    @Provides
    fun cache(cacheFile: File): Cache = Cache(cacheFile, 10 * 1000 * 1000)

    @Singleton
    @Provides
    fun cacheFile(@ApplicationContext context: Context): File {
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
}