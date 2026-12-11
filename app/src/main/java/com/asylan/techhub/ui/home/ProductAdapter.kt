package com.asylan.techhub.ui.home

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.asylan.techhub.R
import com.asylan.techhub.data.model.ProductEntity
import com.asylan.techhub.databinding.ItemProductBinding
import com.bumptech.glide.Glide

class ProductAdapter(
    private val onItemClick: (ProductEntity) -> Unit,
    private val onFavoriteClick: (ProductEntity) -> Unit,
    private val onAddToCartClick: (ProductEntity) -> Unit
) : ListAdapter<ProductEntity, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(private val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: ProductEntity) {
            binding.tvTitle.text = product.title
            binding.tvCategory.text = product.category
            binding.tvPrice.text = String.format("%,.0f ₸", product.price).replace(',', ' ')
            binding.tvRating.text = "${product.rating} (${product.reviewsCount})"

            if (product.originalPrice > product.price) {
                binding.tvOriginalPrice.visibility = View.VISIBLE
                binding.tvOriginalPrice.text = String.format("%,.0f ₸", product.originalPrice).replace(',', ' ')
                binding.tvOriginalPrice.paintFlags = binding.tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                val discountPercent = (((product.originalPrice - product.price) / product.originalPrice) * 100).toInt()
                binding.tvDiscount.visibility = View.VISIBLE
                binding.tvDiscount.text = "-$discountPercent%"
            } else {
                binding.tvOriginalPrice.visibility = View.GONE
                binding.tvDiscount.visibility = View.GONE
            }

            Glide.with(binding.ivProduct.context)
                .load(product.imageUrl)
                .placeholder(R.drawable.ic_tech_logo)
                .error(R.drawable.ic_tech_logo)
                .fallback(R.drawable.ic_tech_logo)
                .into(binding.ivProduct)

            val favoriteTint = if (product.isFavorite) {
                ContextCompat.getColor(binding.root.context, R.color.red_delete)
            } else {
                ContextCompat.getColor(binding.root.context, R.color.text_secondary)
            }
            binding.btnFavorite.setColorFilter(favoriteTint)

            binding.root.setOnClickListener { onItemClick(product) }
            binding.btnFavorite.setOnClickListener { onFavoriteClick(product) }
            binding.btnAddCart.setOnClickListener { onAddToCartClick(product) }
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<ProductEntity>() {
        override fun areItemsTheSame(oldItem: ProductEntity, newItem: ProductEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ProductEntity, newItem: ProductEntity): Boolean =
            oldItem == newItem
    }
}
