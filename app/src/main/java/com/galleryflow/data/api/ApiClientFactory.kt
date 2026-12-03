package com.galleryflow.data.api

import android.content.Context
import com.galleryflow.BuildConfig
import com.galleryflow.ui.settings.SettingsManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Creates a [DeepSeekApi] instance that respects the user's
 * runtime API key override (from Settings) above the build-time key.
 *
 * Priority: SettingsManager.deepseekApiKey > BuildConfig.DEEPSEEK_API_KEY
 */
object ApiClientFactory {

    @Volatile
    private var cachedApi: DeepSeekApi? = null
    private var cachedKeyHash: Int = 0

    /**
     * Returns a singleton [DeepSeekApi]. Rebuilds the client when the
     * effective API key or base URL changes.
     */
    fun getApi(context: Context): DeepSeekApi {
        val settings = SettingsManager.get(context)
        val key = getEffectiveKey(settings)
        val runtimeUrl = settings.getEffectiveBaseUrl()
        val url = runtimeUrl.ifBlank { BuildConfig.DEEPSEEK_BASE_URL }
        val hash = (key + url).hashCode()

        if (cachedApi == null || cachedKeyHash != hash) {
            cachedApi = buildApi(key, url)
            cachedKeyHash = hash
        }
        return cachedApi!!
    }

    fun getEffectiveKey(settings: SettingsManager): String {
        val runtime = settings.deepseekApiKey.trim()
        return runtime.ifBlank { BuildConfig.DEEPSEEK_API_KEY }
    }

    private fun buildApi(apiKey: String, baseUrl: String): DeepSeekApi {
        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .build()
            chain.proceed(request)
        }

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(DeepSeekApi::class.java)
    }
}
