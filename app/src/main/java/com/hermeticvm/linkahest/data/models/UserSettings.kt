package com.hermeticvm.linkahest.data.models

data class UserSettings(
    val selectedNitterInstance: String = DefaultInstances.NITTER_INSTANCES.first(),
    val customNitterInstance: String = "",
    val selectedInvidiousInstance: String = DefaultInstances.INVIDIOUS_INSTANCES.first(),
    val customInvidiousInstance: String = "",
    val selectedRedlibInstance: String = DefaultInstances.REDLIB_INSTANCES.first(),
    val customRedlibInstance: String = "",
    val selectedScribeInstance: String = DefaultInstances.SCRIBE_INSTANCES.first(),
    val customScribeInstance: String = "",
    val themeMode: String = ThemeModes.SYSTEM,
    val pureBlackDark: Boolean = false,
    val dynamicColor: Boolean = true,
    val historyEnabled: Boolean = false
)

object ThemeModes {
    const val SYSTEM = "system"
    const val LIGHT = "light"
    const val DARK = "dark"
}

const val CUSTOM_INSTANCE = "custom"

object DefaultInstances {
    // Sources: https://xnotme.com, https://status.d420.de
    val NITTER_INSTANCES = listOf(
        "xnotme.com",
        "shitter.thepixora.com",
        "nitter.mie.foundation",
        "xitter.cf",
        "nitter.tiekoetter.com",
        "nitter.click"
    )
    val NITTER_REDIRECTORS = setOf("xnotme.com", "xxcancel.com")
    // Source: https://api.invidious.io/instances.json
    val INVIDIOUS_INSTANCES = listOf(
        "invidious.tiekoetter.com",
        "invidious.nerdvpn.de",
        "inv.nadeko.net"
    )
    // Source: https://github.com/redlib-org/redlib-instances
    val REDLIB_INSTANCES = listOf(
        "red.artemislena.eu",
        "safereddit.com",
        "redlib.utilibre.org",
        "redlib.privadency.com",
        "redlib.hbubli.cc",
        "redlib.nadeko.net"
    )
    // Source: https://git.sr.ht/~edwardloveall/scribe/tree/main/item/docs/instances.md
    val SCRIBE_INSTANCES = listOf(
        "scribe.rawbit.ninja",
        "libmedium.batsense.net"
    )
}
