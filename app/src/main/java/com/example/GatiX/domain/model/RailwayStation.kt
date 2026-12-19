
package com.gatix.domain.model

data class RailwayStation(
    val name: String,
    val code: String,
    val city: String
) {
    val displayName: String
        get() = "$name ($code)"
}
