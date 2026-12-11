package com.example.tabs

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.tabs.databinding.FragmentCounterBinding

class CounterFragment : Fragment(R.layout.fragment_counter) {
    private var count = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentCounterBinding.bind(view)
        binding.tvCount.text = count.toString()
        binding.btnPlus.setOnClickListener {
            count++
            binding.tvCount.text = count.toString()
        }
    }
}