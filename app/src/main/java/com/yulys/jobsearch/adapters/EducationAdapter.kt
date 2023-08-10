package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomApplicantListViewBinding
import com.yulys.jobsearch.databinding.CustomEducationListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.Experience
import com.yulys.jobsearch.model.apiResponse.JobData


class EducationAdapter(private var list: MutableList<Education>, private val isEdit: Boolean): RecyclerView.Adapter<EducationAdapter.EducationViewHolder>() {

    var itemClickListener: ItemClickListener? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EducationViewHolder {
        val view = CustomEducationListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = EducationViewHolder(view)

        holder.editIcon.setOnClickListener {
            val position = holder.adapterPosition
            if(position != RecyclerView.NO_POSITION) {
                itemClickListener?.onClick(position)
            }
        }
        return holder
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: EducationViewHolder, position: Int) {
        val education = list[position]
        holder.title.text = education.degree
        holder.universityName.text = education.institution
        holder.startEndDate.text = "${education.study_from} - ${education.study_to}"

        if (isEdit) {
            holder.editIcon.visibility = View.VISIBLE
        }else {
            holder.editIcon.visibility = View.GONE
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Education>){
        this.list = newList
        notifyDataSetChanged()
    }



    class EducationViewHolder(itemView: CustomEducationListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val title: TextView = itemView.title
        val universityName: TextView = itemView.universityName
        val startEndDate: TextView = itemView.startEndDate
        val cgpa: TextView = itemView.cgpa
        val editIcon: ImageView = itemView.rightIcon

    }
}

