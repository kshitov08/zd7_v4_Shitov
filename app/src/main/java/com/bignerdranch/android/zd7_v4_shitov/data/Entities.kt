package com.bignerdranch.android.zd7_v4_shitov.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String,
    val section: String,
    val imageUrl: String,
    val isElectronic: Boolean,
    val description: String = "",
    val year: String = ""
)

@Entity(tableName = "readers")
data class Reader(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val role: String
)

data class LoanWithBook(
    val title: String,
    val readerEmail: String,
    val issueDate: Long,
    val returnDate: Long
)

@Entity(tableName = "loans")
data class Loan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookId: Int,
    val readerEmail: String,
    val issueDate: Long,
    val returnDate: Long,
    val penalty: Double = 0.0
)