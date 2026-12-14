package com.bignerdranch.android.zd7_v4_shitov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.zd7_v4_shitov.R
import com.bignerdranch.android.zd7_v4_shitov.data.AppDatabase
import java.text.SimpleDateFormat
import java.util.*

class ReaderDetailFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_reader_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val email = arguments?.getString("READER_EMAIL") ?: ""
        val tvReaderEmail = view.findViewById<TextView>(R.id.tvReaderEmail)
        val rvReaderBooks = view.findViewById<RecyclerView>(R.id.rvReaderBooks)
        val btnDeleteReader = view.findViewById<Button>(R.id.btnDeleteReader)
        val btnBack = view.findViewById<Button>(R.id.btnBack)
        val btnBlockReader = view.findViewById<Button>(R.id.btnBlockReader)

        val prefs = requireContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        val role = prefs.getString("role", "Студент")

        if (role != "Библиотекарь") {
            btnDeleteReader.visibility = View.GONE
            btnBlockReader.visibility = View.GONE
        }

        tvReaderEmail.text = "Читатель: $email"
        rvReaderBooks.layoutManager = LinearLayoutManager(requireContext())

        val db = AppDatabase.getDatabase(requireContext())

        val blockedPrefs = prefs.getString("blocked_users", "") ?: ""
        val blockedList = blockedPrefs.split(",").map { it.trim() }

        if (blockedList.contains(email)) {
            btnBlockReader.text = "Разблокировать читателя"
            btnBlockReader.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4CAF50")) // Зеленый
        } else {
            btnBlockReader.text = "Заблокировать читателя"
            btnBlockReader.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FF9800")) // Оранжевый
        }

        val loans = db.dao().getLoansByUser(email)
        val bookTitles = mutableListOf<String>()
        for (loan in loans) {
            val book = db.dao().getBookById(loan.bookId)
            val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            val date = sdf.format(Date(loan.issueDate))
            bookTitles.add("📚 ${book?.author ?: "Автор неизвестен"} (${book?.title ?: "Название неизвестно"})\n🕒 Взята: $date")
        }

        rvReaderBooks.adapter = BooksListAdapter(bookTitles)

        btnBack.setOnClickListener {
            activity?.supportFragmentManager?.popBackStack()
        }

        btnDeleteReader.setOnClickListener {
            db.dao().deleteLoansByUser(email)
            Toast.makeText(requireContext(), "История читателя $email удалена", Toast.LENGTH_SHORT).show()
            activity?.supportFragmentManager?.popBackStack()
        }

        btnBlockReader.setOnClickListener {
            val currentBlocked = prefs.getString("blocked_users", "") ?: ""
            val currentList = currentBlocked.split(",").map { it.trim() }.toMutableList()

            if (currentList.contains(email)) {
                currentList.remove(email)
                val updated = currentList.joinToString(",")
                prefs.edit().putString("blocked_users", updated).apply()

                btnBlockReader.text = "Заблокировать читателя"
                btnBlockReader.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FF9800"))
                Toast.makeText(requireContext(), "Читатель разблокирован", Toast.LENGTH_SHORT).show()
            } else {
                currentList.add(email)
                val updated = currentList.joinToString(",")
                prefs.edit().putString("blocked_users", updated).apply()

                btnBlockReader.text = "Разблокировать читателя"
                btnBlockReader.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4CAF50"))
                Toast.makeText(requireContext(), "Читатель заблокирован", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

class BooksListAdapter(private val items: List<String>) : RecyclerView.Adapter<BooksListAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvItem: TextView = view.findViewById(android.R.id.text1)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvItem.text = items[position]
        holder.tvItem.textSize = 14f
        holder.tvItem.setPadding(8, 8, 8, 8)
    }
    override fun getItemCount() = items.size
}