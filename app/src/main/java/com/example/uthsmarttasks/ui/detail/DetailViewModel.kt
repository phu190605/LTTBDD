package com.example.uthsmarttasks.ui.detail
// (Hoặc package com.example.uthsmarttasks.viewmodel,
// tùy thuộc vào nơi bạn đã quyết định đặt nó!)

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthsmarttasks.data.TaskDetail
import com.google.firebase.firestore.ListenerRegistration // <-- "Ống video"
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import com.google.firebase.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// "Công tắc" trạng thái (Giữ nguyên)
sealed interface TaskDetailUiState {
    object Loading : TaskDetailUiState
    data class Success(val task: TaskDetail) : TaskDetailUiState
    data class Error(val message: String) : TaskDetailUiState
}

/**
 * "Bộ não" chi tiết - Phiên bản "Hoàn thiện" (Tự động Update)
 */
class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val taskId: String = checkNotNull(savedStateHandle["taskId"])
    private val _uiState = MutableStateFlow<TaskDetailUiState>(TaskDetailUiState.Loading)
    val uiState: StateFlow<TaskDetailUiState> = _uiState

    private val _deleteState = MutableStateFlow<Boolean?>(null)
    val deleteState: StateFlow<Boolean?> = _deleteState

    private val db = Firebase.firestore
    private val taskDocument = db.collection("tasks").document(taskId)

    // Biến để giữ "ống video", để tắt đi
    private var taskListener: ListenerRegistration? = null

    init {
        // ✅ BẮT ĐẦU "LẮNG NGHE" (mở "ống video")
        listenForTaskDetails()
    }

    /**
     * ✅ "HÀM NÂNG CẤP": Mở "ống video" cho 1 task duy nhất
     */
    private fun listenForTaskDetails() {
        _uiState.value = TaskDetailUiState.Loading
        taskListener = taskDocument.addSnapshotListener { snapshot, error ->

            // 1. Nếu "ống video" bị lỗi (mất mạng, v.v.)
            if (error != null) {
                _uiState.value = TaskDetailUiState.Error(error.message ?: "Lỗi khi lắng nghe")
                return@addSnapshotListener
            }

            // 2. Khi nhận được "khung hình mới"
            if (snapshot != null && snapshot.exists()) {
                val task = snapshot.toObject<TaskDetail>()
                if (task != null) {
                    _uiState.value = TaskDetailUiState.Success(task)
                } else {
                    _uiState.value = TaskDetailUiState.Error("Không thể đọc data.")
                }
            } else {
                // Task này không tồn tại (có thể đã bị xóa)
                _uiState.value = TaskDetailUiState.Error("Không tìm thấy Task.")
            }
        }
    }

    /**
     * ✅ "DỌN DẸP": Tắt "ống video" khi ViewModel bị hủy
     */
    override fun onCleared() {
        super.onCleared()
        taskListener?.remove()
    }

    // Hàm deleteTask() giữ nguyên, không đổi
    fun deleteTask() {
        viewModelScope.launch {
            try {
                taskDocument.delete().await()
                _deleteState.value = true

                // Khi hàm này chạy, "ống video" của HomeScreen
                // sẽ tự động nhận biết task này bị xóa và update list.

            } catch (e: Exception) {
                _deleteState.value = false
            }
        }
    }
}