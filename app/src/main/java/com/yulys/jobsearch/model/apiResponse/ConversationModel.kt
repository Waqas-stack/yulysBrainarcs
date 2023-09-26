package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class ConversationModel(
    @SerializedName("message") var message: String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("data") var data: MutableList<ConversationData> = arrayListOf(),
    @SerializedName("pages") var pages: Pagination? = Pagination()
)

data class MessageSendModel(
    @SerializedName("message") var message: String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("data") var data: ConversationData = ConversationData()
)

data class ConversationData(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("message") var message: String? = null,
    @SerializedName("conversation_id") var conversationId: Int? = null,
    @SerializedName("user_id") var userId: Int? = null,
    @SerializedName("read") var read: Boolean? = null,
    @SerializedName("email_sent") var emailSent: Boolean? = null,
    @SerializedName("message_type") var messageType: String? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null,
    @SerializedName("file_url") var fileUrl: String? = null,
    @SerializedName("message_kind") var message_kind: Int? = null
)
