package com.study.journalapp.security

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.study.journalapp.R
import com.study.journalapp.databinding.FragmentLockBinding
import kotlinx.coroutines.launch

class LockFragment : Fragment() {
    private var _binding: FragmentLockBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LockViewModel by viewModels {
        LockViewModelFactory(
            PinManager(requireContext().getSharedPreferences("security", Context.MODE_PRIVATE))
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentLockBinding.inflate(inflater, container, false)
        val view = binding.root

        fun submit() {
            viewModel.onSubmit(binding.pinInput.text.toString())
            binding.pinInput.text?.clear()
        }
        binding.submitButton.setOnClickListener { submit() }
        binding.pinInput.setOnEditorActionListener { _, _, _ -> submit(); true }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.mode.collect {
                        binding.lockTitle.setText(
                            when (it) {
                                LockViewModel.Mode.ENTER -> R.string.pin_title_enter
                                LockViewModel.Mode.SET -> R.string.pin_title_set
                                LockViewModel.Mode.CONFIRM -> R.string.pin_title_confirm
                            }
                        )
                    }
                }
                launch {
                    viewModel.error.collect { binding.pinLayout.error = it?.let(::getString) }
                }
                launch {
                    viewModel.unlocked.collect {
                        findNavController().navigate(R.id.action_lockFragment_to_homeFragment)
                    }
                }
            }
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}