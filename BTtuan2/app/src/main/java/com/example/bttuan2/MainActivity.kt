package com.example.bttuan2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.util.Patterns

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                OldCheckScreen()
            }
        }
    }
}

@Composable
fun NumberScreen() {
    var inputValue by remember { mutableStateOf(TextFieldValue("")) }
    var numberList by remember { mutableStateOf(listOf<Int>()) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Thực hành 02", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputValue,
                onValueChange = { inputValue = it },
                label = { Text("Nhập vào số lượng") },
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(8.dp))

            Button(
                onClick = {
                    val number = inputValue.text.trim().toIntOrNull()
                    if (number != null && number > 0) {
                        numberList = (1..number).toList()
                        errorMessage = ""
                    } else {
                        errorMessage = "Dữ liệu bạn nhập không hợp lệ"
                        numberList = emptyList()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
            ) {
                Text("Tạo")
            }
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color.Red,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        numberList.forEach {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(Color.Red, RoundedCornerShape(12.dp))
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(it.toString(), color = Color.White, fontSize = 18.sp)
            }
        }
    }
}
@Composable
fun EmailCheckScreen() {
    var email by remember { mutableStateOf(TextFieldValue("")) }
    var message by remember { mutableStateOf("") }
    var isValid by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Kiểm tra Email", fontSize = 22.sp, color = Color(0xFF1976D2))

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                isValid = null // reset trạng thái khi người dùng gõ lại
            },
            label = { Text("Nhập email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (email.text.isBlank()) {
                    message = "Email không hợp lệ!"
                    isValid = false
                } else if (!Patterns.EMAIL_ADDRESS.matcher(email.text).matches()) {
                    message = "Email không đúng định dạng "
                    isValid = false
                } else {
                    message = "Bạn đã nhập Email hợp lệ "
                    isValid = true
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
        ) {
            Text("Kiểm tra")
        }

        Spacer(Modifier.height(12.dp))

        if (isValid != null) {
            Text(
                text = message,
                color = if (isValid == true) Color(0xFF2E7D32) else Color.Red,
                fontSize = 18.sp
            )
        }
    }
}
@Composable
fun OldCheckScreen() {
    var name by remember { mutableStateOf(TextFieldValue("")) }
    var age by remember { mutableStateOf(TextFieldValue("")) }
    var result by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(Color.Black) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Old Check", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Họ và tên") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Tuổi") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val ageValue = age.text.toIntOrNull()

                if (name.text.isBlank() || age.text.isBlank()) {
                    result = "Vui lòng nhập đầy đủ thông tin!"
                    color = Color.Red
                } else if (ageValue == null || ageValue < 0) {
                    result = "Tuổi không hợp lệ!"
                    color = Color.Red
                } else {
                    result = when {
                        ageValue < 2 -> "👶 ${name.text} là em bé (<2)"
                        ageValue in 2..6 -> "🧒 ${name.text} là trẻ em (2-6)"
                        ageValue in 7..65 -> "🧑 ${name.text} là người lớn (7-65)"
                        else -> "👴 ${name.text} là người già (>65)"
                    }
                    color = Color(0xFF2E7D32)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
        ) {
            Text("Kiểm tra")
        }

        Spacer(Modifier.height(16.dp))

        if (result.isNotEmpty()) {
            Text(
                text = result,
                color = color,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}