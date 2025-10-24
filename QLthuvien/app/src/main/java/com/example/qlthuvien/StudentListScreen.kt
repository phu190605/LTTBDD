package com.example.qlthuvien

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.qlthuvien.model.Student

@Composable
fun StudentListScreen(students: List<Student>, onAddStudent: (String) -> Unit) {
    var newStudentName = remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Text("Danh sách Sinh viên", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = newStudentName.value,
            onValueChange = { newStudentName.value = it },
            label = { Text("Tên sinh viên mới") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                if (newStudentName.value.isNotBlank()) {
                    onAddStudent(newStudentName.value)
                    newStudentName.value = ""
                }
            }
        ) {
            Text("Thêm sinh viên")
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(students) { student ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(8.dp)) {
                        Text(student.name, style = MaterialTheme.typography.titleMedium)
                        Text("Số sách đã mượn: ${student.borrowedBooks.size}")
                    }
                }
            }
        }
    }
}
