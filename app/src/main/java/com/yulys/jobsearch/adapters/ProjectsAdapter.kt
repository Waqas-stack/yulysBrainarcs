package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomCertificateListViewBinding
import com.yulys.jobsearch.databinding.CustomProjectListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiResponse.Certification
import com.yulys.jobsearch.model.apiResponse.Projects
import com.yulys.jobsearch.model.apiResponse.Publications

class ProjectsAdapter(private var list: MutableList<Projects>, private val isEdit: Boolean):
    RecyclerView.Adapter<ProjectsAdapter.ProjectsViewHolder>() {

    var itemClickListener: StatusListener? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectsViewHolder {
        val view = CustomProjectListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = ProjectsViewHolder(view)
        holder.editIcon.setOnClickListener {
            val position = holder.adapterPosition
            if(position != RecyclerView.NO_POSITION) {
                itemClickListener?.onStatus(Pair(position.toString(),"edit"))
            }
        }

        holder.showProjectBtn.setOnClickListener {
            val position = holder.adapterPosition
            if(position != RecyclerView.NO_POSITION) {
                itemClickListener?.onStatus(Pair(position.toString(),"showProject"))
            }
        }
        return holder
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ProjectsViewHolder, position: Int) {
        val model = list[position]
        holder.title.text = model.project_name
        if (model.currently_ongoing == false){
            holder.startEndDate.text = "${model.start_date} - ${model.end_date}"
        }else{
            holder.startEndDate.text = "${model.start_date} - Ongoing"
        }


        if (isEdit) {
            holder.editIcon.visibility = View.VISIBLE
        }else {
            holder.editIcon.visibility = View.GONE
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Projects>){
        this.list = newList
        notifyDataSetChanged()
    }


    class ProjectsViewHolder(itemView: CustomProjectListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val title: TextView = itemView.title
        val companyName: TextView = itemView.companyName
        val startEndDate: TextView = itemView.startEndDate
        val editIcon: ImageView = itemView.rightIcon
        val showProjectBtn: TextView = itemView.showProjectBtn

    }
}