package io.debugdeck.ui.network.detail.util

import io.debugdeck.R

/** A selectable slice of a transaction that the share bottom sheet lets the user include or omit. */
internal enum class ShareSection(val labelRes: Int) {
    URL(R.string.debugdeck_share_section_url),
    STATUS(R.string.debugdeck_share_section_status),
    REQUEST_HEADERS(R.string.debugdeck_section_request_headers),
    REQUEST_BODY(R.string.debugdeck_section_request_body),
    RESPONSE_HEADERS(R.string.debugdeck_section_response_headers),
    RESPONSE_BODY(R.string.debugdeck_section_response_body),
    CURL(R.string.debugdeck_share_section_curl),
}
