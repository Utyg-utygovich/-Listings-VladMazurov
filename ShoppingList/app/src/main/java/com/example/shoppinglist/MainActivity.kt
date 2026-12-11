package com.example.shopping
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shoppinglist.ShoppingAdapter
import com.example.shoppinglist.ShoppingItem
import com.example.shoppinglist.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val items = mutableListOf<ShoppingItem>() // наш список покупок
    private var nextId = 1L // id для следующей покупки
// Адаптер получает две функции-лямбды: что делать при нажатии на галочку и на корзину
    private val adapter = ShoppingAdapter(
    onToggle = { item -> toggleItem(item) },
    onDelete = { item -> deleteItem(item) }
)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                systemBars.bottom)
            insets
        }
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adapter
        binding.btnAdd.setOnClickListener {
            val name = binding.etItem.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(this, "Введи название", Toast.LENGTH_SHORT).show()
            } else {
                items.add(ShoppingItem(nextId, name, false))
                nextId++
                binding.etItem.text.clear()
                updateList()
            }
        }
        binding.btnClearBought.setOnClickListener {
            items.removeAll { it.bought }
            updateList()
        }
        updateList()
    }

    private fun toggleItem(item: ShoppingItem) {
        val index = items.indexOf(item)
        // copy — новый объект, в котором поменяли только одно свойство
        items[index] = item.copy(bought = !item.bought)
        updateList()
    }
    private fun deleteItem(item: ShoppingItem) {
        items.remove(item)
        updateList()
    }
    // Показать актуальный список и статистику
    private fun updateList() {
        adapter.submitList(items.toList())
        binding.tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else
            View.GONE
        val boughtCount = items.count { it.bought }
        binding.tvStats.text = "Куплено $boughtCount из ${items.size}"
    }
}