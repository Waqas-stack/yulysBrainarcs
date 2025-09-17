package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.content.Intent
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.StripeActivity
import com.yulys.jobsearch.databinding.CustomRecommendedJobListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.JobItemListener
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.JobItemClickType
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale
enum class BoostStatus {
    pause,
    resume,
    close,
    badge
}
class PostedJobsAdapter : RecyclerView.Adapter<PostedJobsAdapter.PostedJobViewHolder>() {

    var list: MutableList<JobData> = mutableListOf()
    var itemListener: JobItemListener? = null
    var onBoostClick: ((JobData) -> Unit)? = null
    var onStatusBoostClick: ((JobData, BoostStatus) -> Unit)? = null
    var onBoostRedirectClick: ((JobData) -> Unit)? = null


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

        holder.matchingBtn.setOnClickListener {
            if (itemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemListener!!.onItemClick(position, list[position], JobItemClickType.Matching)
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

        holder.boostJobBtn.setOnClickListener {
            val position = holder.adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                onBoostClick?.invoke(list[position])
            }
        }

        holder.boostJobDefaulterBtn.setOnClickListener {
            val position = holder.adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                val context = holder.itemView.context
                Toast.makeText(context, "You can't Boost your job. kindly check your card's issue", Toast.LENGTH_SHORT).show()
            }
        }

        holder.urgentHiringJob.setOnClickListener {
            val position = holder.adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                onStatusBoostClick?.invoke(list[position], BoostStatus.badge)
            }
        }

        holder.closeJob.setOnClickListener {
            val position = holder.adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                onStatusBoostClick?.invoke(list[position], BoostStatus.close)
            }
        }

        holder.pauseJob.setOnClickListener {
            val position = holder.adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                onStatusBoostClick?.invoke(list[position], BoostStatus.pause)
            }
        }

        holder.resumeJob.setOnClickListener {
            val position = holder.adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                onStatusBoostClick?.invoke(list[position], BoostStatus.resume)
            }
        }

        holder.scheduleJobBtn.setOnClickListener {
            val position = holder.adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                val context = holder.itemView.context
                Toast.makeText(context, "Boost is scheduled and will go live shortly", Toast.LENGTH_SHORT).show()
            }
        }


//        holder.redirectJobBtn.setOnClickListener {
//            val position = holder.adapterPosition
//            if (position != RecyclerView.NO_POSITION) {
//                onBoostRedirectClick?.invoke(list[position])
//                val context = holder.itemView.context
//                Toast.makeText(context, "Please Add Card for Boosting", Toast.LENGTH_SHORT).show()
//                val intent = Intent(context, StripeActivity::class.java)
//                 intent.putExtra("job_id", list[position].id)
//                context.startActivity(intent)
//            }
//        }

        holder.redirectJobBtn.setOnClickListener {
            val position = holder.adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                onBoostRedirectClick?.invoke(list[position])
            }
        }


        return holder
    }

    override fun onBindViewHolder(holder: PostedJobViewHolder, position: Int) {
        val model = list[position]

        holder.jobTitle.text = model.jobTitletrun
        holder.companyName.text = model.jobCompany
        holder.deleteIcon.visibility = View.VISIBLE
        holder.scheduleJobBtn.visibility = View.GONE
        holder.redirectJobBtn.visibility = View.GONE
        holder.boostJobDefaulterBtn.visibility = View.GONE

        model.city?.let {
            if (it.isEmpty()){
                holder.city.text = "${(model.state?: "")}, ${(model.country_name?: "")}"
            }else {
                holder.city.text = "${(model.city?: "")}, ${(model.country?: "")}"
            }
        }?: {
            holder.city.text = "${(model.state_name?: "")}, ${(model.country_name?: "")}"
        }

        if (model.skills.isEmpty()){
            holder.matchingBtn.visibility = View.GONE
        }else{
            holder.matchingBtn.visibility = View.VISIBLE
        }

//        holder.salary.text = (model.currency?: "") + model.minSalary +" - " + (model.currency?: "") + model.maxSalary + " " + (model.salary_type?.capitalize() ?: "")
        if (model.minSalary != null && model.maxSalary != null) {
            holder.salary.text = buildSalaryRangeText(model.currency, model.salary_type,
                model.minSalary!!.toDouble(), model.maxSalary!!.toDouble()
            )
        }
        else if (model.minSalary == null && model.maxSalary != null) {
            holder.salary.text = buildSalaryText(model.currency, model.salary_type)
        }
        else if (model.minSalary != null && model.maxSalary == null) {
            holder.salary.text = buildSalaryText(model.currency, model.salary_type, model.minSalary)
        }
        else {
            holder.salary.visibility = android.view.View.INVISIBLE
        }

        holder.applicantCount.text = model.applicants.toString()
        if(model.job_type=="free"){
            holder.editIcon.visibility = View.VISIBLE
            if(model.card==true){
                holder.boostJobBtn.visibility = View.VISIBLE
                holder.redirectJobBtn.visibility = View.GONE
            }
            else{
                holder.boostJobBtn.visibility = View.GONE
                holder.redirectJobBtn.visibility = View.VISIBLE
            }

            if(model.userDefaulter==true){
                holder.boostJobBtn.visibility = View.GONE
                holder.redirectJobBtn.visibility = View.GONE
                holder.boostJobDefaulterBtn.visibility = View.VISIBLE
            }
            holder.urgentHiringJob.visibility = View.GONE
            holder.closeJob.visibility = View.GONE
            holder.pauseJob.visibility = View.GONE
            holder.resumeJob.visibility = View.GONE
            holder.matchingBtn.visibility = View.VISIBLE
            holder.expiredJob.visibility = View.GONE
        }


        else if(model.job_type=="boost"){
            holder.editIcon.visibility = View.VISIBLE
            holder.boostJobBtn.visibility = View.GONE
            holder.deleteIcon.visibility = View.GONE
            if(model.futureBoost==true){
                holder.closeJob.visibility = View.GONE
                holder.pauseJob.visibility = View.GONE
                holder.resumeJob.visibility = View.GONE
                holder.urgentHiringJob.visibility = View.GONE
                holder.scheduleJobBtn.visibility = View.VISIBLE
                holder.deleteIcon.visibility = View.VISIBLE
            }
            else if(model.job_status==true){
                holder.closeJob.visibility = View.VISIBLE
                holder.pauseJob.visibility = View.VISIBLE
                holder.resumeJob.visibility = View.GONE
                if (model.job_type=="boost" && model.badgeStatus==false){
                    holder.urgentHiringJob.visibility = View.VISIBLE
                }
                else{
                    holder.urgentHiringJob.visibility = View.GONE
                }
            }
            else{

                holder.urgentHiringJob.visibility = View.GONE
                holder.closeJob.visibility = View.VISIBLE
                holder.pauseJob.visibility = View.GONE
                holder.resumeJob.visibility = View.VISIBLE
            }


            holder.matchingBtn.visibility = View.VISIBLE
            holder.expiredJob.visibility = View.GONE
        }
        else if(model.job_type=="close"){
            holder.editIcon.visibility = View.GONE
            holder.boostJobBtn.visibility = View.GONE
            holder.closeJob.visibility = View.GONE
            holder.pauseJob.visibility = View.GONE
            holder.resumeJob.visibility = View.GONE
            holder.urgentHiringJob.visibility = View.GONE
            holder.expiredJob.visibility = View.GONE
            holder.matchingBtn.visibility = View.VISIBLE
        }

        holder.reviewtext.visibility = View.GONE




        if (model.spamstatus == "unchecked" || model.spamstatus == "spam" || model.spamstatus == "too_many" ) {
            // Show review text and edit icon
            holder.editIcon.visibility = View.VISIBLE
            holder.reviewtext.visibility = View.VISIBLE

            // Hide unnecessary buttons
            holder.boostJobBtn.visibility = View.GONE
            holder.closeJob.visibility = View.GONE
            holder.pauseJob.visibility = View.GONE
            holder.resumeJob.visibility = View.GONE
            holder.urgentHiringJob.visibility = View.GONE
            holder.expiredJob.visibility = View.GONE
            holder.matchingBtn.visibility = View.GONE
            holder.deleteIcon.visibility = View.GONE
            holder.scheduleJobBtn.visibility = View.GONE

            // Set review text
            val reviewText = model.spamreason.takeIf { !it.isNullOrEmpty() } ?: "Reason not available"
//            holder.reviewtext.text = "Your job is currently under review due to\n$locationText"
            holder.reviewtext.visibility = View.VISIBLE

            holder.reviewtext.text = "$reviewText"


            // Adjust employmentRecycler top margin to 42dp
//            val params = holder.employmentRecycler.layoutParams as ConstraintLayout.LayoutParams
//            val scale = holder.itemView.context.resources.displayMetrics.density
//            params.topMargin = (42 * scale + 0.5f).toInt()
//            holder.employmentRecycler.layoutParams = params
        } else {
            // If not spam/unchecked, hide review text and reset margin
            holder.reviewtext.visibility = View.GONE
            holder.reviewtext.text=""
//            val params = holder.employmentRecycler.layoutParams as ConstraintLayout.LayoutParams
//            params.topMargin = 0
//            holder.employmentRecycler.layoutParams = params
        }


//        if (model.spamstatus == "unchecked" || model.spamstatus == "spam") {
//            holder.editIcon.visibility = View.VISIBLE
////                holder.city.text = "${(model.state_name?: "")}, ${(model.country_name?: "")}"
////                holder.expiredJob.visibility = View.VISIBLE
//
////                holder.salary.visibility = android.view.View.INVISIBLE
//            holder.boostJobBtn.visibility = View.GONE
//            holder.closeJob.visibility = View.GONE
//            holder.pauseJob.visibility = View.GONE
//            holder.resumeJob.visibility = View.GONE
//            holder.urgentHiringJob.visibility = View.GONE
//            holder.expiredJob.visibility = View.GONE
//            holder.matchingBtn.visibility = View.GONE
//            holder.deleteIcon.visibility = View.GONE
//            holder.reviewtext.visibility = View.VISIBLE
////            holder.salary.visibility = View.GONE
////                val locationText = "${model.spamreason ?: ""}"
//            val locationText = model.spamreason.takeIf { !it.isNullOrEmpty() } ?: "Reason not available"
////            holder.reviewtext.text = "Job is under review due to\n$locationText"
//            holder.reviewtext.text = "Your job is currently under review due to\n$locationText"
////                val locationText = model.spamreason ?: ""
////                holder.salary.text = "Job is under review due to\n$locationText"
////            holder.reviewtext.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
////            holder.reviewtext.setTextColor(ContextCompat.getColor(holder.reviewtext.context, R.color.green_application_rejected))
//        }

//        if (model.spamstatus != null) {   // check value aa rahi hai ya nahi
//
//        }

//        else if(model.spamstatus=="unchecked" && model.spamstatus=="spam"){
//            holder.editIcon.visibility = View.GONE
//            holder.boostJobBtn.visibility = View.GONE
//            holder.closeJob.visibility = View.GONE
//            holder.pauseJob.visibility = View.GONE
//            holder.resumeJob.visibility = View.GONE
//            holder.urgentHiringJob.visibility = View.GONE
//            holder.expiredJob.visibility = View.GONE
//            holder.matchingBtn.visibility = View.GONE
//        }


        if(model.expired == true){
            holder.editIcon.visibility = View.INVISIBLE
            holder.boostJobBtn.visibility = View.GONE
            holder.urgentHiringJob.visibility = View.GONE
            holder.closeJob.visibility = View.GONE
            holder.pauseJob.visibility = View.GONE
            holder.resumeJob.visibility = View.GONE
            holder.matchingBtn.visibility = View.GONE
            holder.expiredJob.visibility = View.VISIBLE
            holder.deleteIcon.visibility = View.VISIBLE
        }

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
        val reviewtext: TextView = itemView.reviewtext
        val applicants: TextView = itemView.applicants
        val applicantCount: TextView = itemView.applicantCount
        val employmentRecycler = itemView.employmentTypeRecycler
        val matchingBtn: TextView = itemView.matchingBtn
        val expiredJob: TextView = itemView.expiredJob
        val closeJob: TextView = itemView.closeJob
        val pauseJob: TextView = itemView.pauseJob
        val resumeJob: TextView = itemView.resumeJob
        val urgentHiringJob: TextView = itemView.urgentHiringJob
        val boostJobBtn: TextView = itemView.boostJobBtn
        val scheduleJobBtn: TextView = itemView.scheduleJob
        val redirectJobBtn: TextView = itemView.redirectPage
        val boostJobDefaulterBtn: TextView = itemView.boostJobDefaulterBtn


        init {
            editIcon.visibility = View.VISIBLE
            applicants.visibility = View.VISIBLE
            applicantCount.visibility = View.VISIBLE
            deleteIcon.setImageResource(R.drawable.delete_icon)
            employmentRecycler.layoutManager = LinearLayoutManager(itemView.root.context, LinearLayoutManager.HORIZONTAL, false)
//            deleteIcon.visibility = View.GONE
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

}
