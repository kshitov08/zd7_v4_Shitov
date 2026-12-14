package com.bignerdranch.android.zd7_v4_shitov

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.bignerdranch.android.zd7_v4_shitov.MainActivity
import com.bignerdranch.android.zd7_v4_shitov.R

class LoginFragment : Fragment() {

    private var isRegisterMode = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = view.findViewById<EditText>(R.id.etConfirmPassword)
        val spinnerRole = view.findViewById<Spinner>(R.id.spinnerRole)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)
        val btnRegisterMode = view.findViewById<Button>(R.id.btnRegisterMode)

        val roles = arrayOf("Библиотекарь", "Преподаватель", "Студент")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRole.adapter = adapter

        val prefs = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

        // Автозаполнение последнего email
        val lastEmail = prefs.getString("last_email", null)
        if (lastEmail != null) {
            etEmail.setText(lastEmail)
        }

        // Переключение режима
        btnRegisterMode.setOnClickListener {
            isRegisterMode = !isRegisterMode
            if (isRegisterMode) {
                etConfirmPassword.visibility = View.VISIBLE
                btnLogin.text = "Зарегистрироваться и войти"
                btnRegisterMode.text = "У меня уже есть аккаунт"
            } else {
                etConfirmPassword.visibility = View.GONE
                btnLogin.text = "Войти"
                btnRegisterMode.text = "Зарегистрироваться"
            }
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val role = spinnerRole.selectedItem.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(), "Неверный формат почты", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isRegisterMode) {
                val confirmPass = etConfirmPassword.text.toString().trim()
                if (password != confirmPass) {
                    Toast.makeText(requireContext(), "Пароли не совпадают", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val registeredEmails = prefs.getString("registered_emails_list", "") ?: ""
                val emailList = registeredEmails.split(",").map { it.trim() }

                if (emailList.contains(email)) {
                    Toast.makeText(requireContext(), "Эта почта уже занята! Войдите или используйте другую.", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                prefs.edit()
                    .putString("user_${email}_password", password)
                    .putString("user_${email}_role", role)
                    .putString("last_email", email)
                    .apply()

                val updatedList = if (registeredEmails.isEmpty()) email else "$registeredEmails,$email"
                prefs.edit().putString("registered_emails_list", updatedList).apply()

                Toast.makeText(requireContext(), "Успешная регистрация как $role", Toast.LENGTH_SHORT).show()

            } else {

                val blockedPrefs = prefs.getString("blocked_users", "") ?: ""
                val blockedList = blockedPrefs.split(",").map { it.trim() }
                if (blockedList.contains(email)) {
                    androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Доступ заблокирован")
                        .setMessage("Ваш аккаунт заблокирован. Обратитесь к библиотекарю.")
                        .setPositiveButton("ОК") { dialog, _ -> dialog.dismiss() }
                        .setCancelable(false)
                        .show()
                    return@setOnClickListener
                }

                val savedPassword = prefs.getString("user_${email}_password", null)

                if (savedPassword == null) {
                    Toast.makeText(requireContext(), "Пользователь с такой почтой не найден. Зарегистрируйтесь!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (password != savedPassword) {
                    Toast.makeText(requireContext(), "Неверный пароль", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val savedRole = prefs.getString("user_${email}_role", "Студент")

                if (role != savedRole) {
                    Toast.makeText(requireContext(), "Эта почта не зарегистрирована для роли '$role'. Выберите роль '$savedRole'.", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                prefs.edit()
                    .putString("role", savedRole)
                    .putString("email", email)
                    .apply()

                Toast.makeText(requireContext(), "Вход выполнен: $savedRole", Toast.LENGTH_SHORT).show()
            }

            (activity as? MainActivity)?.goToMenu()
        }
    }
}