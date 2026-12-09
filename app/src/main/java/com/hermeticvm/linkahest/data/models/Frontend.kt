package com.hermeticvm.linkahest.data.models

enum class Frontend(
    val route: String,
    val service: String,
    val frontendName: String,
    val instances: List<String>,
    val probePath: String,
    val customPlaceholder: String
) {
    YOUTUBE(
        route = "youtube",
        service = "YouTube",
        frontendName = "Invidious",
        instances = DefaultInstances.INVIDIOUS_INSTANCES,
        probePath = "/watch?v=dQw4w9WgXcQ",
        customPlaceholder = "invidious.example.com"
    ),
    TWITTER(
        route = "twitter",
        service = "X / Twitter",
        frontendName = "Nitter",
        instances = DefaultInstances.NITTER_INSTANCES,
        probePath = "/jack",
        customPlaceholder = "nitter.example.com"
    ),
    REDDIT(
        route = "reddit",
        service = "Reddit",
        frontendName = "Redlib",
        instances = DefaultInstances.REDLIB_INSTANCES,
        probePath = "/r/privacy",
        customPlaceholder = "redlib.example.com"
    ),
    MEDIUM(
        route = "medium",
        service = "Medium",
        frontendName = "Scribe",
        instances = DefaultInstances.SCRIBE_INSTANCES,
        probePath = "/@ftrain/big-data-small-effort-b62607a43a8c",
        customPlaceholder = "scribe.example.com"
    );

    fun selectedInstance(settings: UserSettings): String = when (this) {
        YOUTUBE -> settings.selectedInvidiousInstance
        TWITTER -> settings.selectedNitterInstance
        REDDIT -> settings.selectedRedlibInstance
        MEDIUM -> settings.selectedScribeInstance
    }

    fun customInstance(settings: UserSettings): String = when (this) {
        YOUTUBE -> settings.customInvidiousInstance
        TWITTER -> settings.customNitterInstance
        REDDIT -> settings.customRedlibInstance
        MEDIUM -> settings.customScribeInstance
    }

    fun effectiveInstance(settings: UserSettings): String {
        val selected = selectedInstance(settings)
        return if (selected == CUSTOM_INSTANCE) {
            customInstance(settings).ifBlank { instances.first() }
        } else {
            selected
        }
    }

    companion object {
        fun fromRoute(route: String?): Frontend? = entries.firstOrNull { it.route == route }

        fun forTransformationType(type: String): Frontend? = when (type) {
            TransformationOptions.YOUTUBE_INVIDIOUS.type -> YOUTUBE
            TransformationOptions.TWITTER_NITTER.type -> TWITTER
            TransformationOptions.REDDIT_REDLIB.type -> REDDIT
            TransformationOptions.MEDIUM_SCRIBE.type -> MEDIUM
            else -> null
        }
    }
}
