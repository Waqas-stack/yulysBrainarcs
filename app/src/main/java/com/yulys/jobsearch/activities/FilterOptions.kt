package com.yulys.jobsearch.activities

import android.app.Activity
import android.content.Intent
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
    private var postingDateList = ArrayList<FilterOptionModel>()
    private lateinit var postingDateAdapter: FilterOptionAdapter
    private lateinit var employmentTypeAdapter: FilterOptionAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFilterOptionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            postingDate = it.getInt("postingDate",0)
            employmentTypeList = it.getSerializable("employmentType") as ArrayList<FilterOptionModel>
        }

        init()
        setOnCLick()
    }

    private fun init(){
        binding.toolbar.backBtn.setImageResource(R.drawable.cross_icon)
        binding.toolbar.title.text = resources.getString(R.string.filterOptions)

        binding.postingDateRecycler.layoutManager = LinearLayoutManager(this)
        postingDateList = ArrayList<FilterOptionModel>()
            for (i in 0 until 4) {
                when (i) {
                    0 -> postingDateList.add(FilterOptionModel("All Time", postingDate == 0))
                    1 -> postingDateList.add(FilterOptionModel("Last 24 Hours",postingDate == 1))
                    2 -> postingDateList.add(FilterOptionModel("Last 3 Days",postingDate == 3))
                    3 -> postingDateList.add(FilterOptionModel("Last 7 Days",postingDate == 7))
                }

            }

        postingDateAdapter = FilterOptionAdapter(postingDateList)
        binding.postingDateRecycler.adapter = postingDateAdapter
        postingDateAdapter.clickListener = object : ItemClickListener{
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
                postingDateAdapter.updateList(postingDateList)

            }
        }

        binding.employmentTypeRecycler.layoutManager = LinearLayoutManager(this)
        if (employmentTypeList.size == 0) {
            employmentTypeList = ArrayList()
            for (i in 0 until 6) {
                val model = FilterOptionModel()
                model.isSelected = false
                when (i) {
                    0 -> employmentTypeList.add(FilterOptionModel("full_time", false))
                    1 -> employmentTypeList.add(FilterOptionModel("part_time", false))
                    2 -> employmentTypeList.add(FilterOptionModel("contract", false))
                    3 -> employmentTypeList.add(FilterOptionModel("temporary", false))
                    4 -> employmentTypeList.add(FilterOptionModel("internship", false))
                    5 -> employmentTypeList.add(FilterOptionModel("fresher", false))
                }

            }
        }

        employmentTypeAdapter = FilterOptionAdapter(employmentTypeList)
        binding.employmentTypeRecycler.adapter = employmentTypeAdapter
        employmentTypeAdapter.clickListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                employmentTypeList.filter { it.isSelected }.forEach{it.isSelected = false}
                employmentTypeList[position].apply {
                    this.isSelected = !this.isSelected
                }
                employmentTypeAdapter.updateList(employmentTypeList)

            }
        }
    }

    private fun setOnCLick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.btnApply.setOnClickListener(this)
        binding.btnReset.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                finish()
            }
            R.id.btnApply -> {
                val resultIntent = Intent()
                val bundle = Bundle().apply {
                    this.putInt("postingDate", postingDate)
                    this.putSerializable("employmentType", employmentTypeList)
                }
                resultIntent.putExtras(bundle)
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }

            R.id.btnReset -> {
                postingDateList.filter { it.isSelected }.forEach{it.isSelected = false}
                postingDate = 0
                postingDateList[0].apply {
                    this.isSelected = true
                }
                postingDateAdapter.updateList(postingDateList)

                employmentTypeList.filter { it.isSelected }.forEach{it.isSelected = false}
                employmentTypeAdapter.updateList(employmentTypeList)
            }
        }
    }
}