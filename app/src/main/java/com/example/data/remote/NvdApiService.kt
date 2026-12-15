package com.example.data.remote

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

interface NvdApiService {
    @GET("rest/json/cves/2.0")
    suspend fun getCveById(
        @Query("cveId") cveId: String
    ): NvdCveResponse

    @GET("rest/json/cves/2.0")
    suspend fun searchByKeyword(
        @Query("keywordSearch") keyword: String,
        @Query("resultsPerPage") resultsPerPage: Int = 12
    ): NvdCveResponse
}

data class NvdCveResponse(
    @Json(name = "resultsPerPage") val resultsPerPage: Int = 0,
    @Json(name = "totalResults") val totalResults: Int = 0,
    @Json(name = "vulnerabilities") val vulnerabilities: List<NvdVulnerabilityWrapper> = emptyList()
)

data class NvdVulnerabilityWrapper(
    @Json(name = "cve") val cve: NvdCveItem? = null
)

data class NvdCveItem(
    @Json(name = "id") val id: String = "",
    @Json(name = "published") val published: String? = null,
    @Json(name = "lastModified") val lastModified: String? = null,
    @Json(name = "vulnStatus") val vulnStatus: String? = null,
    @Json(name = "descriptions") val descriptions: List<NvdDescription> = emptyList(),
    @Json(name = "metrics") val metrics: NvdMetrics? = null,
    @Json(name = "weaknesses") val weaknesses: List<NvdWeakness> = emptyList(),
    @Json(name = "configurations") val configurations: List<NvdConfiguration> = emptyList(),
    @Json(name = "references") val references: List<NvdReference> = emptyList()
)

data class NvdDescription(
    @Json(name = "lang") val lang: String = "",
    @Json(name = "value") val value: String = ""
)

data class NvdMetrics(
    @Json(name = "cvssMetricV40") val cvssMetricV40: List<NvdCvssMetric>? = null,
    @Json(name = "cvssMetricV31") val cvssMetricV31: List<NvdCvssMetric>? = null,
    @Json(name = "cvssMetricV30") val cvssMetricV30: List<NvdCvssMetric>? = null,
    @Json(name = "cvssMetricV2") val cvssMetricV2: List<NvdCvssMetricV2>? = null
)

data class NvdCvssMetric(
    @Json(name = "type") val type: String? = null,
    @Json(name = "cvssData") val cvssData: NvdCvssData? = null
)

data class NvdCvssMetricV2(
    @Json(name = "baseSeverity") val baseSeverity: String? = null,
    @Json(name = "cvssData") val cvssData: NvdCvssData? = null
)

data class NvdCvssData(
    @Json(name = "version") val version: String? = null,
    @Json(name = "vectorString") val vectorString: String? = null,
    @Json(name = "baseScore") val baseScore: Double? = null,
    @Json(name = "baseSeverity") val baseSeverity: String? = null
)

data class NvdWeakness(
    @Json(name = "description") val description: List<NvdDescription> = emptyList()
)

data class NvdConfiguration(
    @Json(name = "nodes") val nodes: List<NvdNode> = emptyList()
)

data class NvdNode(
    @Json(name = "cpeMatch") val cpeMatch: List<NvdCpeMatch> = emptyList()
)

data class NvdCpeMatch(
    @Json(name = "vulnerable") val vulnerable: Boolean = true,
    @Json(name = "criteria") val criteria: String = "",
    @Json(name = "versionStartIncluding") val versionStartIncluding: String? = null,
    @Json(name = "versionEndExcluding") val versionEndExcluding: String? = null,
    @Json(name = "versionEndIncluding") val versionEndIncluding: String? = null
)

data class NvdReference(
    @Json(name = "url") val url: String = "",
    @Json(name = "source") val source: String? = null,
    @Json(name = "tags") val tags: List<String> = emptyList()
)
