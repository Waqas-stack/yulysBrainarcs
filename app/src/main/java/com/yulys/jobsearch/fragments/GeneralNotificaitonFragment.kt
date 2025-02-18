package com.yulys.jobsearch.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.GeneralNotiAdapter
import com.yulys.jobsearch.adapters.RecentJobAdapter
import com.yulys.jobsearch.databinding.FragmentChatBinding
import com.yulys.jobsearch.databinding.FragmentGeneralNotificaitonBinding
import com.yulys.jobsearch.model.GeneralNotificationModel
import com.yulys.jobsearch.model.RecommendedJobModel

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class GeneralNotificaitonFragment : Fragment() {
    private lateinit var binding: FragmentGeneralNotificaitonBinding
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var generalNotificationList: ArrayList<GeneralNotificationModel>
    private val generalNotiAdapter by lazy { GeneralNotiAdapter() }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment GeneralNotificaitonFragment.
         */
        @JvmStatic
//        fun newInstance(param1: String, param2: String) =
//            GeneralNotificaitonFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }

        fun newInstance(param1: String, param2: String): GeneralNotificaitonFragment {
            return GeneralNotificaitonFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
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
//        return inflater.inflate(R.layout.fragment_general_notificaiton, container, false)
        binding = FragmentGeneralNotificaitonBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        return view
    }

    private fun init(){
        binding.generalNotiRecycler.layoutManager = LinearLayoutManager(context)
        generalNotificationList = getDumyList()
        binding.generalNotiRecycler.adapter = generalNotiAdapter
        generalNotiAdapter.submitList(generalNotificationList)
    }

    private fun getDumyList(): ArrayList<GeneralNotificationModel>{
        val list = ArrayList<GeneralNotificationModel>()
        for (u in 1 until 5){
            when(u){
                1 -> {
                    val model = GeneralNotificationModel(id = u,
                        name = "Security Update",
                        desc = "Lorem Ipsum is simply dummy text of the printing and typesetting industry.",
                        date = "20 Dec, 2023 | 20:49 PM",
                        isNew = true)
                    list.add(model)
                }
                2 -> {
                    val model = GeneralNotificationModel(id = u,
                        name = "Password Update",
                        desc = "Lorem Ipsum is simply dummy text of the printing and typesetting industry.",
                        date = "19 Dec, 2023 | 20:49 PM",
                        isNew = true)
                    list.add(model)
                }
                3 -> {
                    val model = GeneralNotificationModel(id = u,
                        name = "Job Has Updates",
                        desc = "Lorem Ipsum is simply dummy text of the printing and typesetting industry.",
                        date = "18 Dec, 2023 | 20:49 PM",
                        isNew = false)
                    list.add(model)
                }
                4 -> {
                    val model = GeneralNotificationModel(id = u,
                        name = "Security Updates",
                        desc = "Lorem Ipsum is simply dummy text of the printing and typesetting industry.",
                        date = "17 Dec, 2023 | 20:49 PM",
                        isNew = false)
                    list.add(model)
                }
            }
        }

        return list
    }
}