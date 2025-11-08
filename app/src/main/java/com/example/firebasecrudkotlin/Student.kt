package com.example.firebasecrudkotlin

data class Student(
    var id: String = "",      // ✅ đổi val -> var
    var name: String = "",
    var age: Int = 0,
    var imageUrl: String = "" // có thể thêm field này để sau hiển thị ảnh
)
