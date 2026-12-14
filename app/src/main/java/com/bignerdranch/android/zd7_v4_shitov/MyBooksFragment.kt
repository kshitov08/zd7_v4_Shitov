package com.bignerdranch.android.zd7_v4_shitov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.zd7_v4_shitov.R
import com.bignerdranch.android.zd7_v4_shitov.data.AppDatabase
import com.bignerdranch.android.zd7_v4_shitov.data.Book
import com.bignerdranch.android.zd7_v4_shitov.ui.BookAdapter

class MyBooksFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_my_books, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvMyBooks = view.findViewById<RecyclerView>(R.id.rvMyBooks)

        val btnBack = view.findViewById<Button>(R.id.btnBack)
        rvMyBooks.layoutManager = LinearLayoutManager(requireContext())

        val db = AppDatabase.getDatabase(requireContext())

        val prefs = requireContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        val currentUserEmail = prefs.getString("email", "") ?: ""

        val myBookIds = db.dao().getBookIdsByUser(currentUserEmail)

        val myBooks = mutableListOf<Book>()
        for (id in myBookIds) {
            val book = db.dao().getBookById(id)
            if (book != null) {
                myBooks.add(book)
            }
        }

        if (myBooks.isEmpty()) {
            Toast.makeText(requireContext(), "Вы еще не взяли ни одной книги", Toast.LENGTH_SHORT).show()
        }

        val adapter = BookAdapter(myBooks) { selectedBook ->
            (activity as? MainActivity)?.goToBookDetail(selectedBook)
        }
        rvMyBooks.adapter = adapter

        btnBack.setOnClickListener {
            activity?.supportFragmentManager?.popBackStack()
        }
    }
}