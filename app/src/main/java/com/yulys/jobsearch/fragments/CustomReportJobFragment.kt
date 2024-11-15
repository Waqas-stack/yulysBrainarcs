package com.yulys.jobsearch.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.yulys.jobsearch.databinding.CustomDialogReportjobBinding

class CustomReportJobFragment : DialogFragment() {

    private var _binding: CustomDialogReportjobBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val ARG_TITLE1 = "arg_title1"
        private const val ARG_TITLE2 = "arg_title2"

        fun newInstance(title1: String, title2: String): CustomReportJobFragment {
            val fragment = CustomReportJobFragment()
            val args = Bundle()
            args.putString(ARG_TITLE1, title1)
            args.putString(ARG_TITLE2, title2)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = CustomDialogReportjobBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set dialog titles
        binding.title1.text = arguments?.getString(ARG_TITLE1)
        binding.title2.text = arguments?.getString(ARG_TITLE2)

        // Set up cancel and confirm button listeners
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnConfirm.setOnClickListener {
            val inputText = binding.editTextField.text.toString()
            val selectedReason = when {
                binding.checkboxOffensive.isChecked -> "offensive"
                binding.checkboxFakeJob.isChecked -> "fake"
                binding.checkboxIncorrectDetails.isChecked -> "incorrect"
                binding.checkboxNotAJob.isChecked -> "selling"
                binding.checkboxOthers.isChecked -> "others"
                else -> ""
            }

            // Check if inputText is not empty and a checkbox is selected
            if (selectedReason.isEmpty()) {
                binding.errorTextView.text = "Please select a reason"
                binding.errorTextView.visibility = View.VISIBLE
            } else  if (selectedReason == "others" && inputText.isEmpty()) {
                binding.editTextField.error = "This field cannot be empty if Others"
            } else {
                // If both fields are valid, proceed with the callback
                (activity as? DialogListener)?.onDialogConfirmed(inputText, selectedReason)
                dismiss()
            }
        }

        setupCheckboxSelection()
    }

    private fun setupCheckboxSelection() {
        val checkboxes = listOf(
            binding.checkboxOffensive,
            binding.checkboxFakeJob,
            binding.checkboxIncorrectDetails,
            binding.checkboxNotAJob,
            binding.checkboxOthers
        )

        for (checkbox in checkboxes) {
            checkbox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    checkboxes.forEach { if (it != checkbox) it.isChecked = false }
                    binding.errorTextView.visibility = View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    interface DialogListener {
        fun onDialogConfirmed(input: String, reason: String)
    }
}
