package com.example.contacts

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.contacts.databinding.ItemContactBinding
// Адаптер — «переводчик» между списком данных и RecyclerView
class ContactAdapter(private val contacts: List<Contact>) :
    RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {
    // ViewHolder хранит элементы одной строки списка
    class ContactViewHolder(val binding: ItemContactBinding) :
        RecyclerView.ViewHolder(binding.root)
    // 1. Создать новую строку по макету item_contact.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            ContactViewHolder {
        val binding =
            ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ContactViewHolder(binding)
    }
    // 2. Заполнить строку данными контакта с номером position
    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.binding.tvInitial.text = contact.name.first().toString()
        holder.binding.tvName.text = contact.name
        holder.binding.tvPhone.text = contact.phone
    }
    // 3. Сколько всего строк в списке
    override fun getItemCount(): Int {
        return contacts.size
    }
}