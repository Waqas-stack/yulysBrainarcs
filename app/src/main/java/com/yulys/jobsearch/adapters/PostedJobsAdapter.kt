package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.CustomRecommendedJobListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.JobItemClickType

class PostedJobsAdapter : RecyclerView.Adapter<PostedJobsAdapter.PostedJobViewHolder>() {

    var list: MutableList<JobData> = mutableListOf()
    var itemListener: JobItemListener? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostedJobViewHolder {
        val view = CustomRecommendedJobListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = PostedJobViewHolder(view)

        holder.itemView.setOnClickListener {
            if (itemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemListener!!.onItemClick(position, list[position], JobItemClickType.ItemClick)
            }
        }

        holder.deleteIcon.setOnClickListener {
            if (itemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemListener!!.onItemClick(position, list[position], JobItemClickType.Delete)
            }
        }

        holder.editIcon.setOnClickListener {
            if (itemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemListener!!.onItemClick(position, list[position], JobItemClickType.Edit)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: PostedJobViewHolder, position: Int) {
        val model = list[position]

        holder.jobTitle.text = model.jobTitle
        holder.companyName.text = model.jobCompany
        model.city?.let {
            if (it.isEmpty()){
                holder.city.text = "${(model.state?: "")}, ${(model.country_name?: "")}"
            }else {
                holder.city.text = "${(model.city?: "")}, ${(model.country?: "")}"
            }
        }?: {
            holder.city.text = "${(model.state_name?: "")}, ${(model.country_name?: "")}"
        }

        holder.salary.text = (model.currency?: "") + model.minSalary +" - " + (model.currency?: "") + model.maxSalary + " " + (model.salary_type?.capitalize() ?: "")
        holder.applicantCount.text = model.applicants.toString()

        when(model.employmentType){
            "full_time" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time"))
            "part_time" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Part Time"))
            "contract" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Contract"))
            "temporary" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Temporary"))
            "internship" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Internship"))
            "fresher" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Fresher"))
            else -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf(model.employmentType.toString()))
        }
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<JobData>){
        this.list = newList
        notifyDataSetChanged()
    }

    fun removeItemList(position: Int){
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, list.size)
    }

    fun changeItemList(position: Int){
        notifyItemChanged(position)
        notifyItemRangeChanged(position, list.size)
    }

    class PostedJobViewHolder(itemView: CustomRecommendedJobListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val jobTitle: TextView = itemView.jobTitle
        val companyName: TextView = itemView.companyName
        val editIcon: ImageView = itemView.leftIcon
        val deleteIcon: ImageView = itemView.rightIcon
        val city: TextView = itemView.city
        val salary: TextView = itemView.salary
        val applicants: TextView = itemView.applicants
        val applicantCount: TextView = itemView.applicantCount
        val employmentRecycler = itemView.employmentTypeRecycler
        init {
            editIcon.visibility = View.VISIBLE
            applicants.visibility = View.VISIBLE
            applicantCount.visibility = View.VISIBLE
            deleteIcon.setImageResource(R.drawable.delete_icon)
            employmentRecycler.layoutManager = LinearLayoutManager(itemView.root.context, LinearLayoutManager.HORIZONTAL, false)
        }
    }

}
