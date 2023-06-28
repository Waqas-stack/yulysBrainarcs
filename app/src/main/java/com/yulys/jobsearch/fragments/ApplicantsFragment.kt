package com.yulys.jobsearch.fragments

import android.R
import android.R.attr.button
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.activities.NotificationScreen
import com.yulys.jobsearch.adapters.RecentJobAdapter
import com.yulys.jobsearch.databinding.FragmentApplicantsBinding
import com.yulys.jobsearch.importantFunctions.LogoutClass
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.utils.SessionManager


// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class ApplicantsFragment : Fragment() {
    private lateinit var binding: FragmentApplicantsBinding
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var recentJobList: ArrayList<RecommendedJobModel>
    private val recentJobAdapter by lazy { RecentJobAdapter() }
    private val sessionManager by lazy { SessionManager(requireContext()) }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ApplicantsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ApplicantsFragment().apply {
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
//        return inflater.inflate(R.layout.fragment_applicants, container, false)
        binding = FragmentApplicantsBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        setOnCLick()
        return view
    }

    private fun init(){
        binding.recentJobsRecycler.layoutManager = LinearLayoutManager(context)
        recentJobList = getDumyList()
        binding.recentJobsRecycler.adapter = recentJobAdapter
        recentJobAdapter.submitList(recentJobList)
//        recentJobAdapter.jobItemListener = object : JobItemListener {
//            override fun onUpdate(position: Int, model: RecommendedJobModel) {
//                recentJobList[position].apply {
//                    this.bookMark = !model.bookMark!!
//                }
//                mapRecentListAndSubmit()
//            }
//        }
    }

    private fun setOnCLick(){
        binding.toolbar.burgerMenuBtn.setOnClickListener {
            val popupMenu = PopupMenu(requireContext(), binding.toolbar.burgerMenuBtn)
            popupMenu.menu.add(0, 1, 1, "Logout")
            popupMenu.setOnMenuItemClickListener {
                when(it.title){
                    "Logout" -> {
                        val frags = LogoutClass(sessionManager.getValue(SessionManager.tokenKey), object : StatusListener {
                            override fun onStatus(status: String) {
                                if (status == "You are logged out."){
                                    sessionManager.logoutUser()
                                    sessionManager.logoutGoogle()
                                }
                            }
                        })
                        frags.show(childFragmentManager, "LogoutDialog")
                    }
                }
                true
            }
            popupMenu.show()

        }

        binding.toolbar.bellBtn.setOnClickListener {
            val intent = Intent(requireContext(), NotificationScreen::class.java)
            startActivity(intent)
        }
    }

    fun mapRecentListAndSubmit(){
        val list3 = recentJobList.map {
            RecommendedJobModel().apply {
                this.jobId = it.jobId
                this.positionTitle = it.positionTitle
                this.companyName = it.companyName
                this.city = it.city
                this.salary = it.salary
                this.bookMark = it.bookMark
            }
        }
        recentJobAdapter.submitList(list3)
    }

    private fun getDumyList(): ArrayList<RecommendedJobModel>{
        val list = ArrayList<RecommendedJobModel>()
        val model = RecommendedJobModel().apply {
            this.jobId = 1
            this.positionTitle = "Android Developer"
            this.companyName = "Google LLC"
            this.city = "California, United States"
            this.salary = "$10,000 - $15000 / month"
            this.bookMark = false
        }
        list.add(model)

        val model2 = RecommendedJobModel().apply {
            this.jobId = 2
            this.positionTitle = "Dot Net Developer"
            this.companyName = "Google LLC"
            this.city = "California, United States"
            this.salary = "$10,000 - $15000 / month"
            this.bookMark = false
        }
        list.add(model2)

        val model3 = RecommendedJobModel().apply {
            this.jobId = 3
            this.positionTitle = "Python Developer"
            this.companyName = "Google LLC"
            this.city = "California, United States"
            this.salary = "$10,000 - $15000 / month"
            this.bookMark = false
        }
        list.add(model3)

        return list
    }
}