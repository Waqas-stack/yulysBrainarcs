package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomApplicantListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.model.RecommendedJobModel

class ApplicantAdapter : ListAdapter<RecommendedJobModel, ApplicantViewHolder>(DIFFUTIL_CALLBACK) {

    var itemClickListener: ItemClickListener? = null

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<RecommendedJobModel>() {
            override fun areItemsTheSame(oldItem: RecommendedJobModel,
                                         newItem: RecommendedJobModel
            ) = oldItem.jobId == newItem.jobId

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: RecommendedJobModel,
                                            newItem: RecommendedJobModel
            ) = oldItem == newItem

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApplicantViewHolder {
        val view = CustomApplicantListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = ApplicantViewHolder(view)

        holder.itemView.setOnClickListener {
            if (itemClickListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemClickListener!!.onClick(position)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: ApplicantViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }
}

private fun bind(holder: ApplicantViewHolder, recommendedJobModel: RecommendedJobModel){
    holder.jobTitle.text = recommendedJobModel.positionTitle
    holder.companyName.text = recommendedJobModel.companyName
    holder.city.text = recommendedJobModel.city
    holder.salary.text = recommendedJobModel.salary


    holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time", "Part Time"))
}

class ApplicantViewHolder(itemView: CustomApplicantListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val jobTitle: TextView = itemView.jobTitle
    val companyName: TextView = itemView.companyName
    val city: TextView = itemView.city
    val salary: TextView = itemView.salary
    val employmentRecycler = itemView.employmentTypeRecycler
    init {
        employmentRecycler.layoutManager = LinearLayoutManager(itemView.root.context, LinearLayoutManager.HORIZONTAL, false)
    }

}