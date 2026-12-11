package com.asylan.techhub.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.asylan.techhub.data.model.OrderEntity
import com.asylan.techhub.databinding.ItemOrderBinding

class OrderAdapter : ListAdapter<OrderEntity, OrderAdapter.OrderViewHolder>(OrderDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class OrderViewHolder(private val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(order: OrderEntity) {
            binding.tvOrderId.text = "Заказ #${order.orderId}"
            binding.tvOrderDate.text = order.orderDate
            binding.tvItemsSummary.text = order.itemsSummary
            binding.tvStatus.text = order.status
            binding.tvTotalPrice.text = String.format("%,.0f ₸", order.totalPrice).replace(',', ' ')
        }
    }

    class OrderDiffCallback : DiffUtil.ItemCallback<OrderEntity>() {
        override fun areItemsTheSame(oldItem: OrderEntity, newItem: OrderEntity): Boolean =
            oldItem.orderId == newItem.orderId

        override fun areContentsTheSame(oldItem: OrderEntity, newItem: OrderEntity): Boolean =
            oldItem == newItem
    }
}
