package com.asylan.techhub.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.asylan.techhub.R
import com.asylan.techhub.data.model.CartItemEntity
import com.asylan.techhub.databinding.ItemCartBinding
import com.bumptech.glide.Glide

class CartAdapter(
    private val onQuantityChanged: (CartItemEntity, Int) -> Unit,
    private val onDeleteItem: (CartItemEntity) -> Unit
) : ListAdapter<CartItemEntity, CartAdapter.CartViewHolder>(CartDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItemEntity) {
            binding.tvTitle.text = item.title
            binding.tvPrice.text = String.format("%,.0f ₸", item.price * item.quantity).replace(',', ' ')
            binding.tvQuantity.text = item.quantity.toString()

            Glide.with(binding.ivProduct.context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_tech_logo)
                .error(R.drawable.ic_tech_logo)
                .fallback(R.drawable.ic_tech_logo)
                .into(binding.ivProduct)

            binding.btnMinus.setOnClickListener {
                onQuantityChanged(item, item.quantity - 1)
            }

            binding.btnPlus.setOnClickListener {
                onQuantityChanged(item, item.quantity + 1)
            }

            binding.btnDelete.setOnClickListener {
                onDeleteItem(item)
            }
        }
    }

    class CartDiffCallback : DiffUtil.ItemCallback<CartItemEntity>() {
        override fun areItemsTheSame(oldItem: CartItemEntity, newItem: CartItemEntity): Boolean =
            oldItem.productId == newItem.productId

        override fun areContentsTheSame(oldItem: CartItemEntity, newItem: CartItemEntity): Boolean =
            oldItem == newItem
    }
}
