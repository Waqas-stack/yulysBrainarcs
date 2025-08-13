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
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.JobData
import java.text.NumberFormat
import java.util.Locale

class ApplicantAdapter : ListAdapter<JobData, ApplicantViewHolder>(DIFFUTIL_CALLBACK) {

    var itemClickListener: ItemClickListener? = null

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<JobData>() {
            override fun areItemsTheSame(oldItem: JobData,
                                         newItem: JobData
            ) = oldItem.id == newItem.id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: JobData,
                                            newItem: JobData
            ) = oldItem == newItem

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApplicantViewHolder {
        val view = CustomApplicantListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = ApplicantViewHolder(view)

        holder.itemView.setOnClickListener {
            if (itemClickListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemClickListener!!.onClick(position)
            }

        }
        return holder
    }

    override fun onBindViewHolder(holder: ApplicantViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }
}

private fun bind(holder: ApplicantViewHolder, jobData: JobData){
    holder.jobTitle.text = jobData.jobTitle
    holder.companyName.text = jobData.jobCompany
    holder.city.text = "${jobData.state_name}, ${jobData.country_name}"
    holder.applicantCount.text = "${jobData.applicants}"
//    lateinit var salary_type : String
//    if (jobData.salary_type != null){
//        salary_type = "/" + jobData.salary_type
//    } else{
//        salary_type = ""
//    }
//    holder.salary.text = "$"+ jobData.minSalary +" - $"+ jobData.maxSalary + salary_type
    if (jobData.minSalary != null && jobData.maxSalary != null) {
        holder.salary.text = buildSalaryRangeText(jobData.currency, jobData.salary_type,
            jobData.minSalary!!.toDouble(), jobData.maxSalary!!.toDouble()
        )
    } else if (jobData.minSalary == null && jobData.maxSalary != null) {
        holder.salary.text = buildSalaryText(jobData.currency, jobData.salary_type)
    } else if (jobData.minSalary != null && jobData.maxSalary == null) {
        holder.salary.text = buildSalaryText(jobData.currency, jobData.salary_type, jobData.minSalary)
    } else {
        holder.salary.visibility = android.view.View.INVISIBLE
    }


    when(jobData.employmentType){
        "full_time" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time"))
        "part_time" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Part Time"))
        "contract" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Contract"))
        "temporary" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Temporary"))
        "internship" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Internship"))
        "fresher" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Fresher"))
        else -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf(jobData.employmentType.toString()))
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

class ApplicantViewHolder(itemView: CustomApplicantListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val jobTitle: TextView = itemView.jobTitle
    val companyName: TextView = itemView.companyName
    val city: TextView = itemView.city
    val salary: TextView = itemView.salary
    val applicantCount: TextView = itemView.applicantCount
    val employmentRecycler = itemView.employmentTypeRecycler
    init {
        employmentRecycler.layoutManager = LinearLayoutManager(itemView.root.context, LinearLayoutManager.HORIZONTAL, false)
    }

}