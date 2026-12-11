package com.example.passwords

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.passwords.databinding.ItemPasswordBinding
class PasswordAdapter(
    private val onCopy: (PasswordEntry) -> Unit,
    private val onDelete: (PasswordEntry) -> Unit
) : ListAdapter<PasswordEntry, PasswordAdapter.PasswordViewHolder>(DiffCallback) {
    // id записей, у которых сейчас показан пароль
    private val shownIds = mutableSetOf<Int>()
    class PasswordViewHolder(val binding: ItemPasswordBinding) :
        RecyclerView.ViewHolder(binding.root)
    object DiffCallback : DiffUtil.ItemCallback<PasswordEntry>() {
        override fun areItemsTheSame(oldItem: PasswordEntry, newItem:
        PasswordEntry): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: PasswordEntry, newItem:
        PasswordEntry): Boolean {
            return oldItem == newItem
        }
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            PasswordViewHolder {
        val binding =
            ItemPasswordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PasswordViewHolder(binding)
    }
    override fun onBindViewHolder(holder: PasswordViewHolder, position: Int) {
        val entry = getItem(position)
        val b = holder.binding
        b.tvSite.text = entry.site
        b.tvLogin.text = entry.login
        b.tvLogin.isVisible = entry.login.isNotEmpty()
// Расшифровываем, только если пользователь попросил показать
        b.tvPassword.text = if (entry.id in shownIds)
            Crypto.decrypt(entry.encrypted) else "••••••••"
        b.btnShow.setOnClickListener {
            if (entry.id in shownIds) shownIds.remove(entry.id) else
                shownIds.add(entry.id)
            notifyItemChanged(holder.bindingAdapterPosition)
        }
        b.btnCopy.setOnClickListener { onCopy(entry) }
        b.root.setOnLongClickListener {
            onDelete(entry)
            true
        }
    }
}