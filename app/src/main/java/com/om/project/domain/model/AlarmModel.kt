package com.om.project.domain.model

/**
 * Domain model representing an alarm.
 * This is a pure Kotlin class with no Android dependencies.
 */
data class AlarmModel(
    val id: Int = 0,
    val timeInMillis: Long,       // Epoch milliseconds for alarm trigger time
    val subject: String,           // e.g., "Maths", "Physics"
    val category: AlarmCategory,   // Study, Lunch, Break, Custom
    val isEnabled: Boolean = true
)

/**
 * Sealed class representing the four alarm categories.
 */
sealed class AlarmCategory(val displayName: String, val key: String) {

    object Wakeup : AlarmCategory("Wakeup", "WAKEUP")
    object Study  : AlarmCategory("Study", "STUDY")
    object Lunch  : AlarmCategory("Lunch", "LUNCH")
    object Break  : AlarmCategory("Break", "BREAK")
    object Custom : AlarmCategory("Custom", "CUSTOM")

    companion object {
        /** Convert a stored key string back to an [AlarmCategory] instance. */
        fun fromKey(key: String): AlarmCategory = when (key.uppercase()) {
            "WAKEUP" -> Wakeup
            "STUDY"  -> Study
            "LUNCH"  -> Lunch
            "BREAK"  -> Break
            else     -> Custom
        }

        /** All categories, useful for UI dropdowns. */
        fun all(): List<AlarmCategory> = listOf(Wakeup, Study, Lunch, Break, Custom)
    }
}
