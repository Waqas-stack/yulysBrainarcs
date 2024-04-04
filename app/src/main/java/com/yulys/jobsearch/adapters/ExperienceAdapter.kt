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
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.CustomEducationListViewBinding
import com.yulys.jobsearch.databinding.CustomExperienceListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.Certification
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.Experience

class ExperienceAdapter(private var list: MutableList<Experience>, private val isEdit: Boolean):
    RecyclerView.Adapter<ExperienceAdapter.ExperienceViewHolder>() {

    var context: Context?=null
    var itemClickListener: ItemClickListener? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExperienceViewHolder {
        context = parent.context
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
//        holder.title.text = experience.job_title
        holder.companyName.text = experience.company_name
        if (experience.current_work == false){
            holder.startEndDate.text = "${experience.starting} - ${experience.ending}"
        }else{
            holder.startEndDate.text = "${experience.starting} - Present"
        }

        if (experience.is_verified){
            val spannableStringBuilder = SpannableStringBuilder(experience.job_title+" ")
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
            holder.title.text = experience.job_title
        }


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
