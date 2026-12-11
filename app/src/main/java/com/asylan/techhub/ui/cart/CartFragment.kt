package com.asylan.techhub.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.asylan.techhub.data.model.CartItemEntity
import com.asylan.techhub.databinding.FragmentCartBinding
import com.asylan.techhub.ui.home.HomeViewModel
import kotlinx.coroutines.launch

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var cartAdapter: CartAdapter
    private var currentItems: List<CartItemEntity> = emptyList()
    private var subtotalPrice: Double = 0.0
    private var discountPercent: Double = 0.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeCart()
        setupPromoCode()

        binding.btnCheckout.setOnClickListener {
            if (currentItems.isNotEmpty()) {
                showCheckoutDialog()
            }
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onQuantityChanged = { item, newQty ->
                lifecycleScope.launch {
                    viewModel.repository.updateCartQuantity(item.productId, newQty)
                }
            },
            onDeleteItem = { item ->
                lifecycleScope.launch {
                    viewModel.repository.removeFromCart(item.productId)
                }
            }
        )
        binding.rvCart.adapter = cartAdapter
    }

    private fun setupPromoCode() {
        binding.btnApplyPromo.setOnClickListener {
            val code = binding.etPromo.text?.toString()?.trim().orEmpty()
            if (code.equals("TECH2025", ignoreCase = true) || code.equals("STUDENT15", ignoreCase = true)) {
                discountPercent = 0.15
                updatePriceBreakdown()
                Toast.makeText(requireContext(), "Промокод применён! Скидка 15%", Toast.LENGTH_SHORT).show()
            } else if (code.isEmpty()) {
                Toast.makeText(requireContext(), "Введите промокод", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Недействительный промокод. Попробуйте TECH2025", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeCart() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.repository.cartItems.collect { items ->
                    currentItems = items
                    cartAdapter.submitList(items)

                    binding.tvItemsCount.text = "${items.sumOf { it.quantity }} товаров"

                    if (items.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.layoutPromo.visibility = View.GONE
                        binding.cardCheckout.visibility = View.GONE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        binding.layoutPromo.visibility = View.VISIBLE
                        binding.cardCheckout.visibility = View.VISIBLE
                        subtotalPrice = items.sumOf { it.price * it.quantity }
                        updatePriceBreakdown()
                    }
                }
            }
        }
    }

    private fun updatePriceBreakdown() {
        val discountAmount = subtotalPrice * discountPercent
        val finalTotal = subtotalPrice - discountAmount

        binding.tvSubtotalPrice.text = String.format("%,.0f ₸", subtotalPrice).replace(',', ' ')

        if (discountPercent > 0) {
            binding.rowDiscount.visibility = View.VISIBLE
            binding.tvDiscountAmount.text = "-${String.format("%,.0f ₸", discountAmount).replace(',', ' ')}"
        } else {
            binding.rowDiscount.visibility = View.GONE
        }

        binding.tvTotalPrice.text = String.format("%,.0f ₸", finalTotal).replace(',', ' ')
    }

    private fun showCheckoutDialog() {
        val discountAmount = subtotalPrice * discountPercent
        val finalTotal = subtotalPrice - discountAmount

        AlertDialog.Builder(requireContext())
            .setTitle("Подтверждение заказа")
            .setMessage("Оформить заказ на сумму ${String.format("%,.0f ₸", finalTotal).replace(',', ' ')}?")
            .setPositiveButton("Да, оплатить") { _, _ ->
                lifecycleScope.launch {
                    viewModel.repository.placeOrder(currentItems, finalTotal)
                    discountPercent = 0.0
                    binding.etPromo.setText("")
                    Toast.makeText(requireContext(), "Заказ успешно создан! Спасибо за покупку.", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
