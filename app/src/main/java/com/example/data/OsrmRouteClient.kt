package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class OsrmRouteResult(
    val points: List<GeoPoint>,
    val durationMinutes: Int,
    val distanceKm: Double,
    val isFallback: Boolean
)

object OsrmRouteClient {

    private val cache = ConcurrentHashMap<String, OsrmRouteResult>()

    suspend fun fetchDrivingRoute(
        userPoint: GeoPoint,
        turfPoint: GeoPoint
    ): OsrmRouteResult {
        val key = buildCacheKey(userPoint, turfPoint)
        cache[key]?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val urlString = "https://router.project-osrm.org/route/v1/driving/" +
                    "${userPoint.longitude},${userPoint.latitude};" +
                    "${turfPoint.longitude},${turfPoint.latitude}" +
                    "?overview=full&geometries=geojson"

                val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5500
                    readTimeout = 5500
                    setRequestProperty("User-Agent", "TurfPulse-Android/1.0")
                }

                try {
                    if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                        val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                        val parsed = parseOsrmResponse(responseText, userPoint, turfPoint)
                        if (parsed != null) {
                            cache[key] = parsed
                            return@withContext parsed
                        }
                    }
                } finally {
                    connection.disconnect()
                }
            } catch (_: Exception) {
                // Fall back to direct dashed route below when offline or unreachable
            }

            buildFallbackRoute(userPoint, turfPoint)
        }
    }

    private fun parseOsrmResponse(
        jsonBody: String,
        userPoint: GeoPoint,
        turfPoint: GeoPoint
    ): OsrmRouteResult? {
        val root = JSONObject(jsonBody)
        if (root.optString("code") != "Ok") return null
        val routes = root.optJSONArray("routes") ?: return null
        if (routes.length() == 0) return null

        val route = routes.getJSONObject(0)
        val distanceMeters = route.optDouble("distance", 0.0)
        val durationSeconds = route.optDouble("duration", 0.0)
        val geometry = route.optJSONObject("geometry") ?: return null
        val coordinates = geometry.optJSONArray("coordinates") ?: return null

        val points = ArrayList<GeoPoint>(coordinates.length())
        for (i in 0 until coordinates.length()) {
            val pair = coordinates.optJSONArray(i) ?: continue
            if (pair.length() >= 2) {
                val lon = pair.getDouble(0)
                val lat = pair.getDouble(1)
                points.add(GeoPoint(lat, lon))
            }
        }
        if (points.size < 2) {
            points.clear()
            points.add(userPoint)
            points.add(turfPoint)
        }

        val distanceKm = ((distanceMeters / 1000.0) * 10.0).roundToInt() / 10.0
        val durationMinutes = (durationSeconds / 60.0).roundToInt().coerceAtLeast(1)

        return OsrmRouteResult(
            points = points,
            durationMinutes = durationMinutes,
            distanceKm = distanceKm.coerceAtLeast(0.1),
            isFallback = false
        )
    }

    fun buildFallbackRoute(userPoint: GeoPoint, turfPoint: GeoPoint): OsrmRouteResult {
        val distanceKm = haversineKm(
            lat1 = userPoint.latitude,
            lon1 = userPoint.longitude,
            lat2 = turfPoint.latitude,
            lon2 = turfPoint.longitude
        ).coerceAtLeast(0.2)
        // Average Chennai urban speed ~24 km/h
        val etaMinutes = ((distanceKm / 24.0) * 60.0).roundToInt().coerceAtLeast(3)
        return OsrmRouteResult(
            points = listOf(userPoint, turfPoint),
            durationMinutes = etaMinutes,
            distanceKm = distanceKm,
            isFallback = true
        )
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return ((earthRadiusKm * c) * 10.0).roundToInt() / 10.0
    }

    private fun buildCacheKey(userPoint: GeoPoint, turfPoint: GeoPoint): String {
        val uLat = (userPoint.latitude * 1000).roundToInt()
        val uLon = (userPoint.longitude * 1000).roundToInt()
        val tLat = (turfPoint.latitude * 10000).roundToInt()
        val tLon = (turfPoint.longitude * 10000).roundToInt()
        return "$uLat,$uLon->$tLat,$tLon"
    }
}
