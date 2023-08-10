package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomAwardsPublicationListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.Profile
import com.yulys.jobsearch.model.apiResponse.Publications

class AwardsAndPublicationAdapter(private var list: MutableList<Publications>, private val isEdit: Boolean):
    RecyclerView.Adapter<AwardsAndPublicationAdapter.AwardAndPublicationViewHolder>() {

    var itemClickListener: ItemClickListener? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AwardAndPublicationViewHolder {
        val view = CustomAwardsPublicationListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = AwardAndPublicationViewHolder(view)
        holder.editIcon.setOnClickListener {
            val position = holder.adapterPosition
            if(position != RecyclerView.NO_POSITION) {
                itemClickListener?.onClick(position)
            }
        }
        return holder
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: AwardAndPublicationViewHolder, position: Int) {
        val model = list[position]
        holder.title.text = model.title
        holder.awardName.text = model.description


        if (isEdit) {
            holder.editIcon.visibility = View.VISIBLE
        }else {
            holder.editIcon.visibility = View.GONE
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Publications>){
        this.list = newList
        notifyDataSetChanged()
    }



    class AwardAndPublicationViewHolder(itemView: CustomAwardsPublicationListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val title: TextView = itemView.title
        val awardName: TextView = itemView.awardName
        val editIcon: ImageView = itemView.rightIcon

    }
}