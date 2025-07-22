package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.CustomRecommendedJobListViewBinding
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.model.RecommendedJobModel

class RecentJobAdapter : ListAdapter<RecommendedJobModel, RecentViewHolder>(DIFFUTIL_CALLBACK) {

    var jobItemListener: JobItemListener? = null

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<RecommendedJobModel>() {
            override fun areItemsTheSame(oldItem: RecommendedJobModel,
                                         newItem: RecommendedJobModel
            ) = oldItem.jobId == newItem.jobId

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: RecommendedJobModel,
                                            newItem: RecommendedJobModel
            ) = oldItem == newItem

            override fun getChangePayload(
                oldItem: RecommendedJobModel,
                newItem: RecommendedJobModel
            ): Any? {
                if (oldItem.bookMark != newItem.bookMark) {
                    return UpdatePayloads.BookMark(newItem.bookMark!!)
                }

                return null
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentViewHolder {
        val view = CustomRecommendedJobListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = RecentViewHolder(view)

//        holder.bookMarkImage.setOnClickListener {
//            if (jobItemListener != null){
//                val position = holder.adapterPosition
//                if (position != RecyclerView.NO_POSITION)
//                    jobItemListener!!.onUpdate(position, currentList[position])
//            }
//        }
        return holder
    }

    override fun onBindViewHolder(holder: RecentViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }

    override fun onBindViewHolder(
        holder: RecentViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isEmpty()) {
            return super.onBindViewHolder(holder, position, payloads)
        }else if (payloads.all { it is UpdatePayloads }) {
            payloads.forEach { payload ->
                if (payload is UpdatePayloads) {
                    when (payload){
                        is UpdatePayloads.BookMark -> {
                            if (payload.isBookMark){
                                holder.bookMarkImage.setImageResource(R.drawable.book_mark_icon)
                            }else {
                                holder.bookMarkImage.setImageResource(R.drawable.saved_job_icon)
                            }
                        }
                    }
                }
            }
        }else {
            getItem(position)?.let {
                bind(holder, it)
            }
        }
    }

    sealed class UpdatePayloads {
        data class BookMark(val isBookMark: Boolean) : UpdatePayloads()
    }

}

private fun bind(holder: RecentViewHolder, recommendedJobModel: RecommendedJobModel){
    holder.jobTitle.text = recommendedJobModel.positionTitle
    holder.companyName.text = recommendedJobModel.companyName
    holder.city.text = recommendedJobModel.city
    holder.salary.text = recommendedJobModel.salary
    if (recommendedJobModel.bookMark!!){
        holder.bookMarkImage.setImageResource(R.drawable.book_mark_icon)
    }else {
        holder.bookMarkImage.setImageResource(R.drawable.saved_job_icon)
    }

    holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time", "Part Time"))
}

class RecentViewHolder(itemView: CustomRecommendedJobListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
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