package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomEducationListViewBinding
import com.yulys.jobsearch.databinding.CustomExperienceListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.Certification
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.Experience

class ExperienceAdapter(private var list: MutableList<Experience>, private val isEdit: Boolean):
    RecyclerView.Adapter<ExperienceAdapter.ExperienceViewHolder>() {

    var itemClickListener: ItemClickListener? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExperienceViewHolder {
        val view = CustomExperienceListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = ExperienceViewHolder(view)
        holder.editIcon.setOnClickListener {
            val position = holder.adapterPosition
            if(position != RecyclerView.NO_POSITION) {
                itemClickListener?.onClick(position)
            }
        }
        return holder
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ExperienceViewHolder, position: Int) {
        val experience = list[position]
        holder.title.text = experience.job_title
        holder.companyName.text = experience.company_name
        holder.startEndDate.text = "${experience.starting} - ${experience.ending}"

        if (isEdit) {
            holder.editIcon.visibility = View.VISIBLE
        }else {
            holder.editIcon.visibility = View.GONE
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Experience>){
        this.list = newList
        notifyDataSetChanged()
    }


    class ExperienceViewHolder(itemView: CustomExperienceListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val title: TextView = itemView.title
        val companyName: TextView = itemView.companyName
        val startEndDate: TextView = itemView.startEndDate
        val editIcon: ImageView = itemView.rightIcon

    }
}
