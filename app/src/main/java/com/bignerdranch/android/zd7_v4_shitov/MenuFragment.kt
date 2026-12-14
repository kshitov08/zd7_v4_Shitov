package com.bignerdranch.android.zd7_v4_shitov

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class MenuFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_menu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnMyBooks = view.findViewById<Button>(R.id.btnMyBooks)
        val tvWelcome = view.findViewById<TextView>(R.id.tvWelcome)
        val tvRole = view.findViewById<TextView>(R.id.tvRole)
        val btnBooks = view.findViewById<Button>(R.id.btnBooks)
        val btnReaders = view.findViewById<Button>(R.id.btnReaders)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        val prefs = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val savedRole = prefs.getString("role", "Студент") ?: "Студент"
        val savedEmail = prefs.getString("email", "Пользователь") ?: "Пользователь"

        tvWelcome.text = "Привет, $savedEmail!"
        tvRole.text = "Ваша роль: $savedRole"

        when (savedRole) {
            "Библиотекарь" -> {
                btnReaders.visibility = View.VISIBLE
                btnMyBooks.visibility = View.GONE
            }
            "Преподаватель" -> {
                btnReaders.visibility = View.VISIBLE
                btnMyBooks.visibility = View.VISIBLE
            }
            "Студент" -> {
                btnReaders.visibility = View.GONE
                btnMyBooks.visibility = View.VISIBLE
            }
        }
        btnReaders.setOnClickListener {
            (activity as? MainActivity)?.goToReaders()
        }

        btnMyBooks.setOnClickListener {
            (activity as? MainActivity)?.goToMyBooks()
        }

        btnBooks.setOnClickListener {
            (activity as? MainActivity)?.goToBookList()
        }

        btnLogout.setOnClickListener {

            prefs.edit().remove("email").remove("password").remove("role").apply()

            // Или можно использовать флаг isLoggedIn = false
            (activity as? MainActivity)?.goToLogin()
        }
    }
}