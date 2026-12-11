package com.asylan.techhub.ui.profile

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.asylan.techhub.R
import com.asylan.techhub.databinding.DialogEditProfileBinding
import com.asylan.techhub.databinding.FragmentProfileBinding
import com.asylan.techhub.ui.home.HomeViewModel
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var orderAdapter: OrderAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadProfileData()
        setupOrdersRecyclerView()
        observeOrders()

        binding.btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        binding.cardAbout.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_about)
        }

        binding.btnLogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }
    }

    private fun loadProfileData() {
        val prefs = requireContext().getSharedPreferences("techhub_prefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("user_name", "Әлібекұлы Асылан") ?: "Әлібекұлы Асылан"
        val userEmail = prefs.getString("user_email", "asylan@satbayev.university") ?: "asylan@satbayev.university"
        val userAddress = prefs.getString("user_address", "Алматы, Кабанбай Батыра 15") ?: "Алматы, Кабанбай Батыра 15"

        binding.tvUserName.text = userName
        binding.tvUserEmail.text = userEmail
        binding.tvUserAddress.text = "📍 Доставка: $userAddress"
    }

    private fun showEditProfileDialog() {
        val prefs = requireContext().getSharedPreferences("techhub_prefs", Context.MODE_PRIVATE)
        val currentName = prefs.getString("user_name", "Әлібекұлы Асылан") ?: ""
        val currentEmail = prefs.getString("user_email", "asylan@satbayev.university") ?: ""
        val currentAddress = prefs.getString("user_address", "Алматы, Кабанбай Батыра 15") ?: ""

        val dialogBinding = DialogEditProfileBinding.inflate(layoutInflater)
        dialogBinding.etEditName.setText(currentName)
        dialogBinding.etEditEmail.setText(currentEmail)
        dialogBinding.etEditAddress.setText(currentAddress)

        AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .setPositiveButton("Сохранить") { _, _ ->
                val newName = dialogBinding.etEditName.text?.toString()?.trim().orEmpty()
                val newEmail = dialogBinding.etEditEmail.text?.toString()?.trim().orEmpty()
                val newAddress = dialogBinding.etEditAddress.text?.toString()?.trim().orEmpty()
                val newPassword = dialogBinding.etEditPassword.text?.toString()?.trim().orEmpty()

                if (newName.isNotEmpty() && newEmail.isNotEmpty()) {
                    val editor = prefs.edit()
                        .putString("user_name", newName)
                        .putString("user_email", newEmail)
                        .putString("user_address", newAddress)

                    if (newPassword.isNotEmpty()) {
                        editor.putString("user_password", newPassword)
                    }

                    editor.apply()
                    loadProfileData()
                    Toast.makeText(requireContext(), "Данные профиля и пароль успешно обновлены!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Имя и Email не могут быть пустыми", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Выход из аккаунта")
            .setMessage("Вы действительно хотите выйти из своего аккаунта?")
            .setPositiveButton("Да, выйти") { _, _ ->
                val prefs = requireContext().getSharedPreferences("techhub_prefs", Context.MODE_PRIVATE)
                prefs.edit().clear().apply()
                findNavController().navigate(R.id.action_profile_to_auth)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun setupOrdersRecyclerView() {
        orderAdapter = OrderAdapter()
        binding.rvOrders.adapter = orderAdapter
    }

    private fun observeOrders() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.repository.orders.collect { orders ->
                    orderAdapter.submitList(orders)
                    if (orders.isEmpty()) {
                        binding.tvNoOrders.visibility = View.VISIBLE
                        binding.rvOrders.visibility = View.GONE
                    } else {
                        binding.tvNoOrders.visibility = View.GONE
                        binding.rvOrders.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
