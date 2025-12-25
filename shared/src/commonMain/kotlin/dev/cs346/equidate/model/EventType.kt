package dev.cs346.equidate.model

import kotlinx.serialization.Serializable

@Serializable
enum class EventType(val title: String) {
    Company("Company"),
    Personal("Personal"),
}
