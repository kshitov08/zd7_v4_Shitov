package com.bignerdranch.android.zd7_v4_shitov.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.bignerdranch.android.zd7_v4_shitov.MainActivity
import com.bignerdranch.android.zd7_v4_shitov.R
import com.bignerdranch.android.zd7_v4_shitov.data.Book
import com.google.gson.Gson
import android.widget.ImageView
import android.widget.Spinner
import androidx.constraintlayout.helper.widget.Carousel
import com.squareup.picasso.Picasso

data class BookApiResponse(val items: List<ApiBook>?)
data class ApiBook(val volumeInfo: ApiVolumeInfo?)
data class ApiVolumeInfo(
    val title: String?,
    val authors: List<String>?,
    val categories: List<String>?,
    val imageLinks: ApiImageLinks?,
    val description: String?,
    val publishedDate: String?
)
data class ApiImageLinks(val thumbnail: String?)

class BookListFragment : Fragment() {

    private lateinit var adapter: BookAdapter
    private val booksList = mutableListOf<Book>()

    // Массив жанров (первый элемент — "Все жанры")
    private val genres = arrayOf(
        "Все жанры",
        "Фантастика (fantasy)",
        "Детективы (mystery)",
        "Романы (romance)",
        "Научная литература (science)",
        "История (history)",
        "Детские (juvenile)"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_book_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnSearch = view.findViewById<Button>(R.id.btnSearch)
        val rvBooks = view.findViewById<RecyclerView>(R.id.rvBooks)
        val btnBack = view.findViewById<Button>(R.id.btnBack)
        val spinnerGenre = view.findViewById<Spinner>(R.id.spinnerGenre)

        val spinnerAdapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, genres)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGenre.adapter = spinnerAdapter

        adapter = BookAdapter(booksList) { selectedBook ->
            (activity as? MainActivity)?.goToBookDetail(selectedBook)
        }
        rvBooks.layoutManager = LinearLayoutManager(requireContext())
        rvBooks.adapter = adapter

        btnSearch.setOnClickListener {
            val query = etSearch.text.toString().trim()
            val selectedGenreIndex = spinnerGenre.selectedItemPosition

            if (query.isNotEmpty() || selectedGenreIndex > 0) {
                var finalQuery = query
                if (selectedGenreIndex > 0) {
                    val genreEnglish = genres[selectedGenreIndex].substringAfter("(").substringBefore(")")
                    if (finalQuery.isEmpty()) {
                        finalQuery = "subject:$genreEnglish"
                    } else {
                        finalQuery = "$finalQuery+subject:$genreEnglish"
                    }
                }
                searchBooks(finalQuery)
            } else {
                Toast.makeText(requireContext(), "Введите название или выберите жанр", Toast.LENGTH_SHORT).show()
            }
        }

        btnBack.setOnClickListener {
            activity?.supportFragmentManager?.popBackStack()
        }
    }

    private fun searchBooks(query: String) {
        val url = "https://www.googleapis.com/books/v1/volumes?q=$query&key=AIzaSyAgB6SKfTCWQN72n7ebCEGwCWi2QEbHlxk"
        val queue = Volley.newRequestQueue(requireContext())

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val apiResponse = Gson().fromJson(response, BookApiResponse::class.java)
                    booksList.clear()

                    apiResponse.items?.forEach { apiBook ->
                        val volumeInfo = apiBook.volumeInfo
                        booksList.add(
                            Book(
                                title = volumeInfo?.title ?: "Без названия",
                                author = volumeInfo?.authors?.joinToString(", ") ?: "Неизвестен",
                                section = volumeInfo?.categories?.firstOrNull() ?: "Разное",
                                imageUrl = (volumeInfo?.imageLinks?.thumbnail ?: "").replace("http://", "https://"),
                                isElectronic = true,
                                description = volumeInfo?.description ?: "Описание отсутствует",
                                year = volumeInfo?.publishedDate ?: "Год неизвестен"
                            )
                        )
                    }
                    adapter.notifyDataSetChanged()

                    if (booksList.isEmpty()) {
                        Toast.makeText(requireContext(), "Ничего не найдено", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Ошибка парсинга JSON", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(requireContext(), "Ошибка сети: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        queue.add(stringRequest)
    }
}