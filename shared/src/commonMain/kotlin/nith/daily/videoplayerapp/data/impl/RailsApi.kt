package nith.daily.videoplayerapp.data.impl

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class RailsApi(private val client: HttpClient) {
    suspend fun getHomeData(): String {
        val url = "https://raw.githubusercontent.com/nitheeshg-dev/video-player-mock-api/main/railsList.json"
        return client.get(
            url
        ).body()
    }
}