package nith.daily.videoplayerapp

object MockData {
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
          "imageUrl": "https://example.com/big_buck_bunny.jpg",
          "streamUrl": "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        },
        {
          "id": "vid_tos",
          "title": "Tears of Steel (HLS Multi-Bitrate)",
          "subtitle": "Sci-Fi • 360p to 1080p HLS",
          "imageUrl": "https://example.com/tears_of_steel.jpg",
          "streamUrl": "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel.ism/.m3u8"
        },
        {
          "id": "vid_sintel",
          "title": "Sintel (MPEG-DASH Stream)",
          "subtitle": "Fantasy • Adaptive DASH (.mpd)",
          "imageUrl": "https://example.com/sintel.jpg",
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
          "imageUrl": "https://example.com/elephants_dream.jpg",
          "streamUrl": "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
        },
        {
          "id": "vid_blazes",
          "title": "For Bigger Blazes",
          "subtitle": "Action Promo",
          "imageUrl": "https://example.com/for_bigger_blazes.jpg",
          "streamUrl": "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
        },
        {
          "id": "vid_lions",
          "title": "Lions Dream",
          "subtitle": "Sci‑Fi Short",
          "imageUrl": "https://example.com/elephants_dream.jpg",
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
          "imageUrl": "https://example.com/bipbop.jpg",
          "streamUrl": "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9_variant.m3u8"
        },
        {
          "id": "vid_bipora",
          "title": "Orange Advanced HLS (Multi-Audio & Subtitles)",
          "subtitle": "Test Audio & Subtitle Track Selector",
          "imageUrl": "https://example.com/bipbop.jpg",
          "streamUrl": "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9_variant.m3u8"
        },
        {
          "id": "vid_bipwat",
          "title": "Water Advanced HLS (Multi-Audio & Subtitles)",
          "subtitle": "Test Audio & Subtitle Track Selector",
          "imageUrl": "https://example.com/bipbop.jpg",
          "streamUrl": "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9_variant.m3u8"
        }
      ]
    }
  ]
}
""".trimIndent()
}