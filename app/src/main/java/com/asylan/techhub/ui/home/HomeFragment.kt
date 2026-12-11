package com.asylan.techhub.ui.home

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import androidx.navigation.fragment.findNavController
import com.asylan.techhub.R
import com.asylan.techhub.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var productAdapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupCategories()
        setupSorting()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            onItemClick = { product ->
                val bundle = Bundle().apply {
                    putInt("productId", product.id)
                }
                findNavController().navigate(R.id.action_home_to_productDetail, bundle)
            },
            onFavoriteClick = { product ->
                viewModel.toggleFavorite(product.id)
            },
            onAddToCartClick = { product ->
                viewModel.addToCart(product)
                Toast.makeText(requireContext(), "${product.title} добавлен в корзину", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvProducts.adapter = productAdapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupCategories() {
        binding.cgCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val category = when (checkedIds.first()) {
                R.id.chip_smartphones -> "Смартфоны"
                R.id.chip_laptops -> "Ноутбуки"
                R.id.chip_audio -> "Аудио"
                R.id.chip_watches -> "Часы"
                R.id.chip_accessories -> "Аксессуары"
                else -> "Все"
            }
            viewModel.setCategory(category)
        }
    }

    private fun setupSorting() {
        binding.btnSort.setOnClickListener {
            val options = arrayOf("По умолчанию", "Сначала дешевые", "Сначала дорогие", "По рейтингу")
            AlertDialog.Builder(requireContext())
                .setTitle("Сортировка товаров")
                .setItems(options) { _, which ->
                    val sortOption = when (which) {
                        1 -> SortOption.PRICE_LOW_TO_HIGH
                        2 -> SortOption.PRICE_HIGH_TO_LOW
                        3 -> SortOption.RATING
                        else -> SortOption.DEFAULT
                    }
                    viewModel.setSortOption(sortOption)
                    binding.btnSort.text = options[which]
                }
                .show()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.products.collect { productList ->
                    productAdapter.submitList(productList)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
