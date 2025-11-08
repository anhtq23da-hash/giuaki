// MainActivity.kt
package com.example.firebasecrudkotlin

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.firebasecrudkotlin.ui.theme.FirebaseCrudKotlinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FirebaseCrudKotlinTheme {
                StudentScreen()
            }
        }
    }
}

@Composable
fun StudentScreen(viewModel: FirestoreViewModel = viewModel()) {
    val students by viewModel.students.collectAsState()
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📚 Quản lý sinh viên", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Tên") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Tuổi") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { launcher.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📷 Chọn ảnh")
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                if (name.isNotBlank() && age.isNotBlank() && selectedImageUri != null) {
                    viewModel.uploadImageToFirebase(selectedImageUri!!) { url ->
                        viewModel.addStudent(name, age.toInt(), url)
                        name = ""
                        age = ""
                        selectedImageUri = null
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("➕ Thêm sinh viên")
        }

        Spacer(Modifier.height(24.dp))

        LazyColumn {
            items(students) { student ->
                var editing by remember { mutableStateOf(false) }
                var newName by remember { mutableStateOf(student.name) }
                var newAge by remember { mutableStateOf(student.age.toString()) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        if (editing) {
                            OutlinedTextField(
                                value = newName,
                                onValueChange = { newName = it },
                                label = { Text("Tên") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newAge,
                                onValueChange = { newAge = it },
                                label = { Text("Tuổi") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Button(onClick = {
                                    viewModel.updateStudent(student.id, newName, newAge.toInt())
                                    editing = false
                                }) {
                                    Text("💾 Lưu")
                                }
                                OutlinedButton(onClick = { editing = false }) {
                                    Text("Hủy")
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = student.imageUrl,
                                    contentDescription = student.name,
                                    modifier = Modifier.size(80.dp),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("👤 Tên: ${student.name}")
                                    Text("🎂 Tuổi: ${student.age}")
                                }
                            }

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(onClick = { editing = true }) {
                                    Text("✏️ Sửa")
                                }
                                Button(onClick = {
                                    viewModel.deleteStudent(student.id)
                                }) {
                                    Text("❌ Xóa")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
