package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.CustomRecommendedJobListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.JobItemClickType
import java.text.NumberFormat
import java.util.Locale

class SearchJobAdapter : ListAdapter<JobData, SearchJobViewHolder>(DIFFUTIL_CALLBACK) {

    var jobItemListener: JobItemListener? = null

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<JobData>() {
            override fun areItemsTheSame(oldItem: JobData,
                                         newItem: JobData
            ) = oldItem.id == newItem.id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: JobData,
                                            newItem: JobData
            ) = oldItem == newItem

//            override fun getChangePayload(
//                oldItem: JobData,
//                newItem: JobData
//            ): Any? {
//                if (oldItem.bookMark != newItem.bookMark) {
//                    return UpdatePayloads.BookMark(newItem.bookMark!!)
//                }
//
//                return null
//            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchJobViewHolder {
        val view = CustomRecommendedJobListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = SearchJobViewHolder(view)

        holder.bookMarkImage.setOnClickListener {
            if (jobItemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    jobItemListener!!.onItemClick(position, currentList[position], JobItemClickType.BookMark)
            }
        }
        holder.itemView.setOnClickListener {
            if (jobItemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    jobItemListener!!.onItemClick(position, currentList[position], JobItemClickType.ItemClick)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: SearchJobViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }


    }

    override fun onBindViewHolder(
        holder: SearchJobViewHolder,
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

private fun bind(holder: SearchJobViewHolder, jobData: JobData){
    val maxLength = 77
    val truncatedTitle = jobData.jobTitle?.let {
        if (it.length > maxLength) {
            it.substring(0, maxLength) + "…"
        } else {
            it
        }
    } ?: "" // Fallback to empty string if null

    holder.jobTitle.text = truncatedTitle
//    holder.jobTitle.text = jobData.jobTitle
    holder.companyName.text = jobData.jobCompany
    if (jobData.state_name != null){
        holder.city.text = "${(jobData.state_name?: "")},  ${(jobData.country_name?: "")}"
    }else{
        holder.city.text = "${(jobData.state_name?: "")}  ${(jobData.country_name?: "")}"
    }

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
//    val boostJob = jobData.boostJob
    if (jobData.job_type=="boost" && jobData.job_status==true) {
        if (jobData.badgeStatus == true){
            holder.badgeIcon.visibility = View.VISIBLE
            holder.boostIcon.visibility = View.GONE
        }
        else{
//            holder.boostIcon.visibility = View.VISIBLE
            holder.badgeIcon.visibility = View.GONE
        }
    }else{
        holder.boostIcon.visibility = View.GONE
        holder.badgeIcon.visibility = View.GONE
    }
//    if (recommendedJobModel.bookMark!!){
//        holder.bookMarkImage.setImageResource(R.drawable.book_mark_icon)
//    }else {
//        holder.bookMarkImage.setImageResource(R.drawable.saved_job_icon)
//    }

    when(jobData.employmentType){
        "full_time" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Full Time"))
        "part_time" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Part Time"))
        "contract" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Contract"))
        "temporary" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Temporary"))
        "internship" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Internship"))
        "fresher" -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf("Fresher"))
        else -> holder.employmentRecycler.adapter = EmploymentTypeAdapter(arrayListOf(jobData.employmentType.toString()))
    }

    if(jobData.expired == true){
        holder.expiredJob.visibility = View.VISIBLE
    }else{
        holder.expiredJob.visibility = View.GONE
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

class SearchJobViewHolder(itemView: CustomRecommendedJobListViewBinding) : RecyclerView.ViewHolder(itemView.root) {

    val jobTitle: TextView = itemView.jobTitle
    val companyName: TextView = itemView.companyName
    val bookMarkImage: ImageView = itemView.rightIcon
    val city: TextView = itemView.city
    val salary: TextView = itemView.salary
    val employmentRecycler = itemView.employmentTypeRecycler
    val expiredJob: TextView = itemView.expiredJob
    val boostIcon: ImageView = itemView.boost
    val badgeIcon: ImageView = itemView.urgent

    init {
        employmentRecycler.layoutManager = LinearLayoutManager(itemView.root.context, LinearLayoutManager.HORIZONTAL, false)
    }



}