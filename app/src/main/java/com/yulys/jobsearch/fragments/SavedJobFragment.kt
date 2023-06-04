package com.yulys.jobsearch.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.RecentJobAdapter
import com.yulys.jobsearch.databinding.FragmentSavedJobBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.RecommendedJobModel

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [SavedJobFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SavedJobFragment : Fragment() {
    private lateinit var binding: FragmentSavedJobBinding
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var recentJobList: ArrayList<RecommendedJobModel>
    private val recentJobAdapter by lazy { RecentJobAdapter() }
    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SavedJobFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SavedJobFragment().apply {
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
//        return inflater.inflate(R.layout.fragment_saved_job, container, false)

        binding = FragmentSavedJobBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        return view
    }

    private fun init(){
        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
        binding.toolbar.title.text = resources.getString(R.string.savedJobs)

        binding.savedJobRecycler.layoutManager = LinearLayoutManager(context)
        recentJobList = getDumyList()
        binding.savedJobRecycler.adapter = recentJobAdapter
        binding.savedJobRecycler.itemAnimator = null
        recentJobAdapter.submitList(recentJobList)
        recentJobAdapter.jobItemListener = object : JobItemListener {
            override fun onUpdate(position: Int, model: RecommendedJobModel) {
                MyAlertDialogs.removedFromSavedDialog(requireContext(), model, object : StatusListener{
                    override fun onStatus(status: String) {
                        when(status){
                            "remove" -> {
                                recentJobList.removeAt(position)
                                mapRecentListAndSubmit()
                            }
                        }
                    }
                })
            }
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
            this.bookMark = true
        }
        list.add(model)

        val model2 = RecommendedJobModel().apply {
            this.jobId = 2
            this.positionTitle = "Dot Net Developer"
            this.companyName = "Google LLC"
            this.city = "California, United States"
            this.salary = "$10,000 - $15000 / month"
            this.bookMark = true
        }
        list.add(model2)

        val model3 = RecommendedJobModel().apply {
            this.jobId = 3
            this.positionTitle = "Python Developer"
            this.companyName = "Google LLC"
            this.city = "California, United States"
            this.salary = "$10,000 - $15000 / month"
            this.bookMark = true
        }
        list.add(model3)

        return list
    }
}