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
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.model.apiResponse.SavedJobData
import com.yulys.jobsearch.utils.JobItemClickType
import java.text.NumberFormat
import java.util.Locale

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
    val maxLength = 77
    val truncatedTitle = savedJobData.jobs.jobTitle?.let {
        if (it.length > maxLength) {
            it.substring(0, maxLength) + "…"
        } else {
            it
        }
    } ?: "" // Fallback to empty string if null
    holder.jobTitle.text = truncatedTitle
//    holder.jobTitle.text = savedJobData.jobs.jobTitle
    holder.companyName.text = savedJobData.jobs.jobCompany
    val boostJob = savedJobData.jobs
    if (boostJob.job_type=="boost" && boostJob.job_status==true) {
        if (boostJob.badgeStatus == true){
            holder.badgeIcon.visibility = View.VISIBLE
        }
        else{
//            holder.boostIcon.visibility = View.VISIBLE
        }
    }
    holder.city.text = "${savedJobData.jobs.state_name}, ${savedJobData.jobs.country_name}"
//    holder.salary.text = "$"+ savedJobData.jobs.minSalary +" - $"+ savedJobData.jobs.maxSalary +" /hr"
    if (savedJobData.jobs.minSalary != null && savedJobData.jobs.maxSalary != null) {
        holder.salary.text = buildSalaryRangeText(savedJobData.jobs.currency, savedJobData.jobs.salary_type,
            savedJobData.jobs.minSalary!!.toDouble(), savedJobData.jobs.maxSalary!!.toDouble()
        )
    } else if (savedJobData.jobs.minSalary == null && savedJobData.jobs.maxSalary != null) {
        holder.salary.text = buildSalaryText(savedJobData.jobs.currency, savedJobData.jobs.salary_type)
    } else if (savedJobData.jobs.minSalary != null && savedJobData.jobs.maxSalary == null) {
        holder.salary.text = buildSalaryText(savedJobData.jobs.currency, savedJobData.jobs.salary_type, savedJobData.jobs.minSalary)
    } else {
        holder.salary.visibility = android.view.View.INVISIBLE
    }

    holder.bookMarkImage.setImageResource(R.drawable.book_mark_icon)

    if (savedJobData.jobs.expired == true){
        holder.jobExpired.visibility = View.VISIBLE
    }

//    holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time", "Part Time"))
    when(savedJobData.jobs.employmentType){
        "full_time" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time"))
        "part_time" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Part Time"))
        "contract" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Contract"))
        "temporary" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Temporary"))
        "internship" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Internship"))
        "fresher" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Fresher"))
        else -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf(savedJobData.jobs.employmentType.toString()))
    }
}
private fun buildSalaryRangeText(currency: String?, salaryType: String?, minSalary: Double, maxSalary: Double): String {
    val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault())

    val formattedMinSalary = numberFormat.format(minSalary)
    val formattedMaxSalary = numberFormat.format(maxSalary)

    if (salaryType!=null){
        return "${currency?: ""}$formattedMinSalary.00 - ${currency?: ""}$formattedMaxSalary.00 / ${salaryType?.capitalize() ?: ""}"
    }else{
        return "${currency?: ""}$formattedMinSalary.00 - ${currency?: ""}$formattedMaxSalary.00"
    }

}

private fun buildSalaryText(currency: String?, salaryType: String?, salary: Double? = null): String {
    val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault())

    val formattedSalary = salary?.let { numberFormat.format(it) } ?: ""

    if (salaryType != null) {
        return "${currency ?: ""}$formattedSalary.00 / ${salaryType?.capitalize() ?: ""}"
    }else{
        return "${currency ?: ""}$formattedSalary.00"
    }
}

class SavedJobsViewHolder(itemView: CustomRecommendedJobListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val jobTitle: TextView = itemView.jobTitle
    val companyName: TextView = itemView.companyName
    val bookMarkImage: ImageView = itemView.rightIcon
    val city: TextView = itemView.city
    val salary: TextView = itemView.salary
    val employmentRecycler = itemView.employmentTypeRecycler
    val jobExpired = itemView.expiredJob
    val boostIcon: ImageView = itemView.boost
    val badgeIcon: ImageView = itemView.urgent
    init {
        employmentRecycler.layoutManager = LinearLayoutManager(itemView.root.context, LinearLayoutManager.HORIZONTAL, false)
    }
}