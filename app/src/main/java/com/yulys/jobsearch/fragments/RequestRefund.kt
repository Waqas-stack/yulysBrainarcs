package com.yulys.jobsearch.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.yulys.jobsearch.databinding.FragmentRequestRefundBinding
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.PaymentHistoryViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RequestRefund : BottomSheetDialogFragment() {

    private var _binding: FragmentRequestRefundBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PaymentHistoryViewModel by viewModels()

    private var listener: OnRefundSubmittedListener? = null

    fun setOnRefundSubmittedListener(l: OnRefundSubmittedListener) {
        listener = l
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as? BottomSheetDialog
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val layoutParams = it.layoutParams
            layoutParams.height = (resources.displayMetrics.heightPixels * 0.6).toInt()
            it.layoutParams = layoutParams
        }
        dialog?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRequestRefundBinding.inflate(inflater, container, false)

        val action = arguments?.getString("action")
        val response = arguments?.getString("response")
        binding.tvTitle.text = action

        if (!response.isNullOrEmpty()) {
            binding.btnSubmit.visibility = View.GONE
            binding.etDescription.apply {
                setText(response)

                // Make it read-only
                isFocusable = false
                isClickable = false
                isCursorVisible = false
                isLongClickable = false
                keyListener = null

                // Enable vertical scrolling
                movementMethod = android.text.method.ScrollingMovementMethod()
                isVerticalScrollBarEnabled = true
                overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            }
        }
        else {
            binding.btnSubmit.visibility = View.VISIBLE
        }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = SessionManager(requireContext())
        val token = sessionManager.getValue(SessionManager.tokenKey)
        val paymentHistoryId = arguments?.getString("payment_id")

        binding.btnSubmit.setOnClickListener {
            val description = binding.etDescription.text.toString().trim()
            if (description.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a reason.", Toast.LENGTH_SHORT).show()
            } else {
                if (!token.isNullOrEmpty() && !paymentHistoryId.isNullOrEmpty()) {
                    viewModel.refundRequest(token, paymentHistoryId, description)
                } else {
                    Toast.makeText(requireContext(), "Something went wrong. Try Again!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        initViewModel()
    }

    private fun initViewModel() {
        viewModel.refundResponse.observe(viewLifecycleOwner) { refund ->
            refund?.let {
                val paymentId = arguments?.getString("payment_id")
                paymentId?.let {
                    listener?.onRefundSubmitted(it)
                }
                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    interface OnRefundSubmittedListener {
        fun onRefundSubmitted(paymentId: String)
    }
}
