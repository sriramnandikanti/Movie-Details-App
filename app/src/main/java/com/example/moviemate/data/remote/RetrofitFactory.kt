package com.example.moviemate.data.remote

import com.example.moviemate.BuildConfig
import com.google.gson.GsonBuilder
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.math.min

private const val BASE_URL = "https://api.themoviedb.org/3/"

fun createRetrofit(apiKey: String, cache: Cache? = null): Retrofit {
    val clientBuilder = OkHttpClient.Builder()
        .proxy(java.net.Proxy.NO_PROXY)
        .connectTimeout(40, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(40, TimeUnit.SECONDS)


    cache?.let { clientBuilder.cache(it) }

    // Add API key as query parameter, handle retries (429/5xx) and timeouts
    clientBuilder.addInterceptor(ApiKeyInterceptor(apiKey))
    clientBuilder.addInterceptor(RetryInterceptor())

    if (BuildConfig.DEBUG || BuildConfig.ENABLE_HTTP_LOGS) {
        val log = HttpLoggingInterceptor()
        log.level = HttpLoggingInterceptor.Level.BASIC
        clientBuilder.addInterceptor(log)
    }

    val gson = GsonBuilder()
        .setLenient()
        .create()

    return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .client(clientBuilder.build())
        .build()
}

private class ApiKeyInterceptor(private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original: Request = chain.request()
        val url = original.url.newBuilder()
            .addQueryParameter("api_key", apiKey)
            .build()
        val req = original.newBuilder().url(url).build()
        return chain.proceed(req)
    }
}

/**
 * Simple exponential backoff retry for 429/5xx up to maxRetries.
 */
class RetryInterceptor(private val maxRetries: Int = 3) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var tryCount = 0
        var response: Response
        var request = chain.request()
        var waitTimeMs = 500L

        while (true) {
            response = try {
                chain.proceed(request)
            } catch (io: IOException) {
                if (tryCount >= maxRetries) throw io else {
                    Thread.sleep(waitTimeMs)
                    tryCount++
                    waitTimeMs = min(waitTimeMs * 2, 5000L)
                    continue
                }
            }

            if ((response.code == 429 || response.code in 500..599) && tryCount < maxRetries) {
                response.close()
                Thread.sleep(waitTimeMs)
                tryCount++
                waitTimeMs = min(waitTimeMs * 2, 5000L)
                continue
            }
            return response
        }
    }
}
