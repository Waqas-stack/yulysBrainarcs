package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomSocialProfileListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.Profile


class SocialProfileAdapter(private var list: MutableList<Profile>)
    : RecyclerView.Adapter<SocialProfileAdapter.SocialProfileViewHolder>() {

    var itemListener: ItemClickListener? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SocialProfileViewHolder {
        val view = CustomSocialProfileListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = SocialProfileViewHolder(view)

        return holder
    }

    override fun onBindViewHolder(holder: SocialProfileViewHolder, position: Int) {
        holder.name.text = list[position].profile_url
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Profile>){
        this.list = newList
        notifyDataSetChanged()
    }


    class SocialProfileViewHolder(itemView: CustomSocialProfileListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val name: TextView = itemView.name
    }

}