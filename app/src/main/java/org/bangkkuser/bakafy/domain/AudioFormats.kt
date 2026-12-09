package org.bangkkuser.bakafy.domain

import org.bangkkuser.bakafy.data.local.TrackEntity

object AudioFormats {

    private val losslessMimeTypes = setOf(
        "audio/flac",
        "audio/x-flac",
        "audio/wav",
        "audio/x-wav",
        "audio/vnd.wave",
        "audio/wave",
        "audio/alac",
        "audio/x-alac",
        "audio/aiff",
        "audio/x-aiff",
        "audio/ape",
        "audio/x-ape",
        "audio/dsd",
        "audio/x-dsd",
        "audio/x-dsf",
        "audio/x-dff",
    )

    private val codecLabels = mapOf(
        "audio/flac" to "FLAC",
        "audio/x-flac" to "FLAC",
        "audio/wav" to "WAV",
        "audio/x-wav" to "WAV",
        "audio/vnd.wave" to "WAV",
        "audio/wave" to "WAV",
        "audio/alac" to "ALAC",
        "audio/x-alac" to "ALAC",
        "audio/aiff" to "AIFF",
        "audio/x-aiff" to "AIFF",
        "audio/ape" to "APE",
        "audio/x-ape" to "APE",
        "audio/mpeg" to "MP3",
        "audio/mp4a-latm" to "AAC",
        "audio/ogg" to "Ogg",
        "audio/opus" to "Opus",
        "audio/vorbis" to "Vorbis",
    )

    private val losslessCodecPrefixes = setOf(
        "flac",
        "alac",
        "pcm",
        "dsd",
    )

    private val codecStringLabels = mapOf(
        "flac" to "FLAC",
        "alac" to "ALAC",
        "opus" to "Opus",
        "vorbis" to "Vorbis",
        "mp3" to "MP3",
        "mp4a" to "AAC",
        "aac" to "AAC",
    )

    fun isLossless(mimeType: String?, codecs: String? = null): Boolean {
        if (normalized(mimeType) in losslessMimeTypes) return true
        val codec = codecs?.trim()?.lowercase()?.takeUnless { it.isEmpty() } ?: return false
        return losslessCodecPrefixes.any { codec == it || codec.startsWith("$it.") || codec.startsWith("${it}_") }
    }

    fun codecLabel(mimeType: String?, codecs: String? = null): String? {
        val normalizedMime = normalized(mimeType)
        val normalizedCodecs = codecs?.trim()?.takeUnless { it.isEmpty() }
        val codecLabel = normalizedCodecs?.lowercase()?.let { codec ->
            codecStringLabels[codec]
                ?: codecStringLabels.entries
                    .firstOrNull { (key, _) ->
                        codec.startsWith("$key.") || codec.startsWith("${key}_")
                    }
                    ?.value
        }
        return normalizedMime?.let { codecLabels[it] }
            ?: codecLabel
            ?: normalizedCodecs
            ?: normalizedMime?.substringAfter('/')?.uppercase()?.takeUnless { it.isEmpty() }
    }

    private fun normalized(mimeType: String?): String? =
        mimeType
            ?.substringBefore(';')
            ?.trim()
            ?.lowercase()
            ?.takeUnless { it.isEmpty() }
}

val TrackEntity.isLossless: Boolean
    get() = AudioFormats.isLossless(mimeType)
