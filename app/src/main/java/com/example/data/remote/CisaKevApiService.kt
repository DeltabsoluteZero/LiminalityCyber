package com.example.data.remote

import com.squareup.moshi.Json
import retrofit2.http.GET

interface CisaKevApiService {
    @GET("sites/default/files/feeds/known_exploited_vulnerabilities.json")
    suspend fun getKevCatalog(): CisaKevResponse
}

data class CisaKevResponse(
    @Json(name = "catalogVersion") val catalogVersion: String = "",
    @Json(name = "dateReleased") val dateReleased: String = "",
    @Json(name = "count") val count: Int = 0,
    @Json(name = "vulnerabilities") val vulnerabilities: List<CisaKevItem> = emptyList()
)

data class CisaKevItem(
    @Json(name = "cveID") val cveID: String = "",
    @Json(name = "vendorProject") val vendorProject: String = "",
    @Json(name = "product") val product: String = "",
    @Json(name = "vulnerabilityName") val vulnerabilityName: String = "",
    @Json(name = "dateAdded") val dateAdded: String = "",
    @Json(name = "shortDescription") val shortDescription: String = "",
    @Json(name = "requiredAction") val requiredAction: String = "",
    @Json(name = "dueDate") val dueDate: String = "",
    @Json(name = "knownRansomwareCampaignUse") val knownRansomwareCampaignUse: String = "Unknown",
    @Json(name = "notes") val notes: String? = null,
    @Json(name = "cwes") val cwes: List<String> = emptyList()
)
