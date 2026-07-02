package io.debugdeck.preferences.model

/** A single key/value pair read from a SharedPreferences file. */
internal data class PreferenceEntry(
    val key: String,
    val value: PreferenceValue,
)
