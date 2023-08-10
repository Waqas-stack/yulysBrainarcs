package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.model.SpinnerModel
import com.yulys.jobsearch.model.apiResponse.IndustriesFull

class MySpinnerAdapter(context: Context, private val typeList: List<SpinnerModel?>) : BaseAdapter() {

    private var inflater: LayoutInflater? = null

    init {
        inflater = LayoutInflater.from(context)
    }

    override fun getCount(): Int = typeList.size

    override fun getItem(i: Int): Any? {
        return null
    }

    override fun getItemId(i: Int): Long {
        return 0
    }

    @SuppressLint("ViewHolder")
    override fun getView(i: Int, view: View?, viewGroup: ViewGroup?): View {
        val views: View = inflater!!.inflate(R.layout.custom_spinner_layout, viewGroup, false)
        val names: TextView = views.findViewById(R.id.value) as TextView
        names.text = typeList[i]?.title
        return views
    }

}