package com.yulys.jobsearch.fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.ApplicationStatus
import com.yulys.jobsearch.adapters.ApplicationNotiAdapter
import com.yulys.jobsearch.adapters.RecentJobAdapter
import com.yulys.jobsearch.databinding.FragmentApplicationBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.ApplicationNotificationModel
import com.yulys.jobsearch.model.RecommendedJobModel

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class ApplicationFragment : Fragment() {
    private lateinit var binding: FragmentApplicationBinding
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var applicationNotiList: ArrayList<ApplicationNotificationModel>
    private val applicationNotiAdapter by lazy { ApplicationNotiAdapter() }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ApplicationFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ApplicationFragment().apply {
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
//        return inflater.inflate(R.layout.fragment_application, container, false)

        binding = FragmentApplicationBinding.inflate(inflater, container, false)
        val view = binding.root

//        init()
        return view
    }

//    private fun init(){
//        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
//        binding.toolbar.title.text = resources.getString(R.string.application)
//
//        binding.applicationsRecycler.layoutManager = LinearLayoutManager(context)
//        applicationNotiList = getDumyList()
//        binding.applicationsRecycler.adapter = applicationNotiAdapter
//        applicationNotiAdapter.submitList(applicationNotiList)
//        applicationNotiAdapter.itemClickListener = object : ItemClickListener {
//            override fun onClick(position: Int) {
//                val intent = Intent(requireContext(), ApplicationStatus::class.java)
//                intent.putExtras(Bundle().apply { this.putSerializable("ApplicationData",applicationNotiList[position]) })
//                startActivity(intent)
//            }
//        }
//    }
//
//    private fun getDumyList(): ArrayList<ApplicationNotificationModel>{
//        val list = ArrayList<ApplicationNotificationModel>()
//        for (u in 1 until 5){
//            when(u){
//                1 -> {
//                    val model = ApplicationNotificationModel(id = u,
//                        name = "Project Manager",
//                        companyName = "Dribble Inc",
//                        status = "Application Sent")
//                    list.add(model)
//                }
//                2 -> {
//                    val model = ApplicationNotificationModel(id = u,
//                        name = "UI/UX Designer",
//                        companyName = "Dribble Inc",
//                        status = "Application Accepted")
//                    list.add(model)
//                }
//                3 -> {
//                    val model = ApplicationNotificationModel(id = u,
//                        name = "Quality Assurance",
//                        companyName = "Dribble Inc",
//                        status = "Application Rejected")
//                    list.add(model)
//                }
//                4 -> {
//                    val model = ApplicationNotificationModel(id = u,
//                        name = "Software Engineer",
//                        companyName = "Dribble Inc",
//                        status = "Application Pending")
//                    list.add(model)
//                }
//            }
//        }
//
//        return list
//    }
}