package com.example.qlthuvien


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.qlthuvien.model.Book
import com.example.qlthuvien.model.Student

@Composable
fun LibraryScreen(
    students: List<Student>,
    books: List<Book>,
    onAddBookToStudent: (Student, Book) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var selectedBook by remember { mutableStateOf<Book?>(null) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(16.dp)
    ) {
        Text("Hệ thống Quản lý Thư viện", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        selectedStudent?.let { currentStudent ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                var expanded by remember { mutableStateOf(false) }

                Box {
                    Button(onClick = { expanded = true }) {
                        Text(currentStudent.name)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        students.forEach { student ->
                            DropdownMenuItem(
                                text = { Text(student.name) },
                                onClick = {
                                    selectedStudent = student
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))
                TextButton(onClick = {}) { Text("Thay đổi") }
            }

            Spacer(Modifier.height(16.dp))
            Text("Danh sách sách:", style = MaterialTheme.typography.titleMedium)

            if (currentStudent.borrowedBooks.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Bạn chưa mượn quyển sách nào\nNhấn Thêm để bắt đầu!",
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn {
                    items(currentStudent.borrowedBooks) { book ->
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(Modifier.padding(8.dp)) {
                                Text(book.title)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            var expandedBook by remember { mutableStateOf(false) }

            Box {
                Button(onClick = { expandedBook = true }) {
                    Text(selectedBook?.title ?: "Chọn sách")
                }
                DropdownMenu(expanded = expandedBook, onDismissRequest = { expandedBook = false }) {
                    books.forEach { book ->
                        DropdownMenuItem(
                            text = { Text(book.title) },
                            onClick = {
                                selectedBook = book
                                expandedBook = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (selectedBook != null) {
                        onAddBookToStudent(currentStudent, selectedBook!!)
                        selectedBook = null
                    }
                }
            ) {
                Text("Thêm")
            }
        }
    }
}
