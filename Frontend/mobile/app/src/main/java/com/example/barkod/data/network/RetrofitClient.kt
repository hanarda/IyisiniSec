package com.example.barkod.data.network

import com.example.barkod.data.api.AuthApi
import com.example.barkod.data.api.CategoryApi
import com.example.barkod.data.api.KeycloakApi
import com.example.barkod.data.api.PreferencesApi
import com.example.barkod.data.api.ProductApi
import com.example.barkod.data.api.ProductAnalyzerApi
import com.example.barkod.data.api.UserApi
import com.example.barkod.util.Config
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = Config.API_GATEWAY_URL

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }


    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val keycloakRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Config.KEYCLOAK_HOST + "/") // Ensure trailing slash
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val categoryApi: CategoryApi by lazy {
        retrofit.create(CategoryApi::class.java)
    }

    val productApi: ProductApi by lazy {
        retrofit.create(ProductApi::class.java)
    }

    val preferencesApi: PreferencesApi by lazy {
        retrofit.create(PreferencesApi::class.java)
    }

    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }

    val userApi: UserApi by lazy {
        retrofit.create(UserApi::class.java)
    }

    val keycloakApi: KeycloakApi by lazy {
        keycloakRetrofit.create(KeycloakApi::class.java)
    }

    val productAnalyzerApi: ProductAnalyzerApi by lazy {
        retrofit.create(ProductAnalyzerApi::class.java)
    }
}
