package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.CustomMatchingProfilesListViewBinding
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiResponse.User

class MatchingProfilesAdapter() : ListAdapter<User, MatchingProfilesViewHolder>(DIFFUTIL_CALLBACK){

    var itemClickListener: StatusListener? = null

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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchingProfilesViewHolder {
        val view = CustomMatchingProfilesListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = MatchingProfilesViewHolder(view)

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
        return holder
    }

    override fun onBindViewHolder(holder: MatchingProfilesViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }

}

private fun bind(holder: MatchingProfilesViewHolder, users: User){

    if (users?.file_url != null){
        Glide.with(holder.itemView.context)
            .load(users?.file_url)
            .placeholder(R.drawable.profile)
            .into(holder.applicantPic)
    }
    if (users?.last_name == null){
        holder.applicantName.text = "${users?.first_name}"
    }else{
        holder.applicantName.text = "${users?.first_name} ${users?.last_name}"
    }

    holder.companyName.text = "Google"

    holder.city.text = "${users?.matching_skills}"

    if (users?.is_verified_profile == true) {
        holder.badgeIcon.visibility = View.VISIBLE
    }
}

class MatchingProfilesViewHolder(itemView: CustomMatchingProfilesListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val applicantName: TextView = itemView.applicantName
    val applicantPic: ImageView = itemView.applicantPic
    val companyName: TextView = itemView.companyName
    val city: TextView = itemView.city
    val messageBtn: TextView = itemView.messageBtn
    val badgeIcon: ImageView = itemView.badgeIcon

}