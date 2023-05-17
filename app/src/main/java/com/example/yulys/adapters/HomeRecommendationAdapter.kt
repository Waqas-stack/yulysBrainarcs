package com.example.yulys.adapters

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yulys.R
import com.example.yulys.databinding.CustomRecommendedJobListViewBinding
import com.example.yulys.interfaces.JobItemListener
import com.example.yulys.model.RecommendedJobModel

class HomeRecommendationAdapter : ListAdapter<RecommendedJobModel, RecommendedViewHolder>(DIFFUTIL_CALLBACK) {

    var jobItemListener: JobItemListener? = null

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<RecommendedJobModel>() {
            override fun areItemsTheSame(oldItem: RecommendedJobModel,
                                         newItem: RecommendedJobModel
            ) = oldItem.jobId == newItem.jobId

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: RecommendedJobModel,
                                            newItem: RecommendedJobModel) = oldItem == newItem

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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecommendedViewHolder {
        val view = CustomRecommendedJobListViewBinding.inflate(LayoutInflater.from(parent.context),
            parent, false)
        val holder = RecommendedViewHolder(view)
        holder.bookMarkImage.setOnClickListener {
            if (jobItemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    jobItemListener!!.onUpdate(position, currentList[position])
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: RecommendedViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }

    override fun onBindViewHolder(
        holder: RecommendedViewHolder,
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

private fun bind(holder: RecommendedViewHolder, recommendedJobModel: RecommendedJobModel){
    holder.jobTitle.text = recommendedJobModel.positionTitle
    holder.companyName.text = recommendedJobModel.companyName
    holder.city.text = recommendedJobModel.city
    holder.salary.text = recommendedJobModel.salary

    if (recommendedJobModel.bookMark!!){
        holder.bookMarkImage.setImageResource(R.drawable.book_mark_icon)
    }else {
        holder.bookMarkImage.setImageResource(R.drawable.saved_job_icon)
    }
}

class RecommendedViewHolder(itemView: CustomRecommendedJobListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val jobTitle: TextView = itemView.jobTitle
    val companyName: TextView = itemView.companyName
    val bookMarkImage: ImageView = itemView.bookMarkImage
    val city: TextView = itemView.city
    val salary: TextView = itemView.salary

}