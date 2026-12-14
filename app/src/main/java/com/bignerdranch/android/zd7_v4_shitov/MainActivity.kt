package com.bignerdranch.android.zd7_v4_shitov

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.bignerdranch.android.zd7_v4_shitov.ui.BookListFragment
import com.bignerdranch.android.zd7_v4_shitov.ui.BookDetailFragment
import com.bignerdranch.android.zd7_v4_shitov.data.Book

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            goToLogin()
        }
    }

    fun goToReaders() = replaceFragment(ReadersFragment(), true)
    fun goToMyBooks() = replaceFragment(MyBooksFragment(), true)
    fun goToLogin() = replaceFragment(LoginFragment(), false)
    fun goToMenu() = replaceFragment(MenuFragment(), false)
    fun goToBookList() = replaceFragment(BookListFragment(), true)

    fun goToReaderDetail(email: String) {
        val fragment = ReaderDetailFragment()
        val bundle = Bundle().apply { putString("READER_EMAIL", email) }
        fragment.arguments = bundle
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    fun goToBookDetail(book: Book) {
        val fragment = BookDetailFragment()
        val bundle = Bundle().apply {
            putString("BOOK_TITLE", book.title)
            putString("BOOK_AUTHOR", book.author)
            putString("BOOK_DESC", book.description)
            putString("BOOK_IMAGE", book.imageUrl)
            putString("BOOK_YEAR", book.year)
            putString("BOOK_SECTION", book.section)
        }
        fragment.arguments = bundle

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
    private fun replaceFragment(fragment: Fragment, addToBackStack: Boolean) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}