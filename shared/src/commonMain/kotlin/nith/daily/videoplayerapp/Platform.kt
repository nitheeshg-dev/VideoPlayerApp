package nith.daily.videoplayerapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform