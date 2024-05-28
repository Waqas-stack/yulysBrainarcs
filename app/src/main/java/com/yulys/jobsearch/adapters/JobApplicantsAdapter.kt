package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.FullSizeImage
import com.yulys.jobsearch.databinding.CustomApplicantListViewBinding
import com.yulys.jobsearch.databinding.CustomJobApplicantListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.JobApplicantsData
import com.yulys.jobsearch.model.apiResponse.User

class JobApplicantsAdapter : ListAdapter<JobApplicantsData, JobApplicantViewHolder>(DIFFUTIL_CALLBACK) {

    var itemClickListener: StatusListener? = null

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<JobApplicantsData>() {
            override fun areItemsTheSame(oldItem: JobApplicantsData,
                                         newItem: JobApplicantsData
            ) = oldItem.id == newItem.id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: JobApplicantsData,
                                            newItem: JobApplicantsData
            ) = oldItem == newItem

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobApplicantViewHolder {
        val view = CustomJobApplicantListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = JobApplicantViewHolder(view)

        holder.itemView.setOnClickListener {
            if (itemClickListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemClickListener!!.onStatus(Pair(position.toString(), "itemClick"))
            }
        }
        holder.messageBtn.setOnClickListener {
            if (itemClickListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemClickListener!!.onStatus(Pair(position.toString(), "message"))
            }
        }
        holder.applicantPic.setOnClickListener{
            if (itemClickListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemClickListener!!.onStatus(Pair(position.toString(), "imageView"))
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: JobApplicantViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }
}

private fun bind(holder: JobApplicantViewHolder, jobData: JobApplicantsData){

    if (jobData.users?.file_url != null){
        Glide.with(holder.itemView.context)
            .load(jobData.users?.file_url)
            .placeholder(R.drawable.profile)
            .into(holder.applicantPic)
    }
    if (jobData.users?.last_name == null){
        holder.applicantName.text = "${jobData.users?.first_name}"
    }else{
        holder.applicantName.text = "${jobData.users?.first_name} ${jobData.users?.last_name}"
    }

    holder.companyName.text = "Google"
    if (jobData.users?.state == null && jobData.users?.country == null){
        holder.city.text = "Location N/A"
    }else if (jobData.users?.state  != null && jobData.users?.country  == null){
        holder.city.text = "${jobData.users?.state}"
    }else if (jobData.users?.state  == null && jobData.users?.country  != null){
        holder.city.text = "${jobData.users?.country}"
    }else {
        holder.city.text = "${jobData.users?.state}, ${jobData.users?.country}"
    }

    if (jobData.users?.is_verified_profile == true) {
        holder.badgeIcon.visibility = View.VISIBLE
    }


    changeStatus(jobData.status, holder)
}

private fun changeStatus(status: String?, holder: JobApplicantViewHolder){
    when(status){
        "selected" -> {
            holder.status.text = "Shortlisted"
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_accepted))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_accepted))
        }
        "pending_processing" -> {
            holder.status.text = "Awaiting Review"
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_pending))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_pending))
        }
        "not_selected" -> {
            holder.status.text = "Declined"
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
        }
        "withdrawn" -> {
            holder.status.text = "Withdrawn"
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
        }
        else -> {
            holder.status.text = "Application Received"
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.blue_btn))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.blue_btn))
//            when(status){
//                "completed" -> holder.status.text = "Short Listed"
//            }
        }
    }
}

class JobApplicantViewHolder(itemView: CustomJobApplicantListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val applicantName: TextView = itemView.applicantName
    val applicantPic: ImageView = itemView.applicantPic
    val companyName: TextView = itemView.companyName
    val city: TextView = itemView.city
    val status: TextView = itemView.status
    val messageBtn: TextView = itemView.messageBtn
    val badgeIcon: ImageView = itemView.badgeIcon

}