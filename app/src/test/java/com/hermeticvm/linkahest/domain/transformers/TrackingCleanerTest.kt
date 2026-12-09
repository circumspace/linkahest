package com.hermeticvm.linkahest.domain.transformers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TrackingCleanerTest {
    @Test
    fun removesCommonTrackingParameters() {
        val url = "https://example.com/article?utm_source=newsletter&id=42&fbclid=abc"

        assertEquals(
            "https://example.com/article?id=42",
            TrackingCleaner.cleanUrl(url)
        )
    }

    @Test
    fun detectsTrackingParameters() {
        assertTrue(TrackingCleaner.hasTrackingParameters("https://example.com/?gclid=abc"))
        assertFalse(TrackingCleaner.hasTrackingParameters("https://example.com/?id=abc"))
    }

    @Test
    fun extractsAndCleansCloakedUrls() {
        val url = "https://redirect.example.com/out/https://example.com/page?utm_medium=social&id=7"

        assertEquals(
            "https://example.com/page?id=7",
            TrackingCleaner.cleanUrl(url)
        )
    }

    @Test
    fun removesRedditShareTrackingAndAnyUtmKey() {
        val url = "https://www.reddit.com/r/privacy/comments/1yfxmxh/thread/" +
            "?utm_source=share&utm_medium=android_app&utm_name=androidcss&utm_term=1&share_id=XYZ&context=3"

        assertEquals(
            "https://www.reddit.com/r/privacy/comments/1yfxmxh/thread/?context=3",
            TrackingCleaner.cleanUrl(url)
        )
    }

    @Test
    fun rewritesSubstackShareLinksToThePublicationAndDropsTheSharer() {
        assertEquals(
            "https://garymarcus.substack.com/p/could-the-huang-trump-affair-turn",
            TrackingCleaner.cleanUrl(
                "https://open.substack.com/pub/garymarcus/p/could-the-huang-trump-affair-turn" +
                    "?r=2abcd&utm_campaign=post&utm_medium=web&showWelcomeOnShare=true"
            )
        )
    }

    @Test
    fun rewritesSubstackEmailAppLinksToThePost() {
        assertEquals(
            "https://substack.com/home/post/p-228363362",
            TrackingCleaner.cleanUrl(
                "https://substack.com/app-link/post?publication_id=888615&post_id=228363362" +
                    "&utm_source=post-email-title&utm_campaign=email-post-title&isFreemail=true&r=abc&token=secret"
            )
        )
    }

    @Test
    fun keepsFunctionalSubstackParameters() {
        assertEquals(
            "https://garymarcus.substack.com/p/post?comments=true&commentId=42",
            TrackingCleaner.cleanUrl(
                "https://garymarcus.substack.com/p/post?r=2abcd&triedRedirect=true&comments=true&commentId=42"
            )
        )
    }

    @Test
    fun cleansSubstackParametersOnCustomDomainsOnlyWithSubstackMarkers() {
        assertEquals(
            "https://www.astralcodexten.com/p/post",
            TrackingCleaner.cleanUrl("https://www.astralcodexten.com/p/post?r=2abcd&triedRedirect=true")
        )
        assertEquals(
            "https://example.com/search?r=42",
            TrackingCleaner.cleanUrl("https://example.com/search?r=42")
        )
    }

    @Test
    fun keepsYouTubeTimestampsButStripsXShareParameters() {
        assertEquals(
            "https://youtu.be/dQw4w9WgXcQ?t=42",
            TrackingCleaner.cleanUrl("https://youtu.be/dQw4w9WgXcQ?t=42&si=abc")
        )
        assertEquals(
            "https://x.com/jack/status/20",
            TrackingCleaner.cleanUrl("https://x.com/jack/status/20?s=46&t=abc")
        )
    }

    @Test
    fun stripsInstagramAndTikTokShareParameters() {
        assertEquals(
            "https://www.instagram.com/reel/abc/?img_index=2",
            TrackingCleaner.cleanUrl("https://www.instagram.com/reel/abc/?igsh=MWx0&img_index=2")
        )
        assertEquals(
            "https://www.tiktok.com/@user/video/123",
            TrackingCleaner.cleanUrl(
                "https://www.tiktok.com/@user/video/123?_t=8abc&_r=1&is_from_webapp=1&sender_device=pc"
            )
        )
    }
}
