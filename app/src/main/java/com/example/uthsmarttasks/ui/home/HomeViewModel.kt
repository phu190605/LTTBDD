package com.example.uthsmarttasks.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthsmarttasks.data.Attachment
import com.example.uthsmarttasks.data.Subtask
import com.example.uthsmarttasks.data.TaskSummary
import com.google.firebase.firestore.ListenerRegistration // <-- "Ống video"
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * "Công tắc" trạng thái (Giữ nguyên)
 */
sealed interface TaskListUiState {
    object Loading : TaskListUiState
    data class Success(val tasks: List<TaskSummary>) : TaskListUiState
    data class Error(val message: String) : TaskListUiState
}

/**
 * "Bộ não" phiên bản "Hoàn thiện" (Tự động Update)
 */
class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<TaskListUiState>(TaskListUiState.Loading)
    val uiState: StateFlow<TaskListUiState> = _uiState
    private val db = Firebase.firestore

    // Biến để giữ "ống video", để chúng ta có thể tắt nó đi
    private var tasksListener: ListenerRegistration? = null

    init {
        // ✅ BẮT ĐẦU "LẮNG NGHE" (mở "ống video")
        listenForTaskChanges()
    }

    /**
     * ✅ "HÀM NÂNG CẤP": Mở "ống video"
     */
    private fun listenForTaskChanges() {
        _uiState.value = TaskListUiState.Loading

        // Mở "đường dây nóng" đến collection "tasks"
        tasksListener = db.collection("tasks")
            .addSnapshotListener { snapshot, error ->

                // 1. Nếu "ống video" bị lỗi (mất mạng, v.v.)
                if (error != null) {
                    _uiState.value = TaskListUiState.Error(error.message ?: "Lỗi khi lắng nghe")
                    return@addSnapshotListener
                }

                // 2. Khi nhận được "khung hình mới" (snapshot)
                if (snapshot != null) {
                    // Chạy lại logic "mở hộp" (lấy ID + data) mà chúng ta đã sửa
                    val tasks = snapshot.documents.mapNotNull { document ->
                        val taskData = document.toObject(TaskSummary::class.java)
                        taskData?.copy(id = document.id)
                    }
                    _uiState.value = TaskListUiState.Success(tasks)
                } else {
                    _uiState.value = TaskListUiState.Success(emptyList()) // Không có data
                }
            }
    }

    /**
     * ✅ "DỌN DẸP": Khi ViewModel bị hủy (thoát màn hình),
     * chúng ta phải "tắt ống video" để tránh rò rỉ bộ nhớ!
     */
    override fun onCleared() {
        super.onCleared()
        tasksListener?.remove() // Tắt "đường dây nóng"
    }

    // --- CÁC HÀM CŨ ĐÃ ĐƯỢC TỐI ƯU ---

    fun updateTaskCompleted(taskId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            try {
                db.collection("tasks").document(taskId).update("isCompleted", isCompleted).await()

                // ❌ KHÔNG CẦN: fetchTasks()
                // "Ống video" sẽ tự động phát hiện thay đổi này

            } catch (e: Exception) {
                _uiState.value = TaskListUiState.Error(e.message ?: "Lỗi khi cập nhật")
            }
        }
    }

    fun createTask(
        title: String,
        description: String,
        category: String,
        priority: String
    ) {
        viewModelScope.launch {
            try {
                val newTask = hashMapOf(
                    "title" to title,
                    "description_short" to description,
                    "description_full" to description,
                    "category" to category,
                    "priority" to priority,
                    "status" to "Pending",
                    "isCompleted" to false,
                    "due_date" to "2025-12-31", // TODO: Thêm Date Picker
                    "subtasks" to emptyList<Subtask>(),
                    "attachments" to emptyList<Attachment>()
                )

                db.collection("tasks").add(newTask).await()

                // ❌ KHÔNG CẦN: fetchTasks()
                // "Ống video" sẽ tự động phát hiện task mới này

            } catch (e: Exception) {
                _uiState.value = TaskListUiState.Error(e.message ?: "Lỗi khi tạo Task")
            }
        }
    }
}