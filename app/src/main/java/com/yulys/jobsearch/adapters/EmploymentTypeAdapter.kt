package com.yulys.jobsearch.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomEmploymentTypeListViewBinding

class EmploymentTypeAdapter(val list: MutableList<String>): RecyclerView.Adapter<EmploymentTypeAdapter.EmploymentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmploymentViewHolder {
        val view = CustomEmploymentTypeListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = EmploymentViewHolder(view)
        return holder
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: EmploymentViewHolder, position: Int) {
        holder.name.text = list[position]
    }

    class EmploymentViewHolder(itemView: CustomEmploymentTypeListViewBinding): RecyclerView.ViewHolder(itemView.root){
        val name = itemView.name
    }
}