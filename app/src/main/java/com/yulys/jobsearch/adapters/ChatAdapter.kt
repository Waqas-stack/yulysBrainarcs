package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.ChatModel
import com.yulys.jobsearch.model.apiResponse.ConversationData
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils


class ChatAdapter(private var list: MutableList<ConversationData>, val context: Context): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val sessionManager by lazy { SessionManager(context) }

    override fun getItemViewType(position: Int): Int {
        val model = list[position]
        when(model.message_kind){
            1, 2 -> {
                return if(model.userId == sessionManager.getIntValue(SessionManager.userIdKey)) {
                    // If the current user is the sender of the message
                    Constants.VIEW_TYPE_PDF_SENT
                } else {
                    Constants.VIEW_TYPE_PDF_RECEIVED
                }
            }
            0 -> { // for simple test message
                return if(model.userId == sessionManager.getIntValue(SessionManager.userIdKey)) {
                    // If the current user is the sender of the message
                    Constants.VIEW_TYPE_MESSAGE_SENT
                } else {
                    Constants.VIEW_TYPE_MESSAGE_RECEIVED
                }
            }
        }
        return super.getItemViewType(position)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val view: View

        when(viewType){
            Constants.VIEW_TYPE_MESSAGE_SENT -> {
                view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.custom_text_send_chat_list_view, parent, false)
                val holder = SentMessageHolder(view)

                return holder
            }
            Constants.VIEW_TYPE_MESSAGE_RECEIVED -> {
                view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.custom_text_received_chat_list_view, parent, false)
                val holder = ReceivedMessageHolder(view)

                return holder
            }
            Constants.VIEW_TYPE_PDF_SENT -> {
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.custom_pdf_send_chat_list_view, parent, false)
            val holder = SentPdfHolder(view)
                holder.pdfImage.setOnClickListener {
                    val position = holder.adapterPosition
                    if (position != RecyclerView.NO_POSITION){
                        list[position].fileUrl?.let {
                            Toast.makeText(context, "downloading started", Toast.LENGTH_SHORT).show()
                            Utils.downloadFile(context, it)
                        }?: {  Toast.makeText(context, "pdf url is empty or null", Toast.LENGTH_SHORT).show() }
                    }
                }
            return holder

            }
            Constants.VIEW_TYPE_PDF_RECEIVED -> {
                view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.custom_pdf_received_chat_list_view, parent, false)
                val holder = ReceivedPdfHolder(view)
                holder.pdfImage.setOnClickListener {
                    val position = holder.adapterPosition
                    if (position != RecyclerView.NO_POSITION){
                        list[position].fileUrl?.let {
                            Toast.makeText(context, "downloading started", Toast.LENGTH_SHORT).show()
                            Utils.downloadFile(context, it)
                        }?: {  Toast.makeText(context, "pdf url is empty or null", Toast.LENGTH_SHORT).show() }
                    }
                }
                return holder

            }
            else ->{
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.custom_text_send_chat_list_view, parent, false)
            val holder = SentMessageHolder(view)

            return holder
            }
        }

    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val model = list[position]
        when(getItemViewType(position)){
            Constants.VIEW_TYPE_MESSAGE_SENT ->{
                val sentMessageHolder = holder as SentMessageHolder
                sentMessageHolder.messageText.text = model.message

            }
            Constants.VIEW_TYPE_MESSAGE_RECEIVED ->{
                val receivedMessageHolder = holder as ReceivedMessageHolder
                receivedMessageHolder.receiveMessageText.text = model.message
            }

            Constants.VIEW_TYPE_PDF_SENT ->{
                val sentPdfHolder = holder as SentPdfHolder
                if (model.message!!.isEmpty()){
                    sentPdfHolder.messageText.visibility = View.GONE
                }else {
                    sentPdfHolder.messageText.text = model.message
                }
                model.fileUrl?.let {
                    sentPdfHolder.pdfName.text = Utils.getFileNameFromLink(it)
                }

            }
            Constants.VIEW_TYPE_PDF_RECEIVED ->{
                val receivedPdfHolder = holder as ReceivedPdfHolder
                if (model.message!!.isEmpty()){
                    receivedPdfHolder.receiveMessageText.visibility = View.GONE
                }else {
                    receivedPdfHolder.receiveMessageText.text = model.message
                }
                model.fileUrl?.let {
                    receivedPdfHolder.pdfName.text = Utils.getFileNameFromLink(it)
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<ConversationData>){
        this.list = newList
        notifyDataSetChanged()
    }

}

private class SentMessageHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    var messageText: TextView = itemView.findViewById(R.id.text_message_body)
}

private class ReceivedMessageHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    var receiveMessageText: TextView = itemView.findViewById(R.id.text_message_body)

}

private class SentPdfHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    var messageText: TextView = itemView.findViewById(R.id.text_message_body)
    var pdfName: TextView = itemView.findViewById(R.id.pdfName)
    var pdfImage: ImageView = itemView.findViewById(R.id.pdfImage)
}

private class ReceivedPdfHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    var receiveMessageText: TextView = itemView.findViewById(R.id.text_message_body)
    var pdfName: TextView = itemView.findViewById(R.id.pdfName)
    var pdfImage: ImageView = itemView.findViewById(R.id.pdfImage)

}