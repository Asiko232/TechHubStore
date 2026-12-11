package com.asylan.techhub.ui.auth

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.asylan.techhub.R
import com.asylan.techhub.databinding.FragmentAuthBinding

class AuthFragment : Fragment() {

    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!

    private var isSignUpMode = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvToggleMode.setOnClickListener {
            isSignUpMode = !isSignUpMode
            if (isSignUpMode) {
                binding.tilName.visibility = View.VISIBLE
                binding.btnAction.text = "Зарегистрироваться"
                binding.tvToggleMode.text = "Уже есть аккаунт? Войти"
            } else {
                binding.tilName.visibility = View.GONE
                binding.btnAction.text = "Войти"
                binding.tvToggleMode.text = "Нет аккаунта? Зарегистрироваться"
            }
        }

        binding.btnAction.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString()?.trim().orEmpty()
            val name = binding.etName.text?.toString()?.trim().orEmpty()

            if (email.isEmpty() || password.isEmpty() || (isSignUpMode && name.isEmpty())) {
                Toast.makeText(requireContext(), "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginUser(if (isSignUpMode) name else "Пользователь", email)
        }

        binding.btnGuest.setOnClickListener {
            loginUser("Гость", "guest@technohub.kz")
        }
    }

    private fun loginUser(userName: String, userEmail: String) {
        val prefs = requireContext().getSharedPreferences("techhub_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("user_name", userName)
            .putString("user_email", userEmail)
            .apply()

        findNavController().navigate(R.id.action_auth_to_home)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
