package com.example.a211440_faizuddin_drnorizal_project2

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface EcoFindDao {

    @Query("SELECT * FROM user_data WHERE id = 1")
    fun getUser(): Flow<UserData?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUser(user: UserData)

    @Insert
    suspend fun insert(log: RecycleLog)

    @Query("SELECT * FROM recycle_logs ORDER BY id DESC")
    fun getAllLogs(): Flow<List<RecycleLog>>

    @Insert
    suspend fun insert(report: IssueReport)

    @Query("SELECT * FROM issue_reports ORDER BY id DESC")
    fun getAllReports(): Flow<List<IssueReport>>

    @Delete
    suspend fun delete(report: IssueReport)

    @Query("SELECT * FROM saved_centres ORDER BY name")
    fun getSavedCentres(): Flow<List<RecyclingCentre>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCentre(centre: RecyclingCentre)

    @Delete
    suspend fun removeCentre(centre: RecyclingCentre)

    @Insert
    suspend fun insert(visit: CentreVisit)

    @Query("SELECT * FROM centre_visits ORDER BY time DESC")
    fun getVisits(): Flow<List<CentreVisit>>
}
