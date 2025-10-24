package com.example.qlthuvien

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.qlthuvien.model.Book
import com.example.qlthuvien.model.Student
import com.example.qlthuvien.ui.theme.QLthuvienTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QLthuvienTheme {
                Surface {
                    LibraryApp()
                }
            }
        }
    }
}

@Composable
fun LibraryApp() {
    val students = remember {
        mutableStateListOf(
            Student(1, "Nguyen Van A"),
            Student(2, "Nguyen Thi B"),
            Student(3, "Nguyen Van C")
        )
    }

    val books = remember { mutableStateListOf(
        Book(1, "Sách 01"),
        Book(2, "Sách 02"),
        Book(3, "Sách 03")
    ) }


    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf(
        TabItem("Quản lý", Icons.Default.Home),
        TabItem("DS Sách", Icons.Default.Book),
        TabItem("Sinh viên", Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> LibraryScreen(
                students = students,
                books = books,
                onAddBookToStudent = { student, book ->
                    val index = students.indexOfFirst { it.id == student.id }
                    if (index != -1 && !students[index].borrowedBooks.contains(book)) {
                        students[index].borrowedBooks.add(book)
                    }
                }
            )

            // ✅ Thêm sách
            1 -> BookListScreen(
                books = books,
                onAddBook = { title ->
                    val newId = (books.maxOfOrNull { it.id } ?: 0) + 1
                    books.add(Book(newId, title))
                }
            )

            // ✅ Thêm sinh viên
            2 -> StudentListScreen(
                students = students,
                onAddStudent = { name ->
                    val newId = (students.maxOfOrNull { it.id } ?: 0) + 1
                    students.add(Student(newId, name))
                }
            )
        }

    }
}

data class TabItem(val title: String, val icon: ImageVector)
