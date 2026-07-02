package io.debugdeck.ui.preferences.detail.components

import androidx.compose.runtime.Composable
import io.debugdeck.preferences.model.PreferenceEntry
import io.debugdeck.preferences.model.PreferenceValue
import io.debugdeck.ui.components.KeyValueCard

/** Single preference key/value chip, with a trailing badge showing the value's runtime type. */
@Composable
internal fun PreferenceEntryRow(entry: PreferenceEntry) {
    KeyValueCard(
        label = entry.key,
        value = entry.value.displayValue,
        badge = entry.value.typeLabel(),
    )
}

private fun PreferenceValue.typeLabel(): String = when (this) {
    is PreferenceValue.StringValue -> "STRING"
    is PreferenceValue.BooleanValue -> "BOOL"
    is PreferenceValue.IntValue -> "INT"
    is PreferenceValue.LongValue -> "LONG"
    is PreferenceValue.FloatValue -> "FLOAT"
    is PreferenceValue.StringSetValue -> "SET"
}
