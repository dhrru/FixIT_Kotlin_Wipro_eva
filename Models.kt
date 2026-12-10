package com.fixit.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class Role { RESIDENT, STAFF, ADMIN }

enum class Priority(val label: String) {
    LOW("Low"), MEDIUM("Medium"), HIGH("High")
}

enum class Status(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

    /** The next step in the workflow (null when already resolved). */
    fun next(): Status? = when (this) {
        PENDING -> ACCEPTED
        ACCEPTED -> IN_PROGRESS
        IN_PROGRESS -> RESOLVED
        RESOLVED -> null
    }

    fun actionLabel(): String? = when (this) {
        PENDING -> "Accept Complaint"
        ACCEPTED -> "Start Work (In Progress)"
        IN_PROGRESS -> "Mark as Resolved"
        RESOLVED -> null
    }
}

enum class Department(
    val label: String,
    val emoji: String,
    private val keywords: List<String>
) {
    PLUMBING(
        "Water & Plumbing", "💧",
        listOf("water", "leak", "pipe", "tap", "drain", "plumb", "toilet", "flush",
            "sewage", "geyser", "bathroom", "overflow", "seepage", "tank")
    ),
    ELECTRICAL(
        "Electrical", "⚡",
        listOf("electric", "power", "light", "switch", "socket", "wire", "wiring", "fuse",
            "short circuit", "voltage", "mcb", "fan", "bulb", "generator", "inverter")
    ),
    LIFT(
        "Lift Maintenance", "🛗",
        listOf("lift", "elevator", "stuck in")
    ),
    HOUSEKEEPING(
        "Housekeeping", "🧹",
        listOf("garbage", "trash", "clean", "sweep", "dust", "dustbin", "waste",
            "mop", "dirty", "litter", "smell")
    ),
    SECURITY(
        "Security", "🛡️",
        listOf("security", "guard", "theft", "stolen", "stranger", "cctv", "gate",
            "intruder", "suspicious", "camera", "barrier", "unauthorized", "parking")
    ),
    GENERAL(
        "General Maintenance", "🔧", emptyList()
    );

    companion object {
        /** Keyword based automatic categorisation. Falls back to GENERAL. */
        fun detect(text: String): Department {
            val t = text.lowercase()
            val scored = Department.entries
                .filter { it != GENERAL }
                .map { d -> d to d.keywords.count { k -> t.contains(k) } }
                .filter { it.second > 0 }
            return scored.maxByOrNull { it.second }?.first ?: GENERAL
        }
    }
}

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val department: Department,
    val tower: String,
    val flat: String,
    val description: String,
    val priority: Priority,
    val status: Status = Status.PENDING,
    val residentName: String,
    val staffNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt
) {
    val code: String get() = codeFor(id)

    companion object {
        fun codeFor(id: Long): String = "FIX-" + id.toString().padStart(4, '0')
    }
}

/** One row per status change – used for the progress timeline / history. */
@Entity(tableName = "status_logs", indices = [Index("complaintId")])
data class StatusLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val complaintId: Long,
    val status: Status,
    val note: String,
    val timestamp: Long = System.currentTimeMillis()
)
