package com.yulys.jobsearch.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.FragmentApplicationNotificationBinding
import com.yulys.jobsearch.databinding.FragmentGeneralNotificaitonBinding

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class ApplicationNotificationFragment : Fragment() {
    private lateinit var binding: FragmentApplicationNotificationBinding
    private var param1: String? = null
    private var param2: String? = null

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ApplicationNotificationFragment.
         */
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ApplicationNotificationFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
//        return inflater.inflate(R.layout.fragment_application_notification, container, false)
        binding = FragmentApplicationNotificationBinding.inflate(inflater, container, false)
        val view = binding.root

        return view
    }

}