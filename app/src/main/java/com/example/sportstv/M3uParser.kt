package com.example.sportstv

data class Channel(val name: String, val url: String)

object M3uParser {
    fun parse(text: String): List<Channel> {
        val out = mutableListOf<Channel>()
        var name: String? = null
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("#EXTINF")) {
                name = line.substringAfterLast(",", "").trim().ifEmpty { "Channel" }
            } else if (!line.startsWith("#") && name != null) {
                out.add(Channel(name, line)); name = null
            }
        }
        return out
    }
}
