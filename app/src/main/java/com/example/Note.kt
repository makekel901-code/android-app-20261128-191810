package com.example

data class Note(
    val id: Long,
    var title: String = "",
    var content: String = "",
    var color: Int = -1,
    var pinned: Boolean = false,
    var archived: Boolean = false,
    var deleted: Boolean = false,
    var createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis()
)