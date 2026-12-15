package com.example.data.remote

import com.squareup.moshi.Json
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface OsvApiService {
    @GET("v1/vulns/{id}")
    suspend fun getVulnerabilityById(@Path("id") id: String): OsvVulnerability

    @POST("v1/query")
    suspend fun queryPackage(@Body request: OsvQueryRequest): OsvQueryResponse
}

data class OsvQueryRequest(
    @Json(name = "package") val pkg: OsvPackageRef,
    @Json(name = "version") val version: String? = null
)

data class OsvPackageRef(
    @Json(name = "name") val name: String,
    @Json(name = "ecosystem") val ecosystem: String
)

data class OsvQueryResponse(
    @Json(name = "vulns") val vulns: List<OsvVulnerability> = emptyList()
)

data class OsvVulnerability(
    @Json(name = "id") val id: String = "",
    @Json(name = "summary") val summary: String? = null,
    @Json(name = "details") val details: String? = null,
    @Json(name = "aliases") val aliases: List<String> = emptyList(),
    @Json(name = "published") val published: String? = null,
    @Json(name = "modified") val modified: String? = null,
    @Json(name = "affected") val affected: List<OsvAffected> = emptyList(),
    @Json(name = "references") val references: List<OsvReference> = emptyList(),
    @Json(name = "severity") val severity: List<OsvSeverity> = emptyList()
)

data class OsvAffected(
    @Json(name = "package") val pkg: OsvPackageInfo? = null,
    @Json(name = "ranges") val ranges: List<OsvRange> = emptyList(),
    @Json(name = "versions") val versions: List<String> = emptyList()
)

data class OsvPackageInfo(
    @Json(name = "ecosystem") val ecosystem: String = "",
    @Json(name = "name") val name: String = ""
)

data class OsvRange(
    @Json(name = "type") val type: String = "",
    @Json(name = "events") val events: List<OsvEvent> = emptyList()
)

data class OsvEvent(
    @Json(name = "introduced") val introduced: String? = null,
    @Json(name = "fixed") val fixed: String? = null,
    @Json(name = "last_affected") val lastAffected: String? = null
)

data class OsvReference(
    @Json(name = "type") val type: String? = null,
    @Json(name = "url") val url: String = ""
)

data class OsvSeverity(
    @Json(name = "type") val type: String? = null,
    @Json(name = "score") val score: String? = null
)
