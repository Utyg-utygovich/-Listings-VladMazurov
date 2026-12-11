package com.example.profile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.profile.databinding.FragmentProfileBinding
class ProfileFragment : Fragment(R.layout.fragment_profile) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentProfileBinding.bind(view)
        binding.tvName.text = ProfileData.name
        binding.tvStatus.text = ProfileData.status

        binding.btnEdit.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_edit)
        }
    }
}