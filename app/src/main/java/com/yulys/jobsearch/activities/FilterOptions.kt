package com.yulys.jobsearch.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.FilterOptionAdapter
import com.yulys.jobsearch.databinding.ActivityFilterOptionsBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.FilterOptionModel

class FilterOptions : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityFilterOptionsBinding
    private var postingDate = 0
    private var employmentTypeList = ArrayList<FilterOptionModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFilterOptionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
        setOnCLick()
    }

    private fun init(){
        binding.toolbar.backBtn.setImageResource(R.drawable.cross_icon)
        binding.toolbar.title.text = resources.getString(R.string.filterOptions)

        binding.postingDateRecycler.layoutManager = LinearLayoutManager(this)
            val postingDateList = ArrayList<FilterOptionModel>()
            for (i in 0 until 4) {
                val model = FilterOptionModel()
                model.isSelected = false
                when (i) {
                    0 -> postingDateList.add(FilterOptionModel("All Time",false))
                    1 -> postingDateList.add(FilterOptionModel("Last 24 Hours",false))
                    2 -> postingDateList.add(FilterOptionModel("Last 3 Days",false))
                    3 -> postingDateList.add(FilterOptionModel("Last 7 Days",false))
                }

            }

        val adapter = FilterOptionAdapter(postingDateList)
        binding.postingDateRecycler.adapter = adapter
        adapter.clickListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                postingDateList.filter { it.isSelected }.forEach{it.isSelected = false}
                when(postingDateList[position].name){
                    "All Time" -> postingDate = 0
                    "Last 24 Hours" -> postingDate = 1
                    "Last 3 Days" -> postingDate = 3
                    "Last 7 Days" -> postingDate = 7
                }
                postingDateList[position].apply {
                    this.isSelected = true
                }
                adapter.updateList(postingDateList)

            }
        }

        binding.employmentTypeRecycler.layoutManager = LinearLayoutManager(this)
        employmentTypeList = ArrayList()
        for (i in 0 until 6) {
            val model = FilterOptionModel()
            model.isSelected = false
            when (i) {
                0 -> employmentTypeList.add(FilterOptionModel("Full Time",false))
                1 -> employmentTypeList.add(FilterOptionModel("Part Time",false))
                2 -> employmentTypeList.add(FilterOptionModel("Contract",false))
                3 -> employmentTypeList.add(FilterOptionModel("Temporary",false))
                4 -> employmentTypeList.add(FilterOptionModel("Internship",false))
                5 -> employmentTypeList.add(FilterOptionModel("Fresher",false))
            }

        }

        val adapter2 = FilterOptionAdapter(employmentTypeList)
        binding.employmentTypeRecycler.adapter = adapter2
        adapter2.clickListener = object : ItemClickListener{
            override fun onClick(position: Int) {

                employmentTypeList[position].apply {
                    this.isSelected = !this.isSelected
                }
                adapter2.updateList(employmentTypeList)

            }
        }
    }

    private fun setOnCLick(){
        binding.toolbar.backBtn.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                finish()
            }
        }
    }
}