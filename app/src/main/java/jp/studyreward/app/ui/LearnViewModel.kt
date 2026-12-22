package jp.studyreward.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import jp.studyreward.app.data.AppDatabase
import jp.studyreward.app.data.Grade
import jp.studyreward.app.data.QuizRepository
import jp.studyreward.app.data.SettingsRepository
import jp.studyreward.app.data.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LearnViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = QuizRepository(app, AppDatabase.get(app), SettingsRepository(app))

    private val _units = MutableStateFlow<List<String>>(emptyList())
    val units: StateFlow<List<String>> = _units

    fun loadUnits(grade: Grade, subject: Subject) {
        viewModelScope.launch { _units.value = repo.unitsFor(grade, subject) }
    }

    companion object {
        fun factory(app: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    LearnViewModel(app) as T
            }
    }
}
