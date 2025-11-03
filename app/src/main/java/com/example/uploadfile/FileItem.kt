package com.example.uploadfile

data class FileItem(
    val id: String = "",
    val fileName: String = "",
    val url: String = "",
    val uploadedBy: String = "",
    val uploadedPhone: String = "",
    val privacy: String = "",
    val sharedWith: List<String> = emptyList(),
    val timestamp: Long = 0L
)
