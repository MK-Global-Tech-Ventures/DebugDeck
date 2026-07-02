package io.debugdeck.preferences.model

/** A typed SharedPreferences value - mirrors the exact set of types the platform API supports. */
internal sealed interface PreferenceValue {
    val displayValue: String

    data class StringValue(val value: String) : PreferenceValue {
        override val displayValue: String get() = value
    }

    data class BooleanValue(val value: Boolean) : PreferenceValue {
        override val displayValue: String get() = value.toString()
    }

    data class IntValue(val value: Int) : PreferenceValue {
        override val displayValue: String get() = value.toString()
    }

    data class LongValue(val value: Long) : PreferenceValue {
        override val displayValue: String get() = value.toString()
    }

    data class FloatValue(val value: Float) : PreferenceValue {
        override val displayValue: String get() = value.toString()
    }

    data class StringSetValue(val value: Set<String>) : PreferenceValue {
        override val displayValue: String get() = value.joinToString(prefix = "[", postfix = "]")
    }
}

@Suppress("UNCHECKED_CAST")
internal fun Any?.toPreferenceValue(): PreferenceValue = when (this) {
    is String -> PreferenceValue.StringValue(this)
    is Boolean -> PreferenceValue.BooleanValue(this)
    is Int -> PreferenceValue.IntValue(this)
    is Long -> PreferenceValue.LongValue(this)
    is Float -> PreferenceValue.FloatValue(this)
    is Set<*> -> PreferenceValue.StringSetValue((this as Set<String>).toSet())
    else -> PreferenceValue.StringValue(this?.toString().orEmpty())
}
