package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomCertificateListViewBinding
import com.yulys.jobsearch.databinding.CustomExperienceListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.Certification
import com.yulys.jobsearch.model.apiResponse.Experience
import com.yulys.jobsearch.model.apiResponse.Projects

class CertificateAdapter(private var list: MutableList<Certification>, private val isEdit: Boolean):
    RecyclerView.Adapter<CertificateAdapter.CertificateViewHolder>() {

    var itemClickListener: ItemClickListener? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CertificateViewHolder {
        val view = CustomCertificateListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = CertificateViewHolder(view)
        holder.editIcon.setOnClickListener {
            val position = holder.adapterPosition
            if(position != RecyclerView.NO_POSITION) {
                itemClickListener?.onClick(position)
            }
        }
        return holder
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: CertificateViewHolder, position: Int) {
        val model = list[position]
        holder.title.text = model.certificate_name
        holder.companyName.text = model.institute

        if (isEdit) {
            holder.editIcon.visibility = View.VISIBLE
        }else {
            holder.editIcon.visibility = View.GONE
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Certification>){
        this.list = newList
        notifyDataSetChanged()
    }


    class CertificateViewHolder(itemView: CustomCertificateListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val title: TextView = itemView.title
        val companyName: TextView = itemView.companyName
        val editIcon: ImageView = itemView.rightIcon

    }
}
