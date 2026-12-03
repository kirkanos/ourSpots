package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.BuildConfig

/** Baut die vollstaendige Bild-URL fuer Coil – /api/photos/:id verlangt dieselbe Session-Cookie wie die API. */
fun photoUrl(photoId: String, size: String = "medium"): String =
    "${BuildConfig.API_BASE_URL}photos/$photoId?size=$size"

/** Oeffentliches Foto eines Teilen-Links oder eines Entdecken-Eintrags – ohne Anmeldung erreichbar. */
fun publicPhotoUrl(photoId: String): String =
    "${BuildConfig.API_BASE_URL}entdecken/photos/$photoId"

fun publicSharePhotoUrl(token: String, photoId: String): String =
    "${BuildConfig.API_BASE_URL}public/$token/photos/$photoId"

/** Fertiges Reisevideo – verlangt dieselbe Session-Cookie wie die API, deshalb ueber ExoPlayer+OkHttp statt Intent. */
fun videoFileUrl(tripId: String): String =
    "${BuildConfig.API_BASE_URL}trips/$tripId/video/datei"

fun videoMusikFileUrl(tripId: String): String =
    "${BuildConfig.API_BASE_URL}trips/$tripId/video/musik/datei"
