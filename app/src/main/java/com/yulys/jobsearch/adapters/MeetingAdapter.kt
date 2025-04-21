package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomMeetingListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.MeetingData
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager

class MeetingAdapter(private val sessionManager: SessionManager) : ListAdapter<MeetingData, MeetingViewHolder>(DIFFUTIL_CALLBACK) {

    var meetingItemListener: ItemClickListener? = null

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<MeetingData>() {
            override fun areItemsTheSame(oldItem: MeetingData, newItem: MeetingData) =
                oldItem.id == newItem.id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: MeetingData, newItem: MeetingData) =
                oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeetingViewHolder {
        val view = CustomMeetingListViewBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        val holder = MeetingViewHolder(view)
        holder.itemView.setOnClickListener {
            if (meetingItemListener != null) {
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    meetingItemListener!!.onClick(position)
            }
        }

        holder.link.setOnClickListener {
            if (getItem(holder.adapterPosition)?.meet_link != null && getItem(holder.adapterPosition)?.status=="accepted") {
                val intent = Intent(Intent.ACTION_VIEW)
                val url = getItem(holder.adapterPosition)?.meet_link
                intent.data = Uri.parse(url)
                intent.setPackage("com.android.chrome") // Explicitly set Chrome package
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                if (intent.resolveActivity(holder.itemView.context.packageManager) != null) {
//                    holder.itemView.context.startActivity(intent)
//                } else {
//                    // If Chrome is not installed, open the link in the default browser
//                    intent.setPackage(null)
//                    holder.itemView.context.startActivity(intent)
//                }
                try {
                    if (intent.resolveActivity(holder.itemView.context.packageManager) != null) {
                        holder.itemView.context.startActivity(intent)
                    } else {
                        // If Chrome is not installed, open the link in the default browser
                        intent.setPackage(null)
                        holder.itemView.context.startActivity(intent)
                    }
                }catch (e: SecurityException) {
                    Toast.makeText(holder.itemView.context, "Permission denied to open the link", Toast.LENGTH_SHORT).show()
                } catch (e: IllegalArgumentException) {
                    Toast.makeText(holder.itemView.context, "Invalid URL", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(holder.itemView.context, "Unable to open link", Toast.LENGTH_SHORT).show()
                }

            }else if (getItem(holder.adapterPosition)?.status == "pending" && sessionManager.getValue(SessionManager.roleKey) == "employer"){
                val intent = Intent(Intent.ACTION_VIEW)
                val url = Constants.baseUrl+"employer/meetings"
                intent.data = Uri.parse(url)
                intent.setPackage("com.android.chrome") // Explicitly set Chrome package
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                try {
                    if (intent.resolveActivity(holder.itemView.context.packageManager) != null) {
                        holder.itemView.context.startActivity(intent)
                    } else {
                        // If Chrome is not installed, open the link in the default browser
                        intent.setPackage(null)
                        holder.itemView.context.startActivity(intent)
                    }
                }catch (e: SecurityException) {
                    Toast.makeText(holder.itemView.context, "Permission denied to open the link", Toast.LENGTH_SHORT).show()
                } catch (e: IllegalArgumentException) {
                    Toast.makeText(holder.itemView.context, "Invalid URL", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(holder.itemView.context, "Unable to open link", Toast.LENGTH_SHORT).show()
                }

            }else {
                Toast.makeText(holder.itemView.context, "Meeting Link is not Available",Toast.LENGTH_SHORT ).show()
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: MeetingViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it, sessionManager)
        }
    }
}

private fun bind(holder: MeetingViewHolder, meetingData: MeetingData, sessionManager: SessionManager) {
    if (sessionManager.getValue(SessionManager.roleKey) == "employer"){
        holder.name.text = createStyledSpannableText("Applicant's Name: ${meetingData.jobseeker_name}",17)
    }else{
//        holder.name.text = createStyledSpannableText("Employer: ${meetingData.employer_name}", 8)
        holder.name.visibility  = View.GONE
    }
    holder.status.text = createStyledSpannableText("Meeting Status: ${meetingData.status!!.capitalize()}",14)
    holder.zone.text = createStyledSpannableText("Time Zone: ${meetingData.zone}", 10)
    if (meetingData.status == "pending" && sessionManager.getValue(SessionManager.roleKey) == "employer"){
        holder.link.text = "Update Link"
    }else{
        holder.link.text = "Link"
    }
    holder.meetingtime.text = createStyledSpannableText( "Time: ", 5)
    holder.time.text = "${meetingData.start_time} - ${meetingData.end_time}"
    holder.date.text = createStyledSpannableText("Date: ${meetingData.date}", 5)
    val maxLength = 77
    val truncatedTitle = meetingData.job_name?.let {
        if (it.length > maxLength) {
            it.substring(0, maxLength) + "…"
        } else {
            it
        }
    } ?: ""
    holder.jobTitle.text = createStyledSpannableText("Job Title: ${truncatedTitle}", 10)
//    holder.jobTitle.text = createStyledSpannableText("Job Title: ${meetingData.job_name}", 10)


}

fun createStyledSpannableText(text: String, boldLength: Int): SpannableString {
    val spannableString = SpannableString(text)
    spannableString.setSpan(ForegroundColorSpan(Color.BLACK), 0, boldLength, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
    spannableString.setSpan(StyleSpan(Typeface.BOLD), 0, boldLength, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
    return spannableString
}

class MeetingViewHolder(itemView: CustomMeetingListViewBinding) :
    RecyclerView.ViewHolder(itemView.root) {
    val name: TextView = itemView.name
    val status: TextView = itemView.status
    val time: TextView = itemView.time
    val zone: TextView = itemView.zone
    val date: TextView = itemView.date
    val link = itemView.link
    val jobTitle = itemView.jobTitle
    val meetingtime = itemView.meetingtime
}
