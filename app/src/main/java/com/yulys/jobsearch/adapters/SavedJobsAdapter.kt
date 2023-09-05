package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.CustomRecommendedJobListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.model.apiResponse.SavedJobData
import com.yulys.jobsearch.utils.JobItemClickType

class SavedJobsAdapter : ListAdapter<SavedJobData, SavedJobsViewHolder>(DIFFUTIL_CALLBACK) {

    var jobItemListener: JobItemListener? = null

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<SavedJobData>() {
            override fun areItemsTheSame(oldItem: SavedJobData,
                                         newItem: SavedJobData
            ) = oldItem.job_id == newItem.job_id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: SavedJobData,
                                            newItem: SavedJobData
            ) = oldItem == newItem

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedJobsViewHolder {
        val view = CustomRecommendedJobListViewBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        val holder = SavedJobsViewHolder(view)

        holder.bookMarkImage.setOnClickListener {
            if (jobItemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    jobItemListener!!.onItemClick(position, currentList[position].jobs, JobItemClickType.BookMark)
            }
        }
        holder.itemView.setOnClickListener {
            if (jobItemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    jobItemListener!!.onItemClick(position, currentList[position].jobs, JobItemClickType.ItemClick)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: SavedJobsViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }

}

private fun bind(holder: SavedJobsViewHolder, savedJobData: SavedJobData){
    holder.jobTitle.text = savedJobData.jobs.jobTitle
    holder.companyName.text = savedJobData.jobs.jobCompany
    holder.city.text = "${savedJobData.jobs.state_name}, ${savedJobData.jobs.country_name}"
    holder.salary.text = "$"+ savedJobData.jobs.minSalary +" - $"+ savedJobData.jobs.maxSalary +" /month"

    holder.bookMarkImage.setImageResource(R.drawable.book_mark_icon)

    holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time", "Part Time"))

}

class SavedJobsViewHolder(itemView: CustomRecommendedJobListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val jobTitle: TextView = itemView.jobTitle
    val companyName: TextView = itemView.companyName
    val bookMarkImage: ImageView = itemView.rightIcon
    val city: TextView = itemView.city
    val salary: TextView = itemView.salary
    val employmentRecycler = itemView.employmentTypeRecycler
    init {
        employmentRecycler.layoutManager = LinearLayoutManager(itemView.root.context, LinearLayoutManager.HORIZONTAL, false)
    }
}