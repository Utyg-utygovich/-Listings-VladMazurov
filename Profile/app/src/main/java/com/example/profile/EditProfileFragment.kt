package com.example.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.profile.databinding.FragmentEditProfileBinding

class EditProfileFragment : Fragment(R.layout.fragment_edit_profile) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentEditProfileBinding.bind(view)

        // Поля заполнены текущими данными
        binding.etName.setText(ProfileData.name)
        binding.etStatus.setText(ProfileData.status)

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etName.error = "Имя не может быть пустым"
            } else {
                ProfileData.name = name
                ProfileData.status = binding.etStatus.text.toString().trim()
                Toast.makeText(requireContext(), "Сохранено", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp() // вернуться назад, к профилю
            }
        }

        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}