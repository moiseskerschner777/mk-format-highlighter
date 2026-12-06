package com.moiseskerschner.mkformat.help

object MkCapabilitiesGuide {

    private const val GUIDE_RESOURCE_PATH = "/help/mk-format-capabilities.html"

    fun html(): String {
        val resource = MkCapabilitiesGuide::class.java.getResourceAsStream(GUIDE_RESOURCE_PATH)
            ?: throw IllegalStateException("Capabilities guide not found at $GUIDE_RESOURCE_PATH")
        return resource.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

}
