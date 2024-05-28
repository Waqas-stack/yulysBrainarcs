package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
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
import com.yulys.jobsearch.databinding.CustomApplicantListViewBinding
import com.yulys.jobsearch.databinding.CustomEducationListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.Experience
import com.yulys.jobsearch.model.apiResponse.JobData


class EducationAdapter(private var list: MutableList<Education>, private val isEdit: Boolean): RecyclerView.Adapter<EducationAdapter.EducationViewHolder>() {

    var context: Context?=null
    var itemClickListener: ItemClickListener? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EducationViewHolder {
        context = parent.context
        val view = CustomEducationListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = EducationViewHolder(view)

        holder.editIcon.setOnClickListener {
            val position = holder.adapterPosition
            if(position != RecyclerView.NO_POSITION) {
                itemClickListener?.onClick(position)
            }
        }
        return holder
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: EducationViewHolder, position: Int) {
        val education = list[position]
//        holder.title.text = education.degree
        holder.universityName.text = education.institution
        if (education.continues == false){
            holder.startEndDate.text = "${education.study_from} - ${education.study_to}"
        }else{
            holder.startEndDate.text = "${education.study_from} - Present"
        }

       if (education.is_verified){
           val spannableStringBuilder = SpannableStringBuilder(education.degree+" ")
           val drawable = context!!.resources.getDrawable(R.drawable.verified_badge)

           // Set bounds on the drawable to define the size
           val size = context!!.resources.getDimensionPixelSize(R.dimen.image_size) // Adjust the size as per your requirement
           drawable.setBounds(0, 0, size, size)

           // Set ImageSpan with verified_badge drawable
           spannableStringBuilder.setSpan(
               ImageSpan(drawable, ImageSpan.ALIGN_CENTER),
               spannableStringBuilder.length - 1,
               spannableStringBuilder.length,
               0
           )

           // Set the SpannableStringBuilder to the TextView
           holder.title.text = spannableStringBuilder
       }else{
           holder.title.text = education.degree
       }

        if (isEdit) {
            holder.editIcon.visibility = View.VISIBLE
        }else {
            holder.editIcon.visibility = View.GONE
        }

    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Education>){
        this.list = newList
        notifyDataSetChanged()
    }



    class EducationViewHolder(itemView: CustomEducationListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val title: TextView = itemView.title
        val universityName: TextView = itemView.universityName
        val startEndDate: TextView = itemView.startEndDate
        val cgpa: TextView = itemView.cgpa
        val editIcon: ImageView = itemView.rightIcon
//        val badgeIcon: ImageView = itemView.badgeIcon

    }
}

