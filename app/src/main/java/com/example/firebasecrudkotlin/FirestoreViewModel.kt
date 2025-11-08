// FirestoreViewModel.kt
package com.example.firebasecrudkotlin

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.firebasecrudkotlin.Student



class FirestoreViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students

    init {
        loadStudents()
    }

    fun loadStudents() {
        db.collection("students").addSnapshotListener { snapshot, _ ->
            val list = snapshot?.documents?.map { doc ->
                Student(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    age = (doc.getLong("age") ?: 0).toInt(),
                    imageUrl = doc.getString("imageUrl") ?: ""
                )
            } ?: emptyList()
            _students.value = list
        }
    }

    fun addStudent(name: String, age: Int, imageUrl: String) {
        val student = hashMapOf(
            "name" to name,
            "age" to age,
            "imageUrl" to imageUrl
        )
        db.collection("students").add(student)
    }

    fun updateStudent(id: String, name: String, age: Int) {
        db.collection("students").document(id).update(
            mapOf(
                "name" to name,
                "age" to age
            )
        )
    }

    fun deleteStudent(id: String) {
        db.collection("students").document(id).delete()
    }

    fun uploadImageToFirebase(uri: Uri, onSuccess: (String) -> Unit) {
        val fileRef = storage.reference.child("student_images/${System.currentTimeMillis()}.jpg")
        fileRef.putFile(uri)
            .addOnSuccessListener {
                fileRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    onSuccess(downloadUri.toString())
                }
            }
    }
}
