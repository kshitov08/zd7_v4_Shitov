package com.bignerdranch.android.zd7_v4_shitov.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bignerdranch.android.zd7_v4_shitov.MainActivity
import com.bignerdranch.android.zd7_v4_shitov.R
import com.bignerdranch.android.zd7_v4_shitov.data.AppDatabase
import com.bignerdranch.android.zd7_v4_shitov.data.Book
import com.bignerdranch.android.zd7_v4_shitov.data.Loan
import com.squareup.picasso.Picasso

class BookDetailFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_book_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bookTitle = arguments?.getString("BOOK_TITLE") ?: "Без названия"
        val bookAuthor = arguments?.getString("BOOK_AUTHOR") ?: "Неизвестен"
        val bookDesc = arguments?.getString("BOOK_DESC") ?: "Описание отсутствует"
        val bookImage = arguments?.getString("BOOK_IMAGE") ?: ""
        val bookYear = arguments?.getString("BOOK_YEAR") ?: "Год неизвестен"
        val bookSection = arguments?.getString("BOOK_SECTION") ?: "Разное"

        // Находим элементы на экране
        val tvTitle = view.findViewById<TextView>(R.id.tvDetailTitle)
        val tvAuthor = view.findViewById<TextView>(R.id.tvDetailAuthor)
        val tvDesc = view.findViewById<TextView>(R.id.tvDetailDescription)
        val tvYear = view.findViewById<TextView>(R.id.tvDetailYear)
        val tvSection = view.findViewById<TextView>(R.id.tvDetailSection)
        val imgCover = view.findViewById<ImageView>(R.id.imgDetailCover)
        val btnTake = view.findViewById<Button>(R.id.btnTakeBook)
        val btnBack = view.findViewById<Button>(R.id.btnBack)
        val btnDelete = view.findViewById<Button>(R.id.btnDeleteBook)

        tvTitle.text = bookTitle
        tvAuthor.text = bookAuthor
        tvDesc.text = bookDesc
        tvYear.text = "Год: $bookYear"
        tvSection.text = "Жанр: $bookSection"

        if (bookImage.isEmpty()) {
            imgCover.setImageResource(android.R.drawable.ic_menu_gallery)
        } else {
            Picasso.get()
                .load(bookImage)
                .error(android.R.drawable.ic_menu_gallery)
                .into(imgCover)
        }

        val prefs = requireContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        val role = prefs.getString("role", "Студент")

        if (role == "Библиотекарь") {
            btnDelete.visibility = View.VISIBLE
        } else {
            btnDelete.visibility = View.GONE
        }

        btnBack.setOnClickListener {
            activity?.supportFragmentManager?.popBackStack()
        }

        //Кнопка "Взять книгу"
        btnTake.setOnClickListener {
            val db = AppDatabase.getDatabase(requireContext())

            //Получаем Email текущего пользователя
            val prefs = requireContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
            val currentUserEmail = prefs.getString("email", "") ?: ""
            if (currentUserEmail.isEmpty()) {
                Toast.makeText(requireContext(), "Ошибка: Вы не авторизованы!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Сохраняем книгу в общую базу
            val newBook = Book(
                title = bookTitle,
                author = bookAuthor,
                section = bookSection,
                imageUrl = bookImage,
                isElectronic = true,
                description = bookDesc,
                year = bookYear
            )
            val insertedId = db.dao().insertBook(newBook)

            // Создаем запись о выдаче с привязкой к Email
            val loan = Loan(
                bookId = insertedId.toInt(), // ID только что добавленной книги
                readerEmail = currentUserEmail, // <-- ПРИВЯЗКА К ПОЛЬЗОВАТЕЛЮ
                issueDate = System.currentTimeMillis(),
                returnDate = System.currentTimeMillis() + 14 * 24 * 60 * 60 * 1000L
            )
            db.dao().insertLoan(loan)

            Toast.makeText(requireContext(), "Книга взята! Возврат через 14 дней.", Toast.LENGTH_LONG).show()
        }

        btnDelete.setOnClickListener {
            Toast.makeText(requireContext(), "Книга удалена из базы", Toast.LENGTH_SHORT).show()
        }
    }
}