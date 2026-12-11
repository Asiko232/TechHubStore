package com.asylan.techhub.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.asylan.techhub.R
import com.asylan.techhub.data.model.ProductEntity
import com.asylan.techhub.databinding.FragmentProductDetailBinding
import com.asylan.techhub.ui.home.HomeViewModel
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch

class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private var currentProduct: ProductEntity? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val productId = arguments?.getInt("productId") ?: 1

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        lifecycleScope.launch {
            val product = viewModel.repository.getProductById(productId)
            if (product != null) {
                currentProduct = product
                bindProduct(product)
            }
        }
    }

    private fun bindProduct(product: ProductEntity) {
        binding.tvTitle.text = product.title
        binding.tvCategory.text = product.category
        binding.tvPrice.text = String.format("%,.0f ₸", product.price).replace(',', ' ')
        binding.tvRating.text = "${product.rating} (${product.reviewsCount} отзывов)"
        binding.tvDescription.text = product.description
        binding.tvSpecs.text = product.specs

        Glide.with(requireContext())
            .load(product.imageUrl)
            .placeholder(R.drawable.ic_tech_logo)
            .error(R.drawable.ic_tech_logo)
            .fallback(R.drawable.ic_tech_logo)
            .into(binding.ivProduct)

        updateFavoriteIcon(product.isFavorite)

        binding.btnFavorite.setOnClickListener {
            viewModel.toggleFavorite(product.id)
            product.isFavorite = !product.isFavorite
            updateFavoriteIcon(product.isFavorite)
        }

        binding.btnAddToCart.setOnClickListener {
            viewModel.addToCart(product)
            Toast.makeText(requireContext(), "${product.title} добавлен в корзину!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateFavoriteIcon(isFav: Boolean) {
        val favoriteTint = if (isFav) {
            ContextCompat.getColor(requireContext(), R.color.red_delete)
        } else {
            ContextCompat.getColor(requireContext(), R.color.text_secondary)
        }
        binding.btnFavorite.setColorFilter(favoriteTint)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
