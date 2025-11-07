package com.example.uthsmarttasks.data
import com.google.gson.annotations.SerializedName

// Model cho danh sách (có thể là model rút gọn)
import com.google.firebase.firestore.PropertyName // Dùng cái này thay cho SerializedName

data class TaskSummary(
    @get:PropertyName("id") val id: String = "",
    @get:PropertyName("title") val title: String = "",
    @get:PropertyName("description_short") val description: String = "",
    @get:PropertyName("status") val status: String = "",
    @get:PropertyName("due_date") val dueDate: String = "",
    @get:PropertyName("category") val category: String = "None", // <-- Thêm cái này để lấy màu
    @get:PropertyName("isCompleted") val isCompleted: Boolean = false // <-- THÊM DÒNG NÀY
)

// Model cho chi tiết (đầy đủ thông tin)
data class TaskDetail(
    @get:PropertyName("id") val id: String = "",
    @get:PropertyName("title") val title: String = "",
    @get:PropertyName("description_full") val description: String = "",
    @get:PropertyName("category") val category: String = "",
    @get:PropertyName("status") val status: String = "",
    @get:PropertyName("priority") val priority: String = "",
    @get:PropertyName("isCompleted") val isCompleted: Boolean = false, // <-- Thêm cả ở đây
    @get:PropertyName("subtasks") val subtasks: List<Subtask> = emptyList(), // <-- Dùng emptyList()
    @get:PropertyName("attachments") val attachments: List<Attachment> = emptyList() // <-- Dùng emptyList()
)

data class Subtask(
    @get:PropertyName("id") val id: String = "",
    @get:PropertyName("title") val title: String = "",
    @get:PropertyName("is_completed") val isCompleted: Boolean = false // <-- Dùng false
)

data class Attachment(
    @get:PropertyName("id") val id: String = "",
    @get:PropertyName("file_name") val fileName: String = "",
    @get:PropertyName("file_url") val fileUrl: String = ""
)