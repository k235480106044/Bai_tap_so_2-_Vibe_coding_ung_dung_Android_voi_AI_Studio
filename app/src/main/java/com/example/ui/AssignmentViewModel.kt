package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AssignmentEntity
import com.example.data.AssignmentRepository
import com.example.data.ThemeMode
import com.example.data.ThemePreferenceStore
import com.example.util.DeadlineStatus
import com.example.util.DeadlineUrgency
import com.example.util.DeadlineUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AssignmentFilter {
    ALL,
    PENDING,
    COMPLETED,
}

data class AssignmentListItem(
    val entity: AssignmentEntity,
    val status: DeadlineStatus,
)

data class AssignmentCounts(
    val all: Int = 0,
    val pending: Int = 0,
    val completed: Int = 0,
    val urgentOrOverdue: Int = 0,
    val soonUnderThreeDays: Int = 0,
)

data class AssignmentUiState(
    val isLoading: Boolean = true,
    val filter: AssignmentFilter = AssignmentFilter.ALL,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val visibleItems: List<AssignmentListItem> = emptyList(),
    val counts: AssignmentCounts = AssignmentCounts(),
    val recentSubjects: List<String> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val nowMillis: Long = System.currentTimeMillis(),
)

sealed interface UiEvent {
    data class ShowMessage(
        val messageRes: Int,
        val arg: String? = null,
        val undoAction: UndoAction? = null,
    ) : UiEvent
}

sealed interface UndoAction {
    data class RestoreDeleted(val entity: AssignmentEntity) : UndoAction
    data class RevertCompletion(val id: Long, val previousCompleted: Boolean) : UndoAction
}

class AssignmentViewModel(
    private val repository: AssignmentRepository,
    private val themePreferenceStore: ThemePreferenceStore,
) : ViewModel() {

    private val filterFlow = MutableStateFlow(AssignmentFilter.ALL)
    private val searchQueryFlow = MutableStateFlow("")
    private val isSearchActiveFlow = MutableStateFlow(false)
    private val themeModeFlow = MutableStateFlow(themePreferenceStore.loadThemeMode())

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(30_000L)
        }
    }

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<AssignmentUiState> = combine(
        repository.assignments,
        filterFlow,
        searchQueryFlow,
        isSearchActiveFlow,
        tickerFlow,
    ) { entities, filter, query, isSearchActive, nowMillis ->
        buildUiState(
            entities = entities,
            filter = filter,
            query = query,
            isSearchActive = isSearchActive,
            nowMillis = nowMillis,
            themeMode = themeModeFlow.value,
        )
    }.combine(themeModeFlow) { state, themeMode ->
        state.copy(themeMode = themeMode)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AssignmentUiState(
            themeMode = themeModeFlow.value,
        ),
    )

    private fun buildUiState(
        entities: List<AssignmentEntity>,
        filter: AssignmentFilter,
        query: String,
        isSearchActive: Boolean,
        nowMillis: Long,
        themeMode: ThemeMode,
    ): AssignmentUiState {
        val evaluated = entities.map { entity ->
            AssignmentListItem(
                entity = entity,
                status = DeadlineUtils.evaluate(
                    dueAtMillis = entity.dueAtMillis,
                    isCompleted = entity.isCompleted,
                    nowMillis = nowMillis,
                ),
            )
        }

        val pendingCount = evaluated.count { !it.entity.isCompleted }
        val completedCount = evaluated.count { it.entity.isCompleted }
        val urgentCount = evaluated.count {
            it.status.urgency == DeadlineUrgency.OVERDUE ||
                it.status.urgency == DeadlineUrgency.URGENT_UNDER_1_DAY
        }
        val soonCount = evaluated.count {
            it.status.urgency == DeadlineUrgency.SOON_UNDER_3_DAYS
        }

        val trimmedQuery = query.trim().lowercase()
        val filtered = evaluated
            .filter { item ->
                when (filter) {
                    AssignmentFilter.ALL -> true
                    AssignmentFilter.PENDING -> !item.entity.isCompleted
                    AssignmentFilter.COMPLETED -> item.entity.isCompleted
                }
            }
            .filter { item ->
                if (trimmedQuery.isEmpty()) {
                    true
                } else {
                    item.entity.title.lowercase().contains(trimmedQuery) ||
                        item.entity.subject.lowercase().contains(trimmedQuery) ||
                        item.entity.note.lowercase().contains(trimmedQuery)
                }
            }

        val recentSubjects = entities
            .map { it.subject.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(6)

        return AssignmentUiState(
            isLoading = false,
            filter = filter,
            searchQuery = query,
            isSearchActive = isSearchActive,
            visibleItems = filtered,
            counts = AssignmentCounts(
                all = evaluated.size,
                pending = pendingCount,
                completed = completedCount,
                urgentOrOverdue = urgentCount,
                soonUnderThreeDays = soonCount,
            ),
            recentSubjects = recentSubjects,
            themeMode = themeMode,
            nowMillis = nowMillis,
        )
    }

    fun selectFilter(filter: AssignmentFilter) {
        filterFlow.value = filter
    }

    fun toggleSearch(active: Boolean) {
        isSearchActiveFlow.value = active
        if (!active) {
            searchQueryFlow.value = ""
        }
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun setThemeMode(mode: ThemeMode) {
        themeModeFlow.value = mode
        themePreferenceStore.saveThemeMode(mode)
    }

    fun addAssignment(
        title: String,
        subject: String,
        dueAtMillis: Long,
        note: String,
    ) {
        viewModelScope.launch {
            repository.addAssignment(
                title = title,
                subject = subject,
                dueAtMillis = dueAtMillis,
                note = note,
            )
            _events.tryEmit(
                UiEvent.ShowMessage(messageRes = com.example.R.string.snackbar_added)
            )
        }
    }

    fun updateAssignment(
        existing: AssignmentEntity,
        title: String,
        subject: String,
        dueAtMillis: Long,
        note: String,
    ) {
        viewModelScope.launch {
            repository.updateAssignment(
                existing = existing,
                title = title,
                subject = subject,
                dueAtMillis = dueAtMillis,
                note = note,
            )
            _events.tryEmit(
                UiEvent.ShowMessage(messageRes = com.example.R.string.snackbar_updated)
            )
        }
    }

    fun toggleCompletion(entity: AssignmentEntity) {
        val nextCompleted = !entity.isCompleted
        viewModelScope.launch {
            repository.setCompleted(entity.id, nextCompleted)
            _events.tryEmit(
                UiEvent.ShowMessage(
                    messageRes = if (nextCompleted) {
                        com.example.R.string.snackbar_completed
                    } else {
                        com.example.R.string.snackbar_reopened
                    },
                    undoAction = UndoAction.RevertCompletion(
                        id = entity.id,
                        previousCompleted = entity.isCompleted,
                    ),
                )
            )
        }
    }

    fun deleteAssignment(entity: AssignmentEntity) {
        viewModelScope.launch {
            repository.deleteById(entity.id)
            _events.tryEmit(
                UiEvent.ShowMessage(
                    messageRes = com.example.R.string.snackbar_deleted,
                    arg = entity.title,
                    undoAction = UndoAction.RestoreDeleted(entity),
                )
            )
        }
    }

    fun performUndo(action: UndoAction) {
        viewModelScope.launch {
            when (action) {
                is UndoAction.RestoreDeleted -> repository.restoreAssignment(action.entity)
                is UndoAction.RevertCompletion -> repository.setCompleted(
                    id = action.id,
                    isCompleted = action.previousCompleted,
                )
            }
        }
    }

    class Factory(
        private val repository: AssignmentRepository,
        private val themePreferenceStore: ThemePreferenceStore,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AssignmentViewModel::class.java)) {
                return AssignmentViewModel(repository, themePreferenceStore) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
