package com.example.acadease.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class TimeTableRepository(private val firestore: FirebaseFirestore) {
    suspend fun setTimeTableElement(timeTableId: String, timeTableEntry: TimetableEntry): ResultClass<Unit> = try {
        firestore
            .collection("timetable")
            .document(timeTableId)
            .collection("parameters")
            .document("${timeTableEntry.day}${timeTableEntry.idx}")
            .set(timeTableEntry, SetOptions.merge())
            .await()
        ResultClass.Success(Unit)
    } catch(e: Exception) {
        ResultClass.Error(e)
    }

    /*
    suspend fun getTimeTableElement(timeTableId: String, day: String, idx: String): ResultClass<Faculty> = try {
        val snapshot = firestore
            .collection("timetable")
            .document(timeTableId)
            .collection("Days")
            .document("$day$idx")
            .get()
            .await()

        val timetableEntry = snapshot.toObject(TimetableEntry::class.java)
        if (timetableEntry != null) {
            ResultClass.Success(timetableEntry.faculty)
        } else {
            ResultClass.Error(Exception("No data found!"))
        }
    } catch(e: Exception) {
        ResultClass.Error(e)
    }
     */

    suspend fun getFullTimeTable(timeTableId: String): ResultClass<Map<String, TimetableEntry>> = try {
        val snapshot = firestore
            .collection("timetable")
            .document(timeTableId)
            .collection("parameters")
            .get()
            .await()

        val timetableEntries = snapshot.documents.associate { doc ->
            doc.id to doc.toObject(TimetableEntry::class.java)!!
        }

        ResultClass.Success(timetableEntries)
    } catch (e: Exception) {
        ResultClass.Error(e)
    }
}
