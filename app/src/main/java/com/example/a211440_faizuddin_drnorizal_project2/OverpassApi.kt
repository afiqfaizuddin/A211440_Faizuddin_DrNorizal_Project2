package com.example.a211440_faizuddin_drnorizal_project2

import android.location.Location
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Url
import java.io.IOException
import java.util.concurrent.TimeUnit

// Overpass API: searches live OpenStreetMap data. https://wiki.openstreetmap.org/wiki/Overpass_API

data class OverpassResponse(
    val elements: List<OsmElement>?,
    val remark: String?
)

data class OsmElement(
    val type: String,
    val id: Long,
    val lat: Double?,
    val lon: Double?,
    val center: OsmCenter?,
    val tags: Map<String, String>?
)

data class OsmCenter(val lat: Double, val lon: Double)

interface OverpassApi {
    @FormUrlEncoded
    @POST
    suspend fun search(@Url url: String, @Field("data") query: String): OverpassResponse
}

object OverpassClient {

    private const val USER_AGENT = "EcoFind/2.0 (a211440@siswa.ukm.edu.my)"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .build()
            )
        }
        .build()

    val api: OverpassApi = Retrofit.Builder()
        .baseUrl("https://overpass-api.de/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OverpassApi::class.java)
}

// Free public servers. If the first one is busy or unreachable, the next one is tried.
private val servers = listOf(
    "https://overpass-api.de/api/interpreter",
    "https://overpass.private.coffee/api/interpreter"
)

suspend fun searchOverpass(query: String): OverpassResponse {
    var lastError: Exception = IOException("No server answered")
    for (server in servers) {
        try {
            val response = OverpassClient.api.search(server, query)
            if (response.remark == null || !response.elements.isNullOrEmpty()) return response
            lastError = IOException(response.remark)
        } catch (e: HttpException) {
            lastError = e
        } catch (e: IOException) {
            lastError = e
        }
    }
    throw lastError
}

fun recyclingQuery(latitude: Double, longitude: Double, radiusKm: Int): String =
    "[out:json][timeout:25];" +
            "nwr[\"amenity\"=\"recycling\"](around:${radiusKm * 1000},$latitude,$longitude);" +
            "out center tags;"

private val materialTags = mapOf(
    "Plastic bottle" to listOf("plastic", "plastic_bottles"),
    "Paper / newspaper" to listOf("paper", "newspaper", "cardboard"),
    "Aluminium can" to listOf("cans", "aluminium", "scrap_metal"),
    "Glass bottle" to listOf("glass", "glass_bottles")
)

fun OsmElement.toCentre(userLatitude: Double, userLongitude: Double): RecyclingCentre? {
    val latitude = lat ?: center?.lat ?: return null
    val longitude = lon ?: center?.lon ?: return null
    val info = tags.orEmpty()
    if (info["access"] == "private") return null

    val result = FloatArray(1)
    Location.distanceBetween(userLatitude, userLongitude, latitude, longitude, result)

    val isCentre = info["recycling_type"] == "centre"
    return RecyclingCentre(
        id = "$type/$id",
        name = info["name"] ?: info["operator"]
        ?: if (isCentre) "Recycling centre" else "Recycling bin",
        latitude = latitude,
        longitude = longitude,
        type = if (isCentre) "Recycling centre" else "Drop-off point",
        materials = materialTags
            .filter { (_, keys) -> keys.any { info["recycling:$it"] == "yes" } }
            .keys.joinToString(", "),
        openingHours = info["opening_hours"].orEmpty(),
        distanceMeters = result[0].toInt()
    )
}

fun formatDistance(meters: Int): String =
    if (meters < 1000) "$meters m" else "%.1f km".format(meters / 1000.0)
