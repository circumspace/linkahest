package com.hermeticvm.linkahest.domain.transformers

import android.net.Uri
import java.net.URLDecoder
import java.net.URLEncoder

object TrackingCleaner {
    
    private val TRACKING_PARAMS = setOf(
        // Google Analytics
        "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
        "gclid", "gclsrc",
        
        // Facebook
        "fbclid", "fb_source", "fb_ref",
        
        // YouTube
        "feature", "si", "pp", "ref", "ref_",
        
        // X/Twitter
        "ref_src", "ref_url",

        // Reddit
        "share_id", "rdt", "correlation_id", "ref_campaign", "ref_source",
        "_branch_match_id", "_branch_referrer", "\$deep_link",
        
        // Microsoft
        "msclkid", "ocid",
        
        // Instagram
        "igshid", "igsh",
        
        // LinkedIn
        "li_fat_id",
        
        // Vero
        "vero_id", "vero_conv",
        
        // HubSpot
        "mkt_tok", "hs_email_id", "hsenc", "_hsenc", "hsmi", "hsCtaTracking",
        
        // Mailchimp
        "mc_cid", "mc_eid",
        
        // Generic tracking
        "ek", "sc", "source", "ef_id", "ev", "trk", "cmp", "ch", "rid", "jid",
        "partner", "aff", "ref", "subid", "clickid", "campaign_id",
        "ad_id", "creative", "keyword", "placement", "position",
        "device", "matchtype", "network", "target", "adgroupid"
    )
    
    private val X_HOSTS = setOf("x.com", "twitter.com", "mobile.x.com", "mobile.twitter.com")
    private val X_PARAMS = setOf("t", "s")

    private val TIKTOK_PARAMS = setOf(
        "_t", "_r", "is_from_webapp", "is_copy_url", "sender_device", "sender_web_id",
        "share_app_id", "share_link_id", "share_item_id", "sec_user_id", "u_code", "tt_from"
    )

    private val SUBSTACK_PARAMS = setOf(
        "r", "triedredirect", "showwelcomeonshare", "publication_id", "post_id",
        "isfreemail", "_src_ref", "action", "token", "j"
    )
    private val SUBSTACK_MARKERS = setOf("triedredirect", "showwelcomeonshare")
    private val SUBSTACK_POST_PATH = Regex("""^/pub/([^/]+)/p/([^/]+)/?$""")

    private val CLOAKED_PATH_PATTERNS = listOf(
        Regex("""/(?:l|r|go|out|track|clk)/(https?://.+)$"""),
        Regex("""/(?:redirect|redir)/(https?://.+)$"""),
        Regex("""/(?:click|link)/(https?://.+)$""")
    )
    
    fun cleanUrl(url: String): String {
        if (url.isBlank()) return url
        
        try {
            var cleanedUrl = url
            
            // Step 1: Resolve redirects (simplified - we'll handle this in the transformer)
            cleanedUrl = resolveRedirects(cleanedUrl)
            
            // Step 2: Parse and clean the URL
            val uri = canonicalize(Uri.parse(cleanedUrl))
            
            // Step 3: Clean query parameters
            val cleanQuery = cleanQueryParameters(uri.host?.lowercase(), uri.query)
            
            // Step 4: Clean fragment
            val cleanFragment = cleanFragment(uri.fragment)
            
            // Step 5: Handle cloaked URLs
            val finalUrl = handleCloakedUrls(uri, cleanQuery, cleanFragment)
            
            return finalUrl
        } catch (e: Exception) {
            // If parsing fails, return original URL
            return url
        }
    }
    
    private fun resolveRedirects(url: String): String {
        // For now, return the URL as-is. In a real implementation, 
        // this would use HTTP requests to follow redirects
        return url
    }
    
    private fun canonicalize(uri: Uri): Uri {
        val host = uri.host?.lowercase() ?: return uri
        val path = uri.path.orEmpty()
        if (host == "open.substack.com") {
            val match = SUBSTACK_POST_PATH.find(path) ?: return uri
            val (publication, post) = match.destructured
            return uri.buildUpon()
                .scheme("https")
                .encodedAuthority("$publication.substack.com")
                .path("/p/$post")
                .build()
        }
        if (isSubstackHost(host) && path.trimEnd('/') == "/app-link/post") {
            val postId = uri.getQueryParameter("post_id")?.takeIf { it.all(Char::isDigit) } ?: return uri
            return uri.buildUpon()
                .scheme("https")
                .encodedAuthority("substack.com")
                .path("/home/post/p-$postId")
                .build()
        }
        return uri
    }

    private fun isSubstackHost(host: String): Boolean =
        host == "substack.com" || host.endsWith(".substack.com")

    private fun isTikTokHost(host: String): Boolean =
        host == "tiktok.com" || host.endsWith(".tiktok.com")

    private fun hostTrackingParameters(host: String?, keys: Set<String>): Set<String> {
        if (host == null) return emptySet()
        return when {
            host in X_HOSTS || host.removePrefix("www.") in X_HOSTS -> X_PARAMS
            isTikTokHost(host) -> TIKTOK_PARAMS
            isSubstackHost(host) -> SUBSTACK_PARAMS
            keys.any { it in SUBSTACK_MARKERS } -> SUBSTACK_MARKERS + "r"
            else -> emptySet()
        }
    }

    private fun cleanQueryParameters(host: String?, query: String?): String? {
        if (query.isNullOrBlank()) return query
        
        val params = query.split('&')
            .mapNotNull { param ->
                val parts = param.split('=', limit = 2)
                if (parts.size == 2) {
                    val key = URLDecoder.decode(parts[0], "UTF-8")
                    val value = URLDecoder.decode(parts[1], "UTF-8")
                    key to value
                } else {
                    null
                }
            }
        val hostParams = hostTrackingParameters(host, params.map { it.first.lowercase() }.toSet())
        val kept = params
            .filterNot { (key, _) -> isTrackingParameter(key) || key.lowercase() in hostParams }
        
        if (kept.isEmpty()) return null

        return kept.joinToString("&") { (key, value) ->
            "${URLEncoder.encode(key, "UTF-8")}=${URLEncoder.encode(value, "UTF-8")}"
        }
    }
    
    private fun isTrackingParameter(key: String): Boolean {
        val normalized = key.lowercase()
        return normalized in TRACKING_PARAMS || normalized.startsWith("utm_")
    }

    private fun cleanFragment(fragment: String?): String? {
        if (fragment.isNullOrBlank()) return fragment
        
        // Check if fragment contains tracking parameters
        val hasTracking = TRACKING_PARAMS.any { param ->
            fragment.contains("$param=", ignoreCase = true) ||
            fragment.contains("?$param=", ignoreCase = true)
        }
        
        return if (hasTracking) null else fragment
    }
    
    private fun handleCloakedUrls(uri: Uri, cleanQuery: String?, cleanFragment: String?): String {
        val urlString = uri.toString()
        
        for (pattern in CLOAKED_PATH_PATTERNS) {
            val match = pattern.find(urlString)
            if (match != null) {
                val actualUrl = URLDecoder.decode(match.groupValues[1], "UTF-8")
                return cleanUrl(actualUrl)
            }
        }
        
        // Rebuild the cleaned URL
        val builder = Uri.Builder()
            .scheme(uri.scheme)
            .encodedAuthority(uri.encodedAuthority)
            .encodedPath(uri.encodedPath)
        
        if (!cleanQuery.isNullOrBlank()) {
            builder.encodedQuery(cleanQuery)
        }
        
        if (!cleanFragment.isNullOrBlank()) {
            builder.encodedFragment(cleanFragment)
        }
        
        return builder.build().toString()
    }
    
    fun getCleanedUrlOption(url: String): String {
        val cleaned = cleanUrl(url)
        return if (cleaned != url) cleaned else url
    }
    
    fun hasTrackingParameters(url: String): Boolean {
        return cleanUrl(url) != url
    }
}
