package com.android.bankingapp.di

import android.content.Context
import android.util.Log
import com.android.bankingapp.BuildConfig
import com.android.bankingapp.network.Api
import com.android.bankingapp.network.ApiRepo
import com.android.bankingapp.utils.LogUtils
import com.android.bankingapp.utils.MyPref
import com.android.bankingapp.vm.ApiVM
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private val TAG = "NetworkModule==>"

    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient {
//        return OkHttpClient.Builder()
//            .addInterceptor(RetryInterceptor(5))  // Retry up to 5 times
//            .connectTimeout(1, TimeUnit.MINUTES)  // Set connection timeout
//            .writeTimeout(1, TimeUnit.MINUTES)    // Set write timeout
//            .readTimeout(1, TimeUnit.MINUTES)     // Set read timeout
//            .build()

        return OkHttpClient.Builder()
            .addInterceptor(TokenInterceptor(context))   // Add the token interceptor
            .addInterceptor(RetryInterceptor(5))         // Retry up to 5 times
            .connectTimeout(1, TimeUnit.MINUTES)
            .writeTimeout(1, TimeUnit.MINUTES)
            .readTimeout(1, TimeUnit.MINUTES)
            .build()

    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(CoroutineCallAdapterFactory())  // Add this line
            .build()

    }

    @Provides
    @Singleton
    fun provideNewsApi(retrofit: Retrofit): Api = retrofit.create(Api::class.java)

    @Provides
    @Singleton
    fun provideViewModel(res: ApiRepo): ApiVM {
        return ApiVM(res)
    }

    @Provides
    @Singleton
    fun provideApiRepository(apiService: Api, ctx: Context): ApiRepo {
        Log.e(TAG, "provideApiRepository created ")
        return ApiRepo(apiService, ctx)
    }

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }



}

class RetryInterceptor(private val maxRetries: Int) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var attempt = 0
        var response: Response
        var lastException: Exception? = null

        while (attempt < maxRetries) {
            try {
                response = chain.proceed(chain.request())
                return response
            } catch (e: Exception) {
                lastException = e
                attempt++
            }
        }
        throw lastException ?: IOException("Unknown network error")
    }
}

class TokenInterceptor(private val context: Context) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()
        val token = MyPref.getToken()



        token?.let {
            LogUtils.d("intercept","TOKEN=> $it")
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }

        return chain.proceed(requestBuilder.build())
    }
}
