package com.example.a211440_faizuddin_drnorizal_project2

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_data")
data class UserData(
    val userName: String = "Eco Explorer",
    val userState: String = "",
    val totalRecycled: Int = 0,
    val totalVisits: Int = 0,
    val totalEarned: Double = 0.0,
    val darkMode: Boolean = false,
    @PrimaryKey val id: Int = 1
)

data class RecycleCategory(
    val name: String,
    val emoji: String,
    val ratePerItem: Double
)

@Entity(tableName = "recycle_logs")
data class RecycleLog(
    val summary: String,
    val items: Int,
    val earned: Double,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)

@Entity(tableName = "issue_reports")
data class IssueReport(
    val type: String,
    val location: String,
    val description: String,
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)

// A real centre from OpenStreetMap. Also the Room table for saved centres.
@Entity(tableName = "saved_centres")
data class RecyclingCentre(
    @PrimaryKey val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val type: String,
    val materials: String,
    val openingHours: String,
    val distanceMeters: Int
)

@Entity(tableName = "centre_visits")
data class CentreVisit(
    val centreName: String,
    val time: Long = System.currentTimeMillis(),
    @PrimaryKey(autoGenerate = true) val id: Int = 0
)

data class CommunityPost(
    val id: String = "",
    val kind: String,
    val title: String,
    val detail: String,
    val author: String,
    val state: String,
    val createdAt: Long = System.currentTimeMillis()
)

val recycleCategories = listOf(
    RecycleCategory("Plastic bottle", "🧴", 0.05),
    RecycleCategory("Paper / newspaper", "📰", 0.03),
    RecycleCategory("Aluminium can", "🥫", 0.10),
    RecycleCategory("Glass bottle", "🍾", 0.08)
)
