package nith.daily.videoplayerapp

object MockData {

    const val playBackUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/adv_dv_atmos/main.m3u8"
    const val urlOne:String = "https://tse1.mm.bing.net/th/id/OIP.WZLM5HQm3DWGhtaBaHdnDAHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3"
    const val urlTwoLand = "https://tse4.mm.bing.net/th/id/OIP.Sctpj93dxXtCy1aV7vl5HAHaE0?r=0&rs=1&pid=ImgDetMain&o=7&rm=3"
    const val urlThreLand = "https://tse3.mm.bing.net/th/id/OIP.Fbek2si4Hcnl5_STnIuRQAAAAA?r=0&rs=1&pid=ImgDetMain&o=7&rm=3"
    const val urlOnePort = "https://tse1.mm.bing.net/th/id/OIP.4Qoki0xfOTjL3MtwBtXfBAHaJ2?r=0&rs=1&pid=ImgDetMain&o=7&rm=3"
    const val urlPortTwo = "https://tse3.mm.bing.net/th/id/OIP.111cU43oDKchRWP3hLjcUwAAAA?r=0&rs=1&pid=ImgDetMain&o=7&rm=3"
    const val urlPortThree = "https://tse1.mm.bing.net/th/id/OIP.G6CEKlj6KPWDKDLqd1dCawHaJG?r=0&rs=1&pid=ImgDetMain&o=7&rm=3"
    val homeJson = """
{
  "carousels": [
    {
      "railId": "hero_banners",
      "title": "Featured Spotlight",
      "layoutType": "HERO_BANNER",
      "items": [
        {
          "id": "vid_bbb",
          "title": "Big Buck Bunny (HLS Adaptive)",
          "subtitle": "Animation • 1080p HLS",
          "imageUrl": "$urlOne",
          "streamUrl": "$playBackUrl"
        },
        {
          "id": "vid_tos",
          "title": "Tears of Steel (HLS Multi-Bitrate)",
          "subtitle": "Sci-Fi • 360p to 1080p HLS",
          "imageUrl": "$urlTwoLand",
          "streamUrl": "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel.ism/.m3u8"
        },
        {
          "id": "vid_sintel",
          "title": "Sintel (MPEG-DASH Stream)",
          "subtitle": "Fantasy • Adaptive DASH (.mpd)",
          "imageUrl": "$urlThreLand",
          "streamUrl": "https://bitmovin-a.akamaihd.net/content/sintel/sintel.mpd"
        }
      ]
    },
    {
      "railId": "trending_portrait",
      "title": "Trending Movies (Portrait)",
      "layoutType": "PORTRAIT",
      "items": [
        {
          "id": "vid_elephants",
          "title": "Elephants Dream",
          "subtitle": "Sci‑Fi Short",
          "imageUrl": "$urlOnePort",
          "streamUrl": "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
        },
        {
          "id": "vid_blazes",
          "title": "For Bigger Blazes",
          "subtitle": "Action Promo",
          "imageUrl": "$urlPortTwo",
          "streamUrl": "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
        },
        {
          "id": "vid_lions",
          "title": "Lions Dream",
          "subtitle": "Sci‑Fi Short",
          "imageUrl": "$urlPortThree",
          "streamUrl": "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
        }
      ]
    },
    {
      "railId": "popular_landscape",
      "title": "Popular Multi-Audio Streams (Landscape)",
      "layoutType": "LANDSCAPE",
      "items": [
        {
          "id": "vid_bipbop",
          "title": "Apple Advanced HLS (Multi-Audio & Subtitles)",
          "subtitle": "Test Audio & Subtitle Track Selector",
          "imageUrl": "$urlOne",
          "streamUrl": "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9_variant.m3u8"
        },
        {
          "id": "vid_bipora",
          "title": "Orange Advanced HLS (Multi-Audio & Subtitles)",
          "subtitle": "Test Audio & Subtitle Track Selector",
          "imageUrl": "$urlTwoLand",
          "streamUrl": "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9_variant.m3u8"
        },
        {
          "id": "vid_bipwat",
          "title": "Water Advanced HLS (Multi-Audio & Subtitles)",
          "subtitle": "Test Audio & Subtitle Track Selector",
          "imageUrl": "$urlThreLand",
          "streamUrl": "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9_variant.m3u8"
        }
      ]
    }
  ]
}
""".trimIndent()
}