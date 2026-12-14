package com.bignerdranch.android.zd7_v4_shitov.data

import androidx.room.*

@Dao
interface AppDao {
    @Query("SELECT * FROM books")
    fun getAllBooks(): List<Book>

    @Query("SELECT bookId FROM loans WHERE readerEmail = :email")
    fun getBookIdsByUser(email: String): List<Int>

    @Query("SELECT * FROM books WHERE id = :id")
    fun getBookById(id: Int): Book?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBook(book: Book): Long

    @Query("SELECT DISTINCT readerEmail FROM loans")
    fun getAllReadersEmails(): List<String>


    @Query("DELETE FROM loans WHERE readerEmail = :email")
    fun deleteLoansByUser(email: String)
    @Query("SELECT * FROM loans WHERE readerEmail = :email")
    fun getLoansByUser(email: String): List<Loan>


    @Query("""
        SELECT books.title, loans.readerEmail, loans.issueDate, loans.returnDate 
        FROM loans 
        INNER JOIN books ON loans.bookId = books.id
    """)
    fun getAllLoansWithBooks(): List<LoanWithBook>

    @Update
    fun updateBook(book: Book)

    @Delete
    fun deleteBook(book: Book)

    @Query("SELECT * FROM readers")
    fun getAllReaders(): List<Reader>

    @Insert
    fun insertReader(reader: Reader)

    @Insert
    fun insertLoan(loan: Loan)
}