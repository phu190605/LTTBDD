package com.example.uthsmarttasks.ui.detail

// --- DANH SÁCH "THIỆP MỜI" ĐẦY ĐỦ ---

// Import cho UI (Layout, LazyColumn, Shapes, Background)
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape

// Import cho Material 3 (Icons, Scaffold, Card, Text...)
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.* // "Thùng" icon mở rộng
import androidx.compose.material3.*

// Import cho logic (Runtime, State)
import androidx.compose.runtime.*

// Import cho tùy chỉnh (Alignment, Modifier, Graphics)
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

// Import cho Preview
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Import cho ViewModel và Navigation
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.uthsmarttasks.data.Attachment // Models
import com.example.uthsmarttasks.data.Subtask
import com.example.uthsmarttasks.data.TaskDetail
// (Đảm bảo "bộ não" của bạn ở đúng đường dẫn này)
import com.example.uthsmarttasks.ui.detail.DetailViewModel


/**
 * "GƯƠNG MẶT" (UI) CỦA TRANG CHI TIẾT
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    navController: NavController
) {
    // 1. Gọi "bộ não" (phiên bản Firestore, tự động update)
    val viewModel: DetailViewModel = viewModel()

    // 2. Lắng nghe "trạng thái" (công tắc) từ "bộ não"
    val uiState by viewModel.uiState.collectAsState()

    // 3. Lắng nghe "trạng thái xóa"
    val deleteSuccess by viewModel.deleteState.collectAsState()
    LaunchedEffect(deleteSuccess) {
        if (deleteSuccess == true) {
            navController.popBackStack() // Quay về Home
        } else if (deleteSuccess == false) {
            // TODO: Hiển thị Toast "Xóa thất bại"
        }
    }

    // 4. Dựng "gương mặt"
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /*TODO: Profile?*/ }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                    }
                    IconButton(onClick = { viewModel.deleteTask() }) { // Nút gọi "API" Xóa
                        Icon(Icons.Default.Delete, contentDescription = "Delete Task")
                    }
                }
            )
        }
    ) { paddingValues ->
        // 5. Dùng LazyColumn để toàn bộ màn hình cuộn được
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                when (val state = uiState) {
                    is TaskDetailUiState.Loading -> {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillParentMaxSize()) {
                            CircularProgressIndicator()
                        }
                    }
                    is TaskDetailUiState.Error -> {
                        Text(text = "LỖI: ${state.message}", color = Color.Red)
                    }
                    is TaskDetailUiState.Success -> {
                        // Vẽ nội dung khi có data
                        TaskDetailContent(task = state.task)
                    }
                }
            }
        }
    }
}

/**
 * "Linh kiện" nội dung chi tiết
 */
@Composable
fun TaskDetailContent(task: TaskDetail) {
    Column(modifier = Modifier.fillMaxSize()) {
        // 1. Tiêu đề và Mô tả
        Text(text = task.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = task.description, style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(24.dp))

        // 2. Hàng Info Chips (Category, Status, Priority)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            InfoChip(
                text = task.category,
                label = "Category",
                icon = Icons.Default.Work,
                color = Color(0xFFE0F2FF)
            )
            InfoChip(
                text = task.status,
                label = "Status",
                icon = Icons.Default.Sync,
                color = Color(0xFFFFF0E0)
            )
            InfoChip(
                text = task.priority,
                label = "Priority",
                icon = Icons.Default.PriorityHigh,
                color = Color(0xFFFDE0E0)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Danh sách Subtasks
        Text(text = "Subtasks", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            task.subtasks.forEach { subtask ->
                SubtaskItem(subtask = subtask)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Danh sách Attachments
        Text(text = "Attachments", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            task.attachments.forEach { attachment ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AttachFile, contentDescription = "File")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = attachment.fileName, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

/**
 * "Linh kiện" Subtask Item
 */
@Composable
fun SubtaskItem(subtask: Subtask) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(
            checked = subtask.isCompleted,
            onCheckedChange = { /* TODO: Cập nhật subtask (giống HomeViewModel) */ }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = subtask.title,
            style = MaterialTheme.typography.bodyLarge,
            textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else TextDecoration.None
        )
    }
}

/**
 * "Linh kiện" Info Chip
 */
@Composable
fun InfoChip(text: String, label: String, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}