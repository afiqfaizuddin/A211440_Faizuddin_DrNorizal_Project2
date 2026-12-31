package com.example.a211440_faizuddin_drnorizal_project2

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EcoFindRepository(private val dao: EcoFindDao) {

    val userData: Flow<UserData> = dao.getUser().map { it ?: UserData() }
    val recycleLogs: Flow<List<RecycleLog>> = dao.getAllLogs()
    val reports: Flow<List<IssueReport>> = dao.getAllReports()

    suspend fun saveUser(user: UserData) = dao.saveUser(user)

    suspend fun addRecycleLog(log: RecycleLog) = dao.insert(log)

    suspend fun addReport(report: IssueReport) = dao.insert(report)

    suspend fun deleteReport(report: IssueReport) = dao.delete(report)

    val savedCentres: Flow<List<RecyclingCentre>> = dao.getSavedCentres()
    val visits: Flow<List<CentreVisit>> = dao.getVisits()

    suspend fun saveCentre(centre: RecyclingCentre) = dao.saveCentre(centre)

    suspend fun removeCentre(centre: RecyclingCentre) = dao.removeCentre(centre)

    suspend fun addVisit(visit: CentreVisit) = dao.insert(visit)
}
