package com.example.shoppinglist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shoppinglist.databinding.ItemShoppingBinding

// ListAdapter сам хранит список и сам решает, какие строки обновить
class ShoppingAdapter(
    private val onToggle: (ShoppingItem) -> Unit, // что делать при нажатии на галочку
    private val onDelete: (ShoppingItem) -> Unit // что делать при нажатии на корзину
) : ListAdapter<ShoppingItem, ShoppingAdapter.ItemViewHolder>(DiffCallback) {
    class ItemViewHolder(val binding: ItemShoppingBinding) :
        RecyclerView.ViewHolder(binding.root)
    // Как понять, что элемент «тот же самый» и что его содержимое не изменилось
    object DiffCallback : DiffUtil.ItemCallback<ShoppingItem>() {
        override fun areItemsTheSame(oldItem: ShoppingItem, newItem:
        ShoppingItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ShoppingItem, newItem:
        ShoppingItem): Boolean {
            return oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            ItemViewHolder {
        val binding =
            ItemShoppingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.tvName.text = item.name
        holder.binding.cbBought.isChecked = item.bought
// Купленное — бледнее
        holder.binding.tvName.alpha = if (item.bought) 0.4f else 1f
        holder.binding.cbBought.setOnClickListener { onToggle(item) }
        holder.binding.btnDelete.setOnClickListener { onDelete(item) }
    }
}