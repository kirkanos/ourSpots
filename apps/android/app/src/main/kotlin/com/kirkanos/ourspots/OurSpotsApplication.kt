package com.kirkanos.ourspots

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.kirkanos.ourspots.data.AppContainer
import org.osmdroid.config.Configuration

class OurSpotsApplication : Application(), SingletonImageLoader.Factory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // osmdroid verlangt eine eindeutige User-Agent-Kennung, sonst blockt der
        // OSM-Tile-Server irgendwann als vermeintlicher Missbrauch.
        Configuration.getInstance().userAgentValue = packageName
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
    }

    // Fotos haengen hinter /api/photos/:id, geschuetzt durch dieselbe Session-Cookie
    // wie Retrofit – Coil muss also denselben OkHttpClient benutzen.
    override fun newImageLoader(context: coil3.PlatformContext): ImageLoader =
        ImageLoader.Builder(this)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { container.apiClient.okHttpClient })) }
            .build()
}
