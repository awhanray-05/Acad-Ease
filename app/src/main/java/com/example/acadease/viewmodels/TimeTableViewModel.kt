package com.example.acadease.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acadease.data.ResultClass
import com.example.acadease.data.TimeTableRepository
import com.example.acadease.data.TimetableEntry
import kotlinx.coroutines.launch

/*
class TimeTableViewModel : ViewModel() {
    private val _timetableEntry = MutableLiveData<TimetableEntry?>()
    val timetableEntry: MutableLiveData<TimetableEntry?> get() = _timetableEntry

    private val _timetableId = MutableLiveData<String>()
    val timetableId: MutableLiveData<String> get() = _timetableId

    private val timeTableRepository: TimeTableRepository = TimeTableRepository(Injection.instance())

    fun loadTimeTableElement(day: String, idx: String) {
        viewModelScope.launch {
            val id = _timetableId.value.orEmpty()
            if (id.isNotBlank()) { // Ensure timetableId is set before querying
                when (val result = timeTableRepository.getTimeTableElement(id, day, idx)) {
                    is ResultClass.Success -> _timetableEntry.postValue(
                        TimetableEntry(day, idx, result.data)
                    )
                    is ResultClass.Error -> {
                        _timetableEntry.postValue(
                            TimetableEntry(day, idx, Faculty("", "", ""))
                        ) // Reset UI if data is not found
                        // Log error (optional: show UI feedback)
                    }
                }
            }
        }
    }

//    fun setTimeTableElement(timeTableElement: TimetableEntry, currentUser: User?) {
//        if(currentUser != null) {
//            val timetableEntry = TimetableEntry(
//                day = timeTableElement.day,
//                idx = timeTableElement.idx,
//                faculty = timeTableElement.faculty
//            )
//            viewModelScope.launch {
//                when(timeTableRepository.setTimeTableElement(_timetableId.value.toString(), timetableEntry)) {
//                    is ResultClass.Success -> {
//                        _timetableEntry.postValue(timetableEntry) // Update UI after saving
//                    }
//                    is ResultClass.Error -> {
//                        // Handle error, e.g., show a snack bar
//                    }
//                }
//            }
//        }
//        loadTimeTableElement(timeTableElement.day, timeTableElement.idx)
//    }
    fun setTimeTableElement(timetableEntry: TimetableEntry) {
        viewModelScope.launch {
            when (timeTableRepository.setTimeTableElement(_timetableId.value ?: "", timetableEntry)) {
                is ResultClass.Success -> {
                    _timetableEntry.postValue(timetableEntry) // Update UI after saving
                }
                is ResultClass.Error -> {
                    // Handle error
                }
            }
        }
    }

    fun setTimeTableId(id: String) {
        _timetableId.value = id
    }
}
 */

class TimeTableViewModel : ViewModel() {
    private val _timetableEntries = MutableLiveData<Map<String, TimetableEntry>>(emptyMap())
    val timetableEntries: MutableLiveData<Map<String, TimetableEntry>> get() = _timetableEntries

    private val _timetableId = MutableLiveData<String>()

    private val timeTableRepository: TimeTableRepository = TimeTableRepository(Injection.instance())

    fun loadTimeTable() {
        viewModelScope.launch {
            val id = _timetableId.value.orEmpty()
            if (id.isNotBlank()) {
                when (val result = timeTableRepository.getFullTimeTable(id)) {
                    is ResultClass.Success -> _timetableEntries.postValue(result.data)
                    is ResultClass.Error -> _timetableEntries.postValue(emptyMap()) // Handle error
                }
            }
        }
    }

    fun setTimeTableElement(timetableEntry: TimetableEntry) {
        viewModelScope.launch {
            when (timeTableRepository.setTimeTableElement(_timetableId.value ?: "", timetableEntry)) {
                is ResultClass.Success -> {
                    _timetableEntries.postValue(
                        _timetableEntries.value?.toMutableMap()?.apply {
                            this["${timetableEntry.day}-${timetableEntry.idx}"] = timetableEntry
                        }
                    )
                }
                is ResultClass.Error -> {
                    // Handle error
                }
            }
        }
    }

    fun setTimeTableId(id: String) {
        _timetableId.value = id
    }
}
