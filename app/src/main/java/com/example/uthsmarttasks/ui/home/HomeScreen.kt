package com.example.uthsmarttasks.ui.home

// Import cho UI (Layout, LazyColumn, Shapes)
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

// Import cho Material 3 (Icons, Scaffold, Card, Text...)
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*

// Import cho logic (Runtime, State)
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

// Import cho tùy chỉnh (Alignment, Modifier, Graphics)
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

// Import cho Preview
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Import cho ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uthsmarttasks.data.TaskSummary
// (Đảm bảo bạn đã tạo file HomeViewModel.kt trong cùng thư mục này)
// import com.example.uthsmarttasks.ui.home.HomeViewModel
// import com.example.uthsmarttasks.ui.home.TaskListUiState

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.uthsmarttasks.R // <-- Import "sổ tài nguyên"

/**
 * Hàm trợ giúp (helper) để lấy màu nền cho TaskItem.
 * (Bạn có thể thêm nhiều 'case' hơn cho các category khác)
 */
@Composable
private fun getTaskColor(category: String): Color {
    return when (category.lowercase()) {
        "work" -> Color(0xFFE0F7E0) // Green
        "fitness" -> Color(0xFFE0F2FF) // Blue
        "meeting" -> Color(0xFFFFF0E0) // Orange
        else -> Color(0xFFFDE0E0) // Pink/Default
    }
}

/**
 * MÀN HÌNH CHÍNH (Giao diện + "Gương mặt")
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onTaskClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onCreateTaskClick: () -> Unit // <-- 1. THÊM THAM SỐ NÀY
) {
    // 1. Lấy "bộ não" (phiên bản Firestore)
    val viewModel: HomeViewModel = viewModel()

    // 2. Lắng nghe "trạng thái" (công tắc) từ "bộ não"
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            // 3. Thanh TopAppBar
            TopAppBar(
                title = { Text("UTH SmartTasks", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    Image(
                        // "Gọi" file logo của bạn từ "kho" drawable
                        painter = painterResource(  id = R.drawable.uth_logo), // <-- THAY TÊN NÀY
                        contentDescription = "UTH Logo",
                        modifier = Modifier
                            .padding(start = 12.dp) // Căn lề
                            .size(36.dp) // <-- CHỈNH KÍCH THƯỚC!
                    )
                },
                actions = {
                    IconButton(onClick = { onProfileClick() }) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile"
                        )
                    }
                }
            )
        },
        // 4. Thanh BottomAppBar (Mới)
        bottomBar = {
            BottomAppBar(
                actions = {
                    IconButton(onClick = { /*TODO*/ }) {
                        Icon(Icons.Default.Home, contentDescription = "Home")
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { /*TODO*/ }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = { onCreateTaskClick() }, // <-- 2. GỌI NÓ Ở ĐÂY                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Add, "Add Task")
                    }
                }
            )
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { paddingValues ->
        // 5. Nội dung chính (thay đổi theo "trạng thái")
        Box(modifier = Modifier.padding(paddingValues)) {
            when (val state = uiState) {
                is TaskListUiState.Loading -> {
                    // Trạng thái ĐANG TẢI
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is TaskListUiState.Error -> {
                    // Trạng thái LỖI
                    Text(
                        text = "LỖI: ${state.message}",
                        modifier = Modifier.align(Alignment.Center).padding(16.dp),
                        color = Color.Red
                    )
                }
                is TaskListUiState.Success -> {
                    // Trạng thái THÀNH CÔNG
                    if (state.tasks.isEmpty()) {
                        // A. Thành công nhưng RỖNG
                        EmptyView(modifier = Modifier.fillMaxSize())
                    } else {
                        // B. Thành công và CÓ DATA

                        TaskList(
                            tasks = state.tasks,
                            onTaskClick = onTaskClick,
                            // ✅ Kết nối logic: Khi Checkbox được nhấn,
                            // báo cho "bộ não" (ViewModel) biết
                            onTaskCompletedChange = { taskId, isCompleted ->
                                viewModel.updateTaskCompleted(taskId, isCompleted)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * LINH KIỆN 1: Danh sách (List)
 * (Nhận logic từ HomeScreen và truyền xuống TaskItem)
 */
@Composable
fun TaskList(
    tasks: List<TaskSummary>,
    onTaskClick: (String) -> Unit,
    onTaskCompletedChange: (String, Boolean) -> Unit // <-- Nhận "lệnh"
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(tasks) { task ->
            TaskItem(
                task = task,
                onClick = { onTaskClick(task.id) },
                onCompletedChange = { isCompleted -> // <-- Truyền "lệnh" xuống
                    onTaskCompletedChange(task.id, isCompleted)
                }
            )
        }
    }
}

/**
 * LINH KIỆN 2: Một Task (Item)
 * (Linh kiện "ngốc", chỉ biết hiển thị và báo cáo click)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItem(
    task: TaskSummary,
    onClick: () -> Unit,
    onCompletedChange: (Boolean) -> Unit // <-- Nhận "lệnh"
) {
    val taskColor = getTaskColor(task.category)
    val textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = taskColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Checkbox
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { newCheckedState ->
                    // ✅ Báo cáo "lệnh" lên cấp trên
                    onCompletedChange(newCheckedState)
                },
                modifier = Modifier.padding(top = 0.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Cột nội dung (Title, Desc, Status, Date)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textDecoration = textDecoration
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = textDecoration
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Hàng Status và Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Status: ${task.status}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = task.dueDate,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/**
 * LINH KIỆN 3: Màn hình Rỗng (Empty)
 */
@Composable
fun EmptyView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(16.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Clear,
                contentDescription = "No Tasks",
                modifier = Modifier.size(100.dp),
                tint = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No Tasks Yet!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Stay productive—add something to do",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}

// --- CÁC BẢN XEM TRƯỚC (PREVIEW) ĐÃ SỬA LỖI ---

@Preview(showBackground = true, name = "1. Empty View")
@Composable
fun EmptyViewPreview() {
    // UTHSmartTasksTheme { // Bọc trong Theme nếu bạn có
    EmptyView(modifier = Modifier.fillMaxSize())
    // }
}

@Preview(showBackground = true, name = "2. Task Item (Pending)")
@Composable
fun TaskItemPreview() {
    // UTHSmartTasksTheme {
    TaskItem(
        task = TaskSummary(
            id = "1",
            title = "Doctor Appointment 2",
            description = "This task is related to Work. It needs to be completed",
            status = "Pending",
            dueDate = "14:00 2500-03-26",
            category = "Work",
            isCompleted = false // <-- Chưa hoàn thành
        ),
        onClick = {},
        onCompletedChange = {}
    )
    // }
}

@Preview(showBackground = true, name = "3. Task Item (Completed)")
@Composable
fun TaskItemCompletedPreview() {
    // UTHSmartTasksTheme {
    TaskItem(
        task = TaskSummary(
            id = "1",
            title = "Complete Android Project",
            description = "Finish the UI, integrate API...",
            status = "In Progress",
            dueDate = "14:00 2500-03-26",
            category = "Default",
            isCompleted = true // <-- Đã hoàn thành (có gạch ngang)
        ),
        onClick = {},
        onCompletedChange = {}
    )
    // }
}