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
import com.yulys.jobsearch.databinding.CustomJobApplicantListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.User

class JobApplicantsAdapter : ListAdapter<User, JobApplicantViewHolder>(DIFFUTIL_CALLBACK) {

    var itemClickListener: ItemClickListener? = null

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<User>() {
            override fun areItemsTheSame(oldItem: User,
                                         newItem: User
            ) = oldItem.id == newItem.id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: User,
                                            newItem: User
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
                    itemClickListener!!.onClick(position)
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

private fun bind(holder: JobApplicantViewHolder, user: User){
    holder.applicantName.text = "${user.first_name} ${user.last_name}"
    holder.companyName.text = "Google"
    holder.city.text = "${user.state}, ${user.country}"

}

class JobApplicantViewHolder(itemView: CustomJobApplicantListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val applicantName: TextView = itemView.applicantName
    val companyName: TextView = itemView.companyName
    val city: TextView = itemView.city
    val messageBtn: TextView = itemView.messageBtn

}