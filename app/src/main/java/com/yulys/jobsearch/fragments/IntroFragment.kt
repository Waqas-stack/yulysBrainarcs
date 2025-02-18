package com.yulys.jobsearch.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.yulys.jobsearch.databinding.FragmentIntroBinding

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [IntroFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class IntroFragment : Fragment() {
    private var title: String? = null
    private var desc: String? = null
    private lateinit var binding: FragmentIntroBinding

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment IntroFragment.
         */
        @JvmStatic
//        fun newInstance(title: String, desc: String) =
//            IntroFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, title)
//                    putString(ARG_PARAM2, desc)
//                }
//            }

        fun newInstance(title: String, desc: String):IntroFragment {
            return IntroFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, title)
                    putString(ARG_PARAM2, desc)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            title = it.getString(ARG_PARAM1)
            desc = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_intro, container, false)

        binding = FragmentIntroBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.title.text = title
        binding.desc.text = desc

        return view
    }
}