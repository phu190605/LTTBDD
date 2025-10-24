package com.example.qlthuvien

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.qlthuvien.model.Book

@Composable
fun BookListScreen(books: List<Book>, onAddBook: (String) -> Unit) {
    var newBookTitle = remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Text("Danh sách Sách", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = newBookTitle.value,
            onValueChange = { newBookTitle.value = it },
            label = { Text("Tên sách mới") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                if (newBookTitle.value.isNotBlank()) {
                    onAddBook(newBookTitle.value)
                    newBookTitle.value = ""
                }
            }
        ) {
            Text("Thêm sách")
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(books) { book ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.padding(8.dp)) {
                        Text(book.title)
                    }
                }
            }
        }
    }
}
