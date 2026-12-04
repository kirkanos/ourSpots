package com.kirkanos.ourspots.network

import android.content.Context
import com.kirkanos.ourspots.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Ein OkHttpClient fuer Retrofit und fuer Coil (Fotos): beide muessen dieselbe
 * Session-Cookie mitschicken, sonst liefert /api/photos/:id ein 401.
 */
class ApiClient(context: Context) {
    val cookieJar = PersistentCookieJar(context.applicationContext)

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            },
        )
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val spotsApi: SpotsApi = retrofit.create(SpotsApi::class.java)
    val tripsApi: TripsApi = retrofit.create(TripsApi::class.java)
    val vehiclesApi: VehiclesApi = retrofit.create(VehiclesApi::class.java)
    val routingApi: RoutingApi = retrofit.create(RoutingApi::class.java)
    val journalApi: JournalApi = retrofit.create(JournalApi::class.java)
    val shareApi: ShareApi = retrofit.create(ShareApi::class.java)
    val publicApi: PublicApi = retrofit.create(PublicApi::class.java)
    val videoApi: VideoApi = retrofit.create(VideoApi::class.java)
    val geocodeApi: GeocodeApi = retrofit.create(GeocodeApi::class.java)
    val importApi: ImportApi = retrofit.create(ImportApi::class.java)
    val adminApi: AdminApi = retrofit.create(AdminApi::class.java)
}
