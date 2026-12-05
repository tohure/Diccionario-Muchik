package dev.tohure.muchik_dictionary.feature.sync.data.remote

import dev.tohure.muchik_dictionary.BuildKonfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders

class SyncApiService(
    private val client: HttpClient,
) {
    private val baseUrl = "${BuildKonfig.SUPABASE_URL}/rest/v1/word_entry"
    private val apiKey = BuildKonfig.SUPABASE_KEY

    suspend fun fetchAll(): List<WordEntryDto> = fetchEntries()

    suspend fun fetchSince(updatedAt: String): List<WordEntryDto> =
        fetchEntries { parameter("updated_at", "gte.$updatedAt") }

    private suspend fun fetchEntries(filter: HttpRequestBuilder.() -> Unit = {}): List<WordEntryDto> =
        client
            .get(baseUrl) {
                header("apikey", apiKey)
                header(HttpHeaders.Authorization, "Bearer $apiKey")
                parameter("select", "*")
                filter()
                parameter("order", "updated_at.asc")
            }.body()
}
