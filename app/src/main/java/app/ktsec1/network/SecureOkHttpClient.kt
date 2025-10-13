package app.ktsec1.network

import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

object SecureOkHttpClient {

    private const val HOST_NAME = "pokeapi.co"
    private const val TAG = "SecureOkHttpClient"

    private const val PRIMARY_PIN = "sha256/w1zdwWEtqNZj7FBsR185zzBED/KbGcftjFHxTwQA3hE="
    private const val BACKUP_PIN_1 = "sha256/kIdp6NNEd8wsugYyyIYFsi1ylMCED3hZbSR8ZFsa/A4="
    private const val BACKUP_PIN_2 = "sha256/mEflZT5enoR1FuXLgYYGqnVEoZvmf9c2bVBpiOjYQ0c="

    private val isDebug: Boolean
        get() = try {
            Class.forName("app.ktsec1.BuildConfig")
                .getField("DEBUG")
                .get(null) as Boolean
        } catch (e: Exception) {
            false
        }

    private val loggingInterceptor: HttpLoggingInterceptor
        get() = HttpLoggingInterceptor().apply {
            level = if (isDebug) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }

    val client: OkHttpClient by lazy {
        val certificatePinner = CertificatePinner.Builder()
            .add(HOST_NAME, PRIMARY_PIN)
            .add(HOST_NAME, BACKUP_PIN_1)
            .add(HOST_NAME, BACKUP_PIN_2)
            .build()

        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .certificatePinner(certificatePinner)
            .addInterceptor(loggingInterceptor)
            .build()
    }
}