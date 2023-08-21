package com.yulys.jobsearch.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.vinted.actioncable.client.kotlin.ActionCable
import com.vinted.actioncable.client.kotlin.Channel
import com.vinted.actioncable.client.kotlin.Consumer
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.ChatAdapter
import com.yulys.jobsearch.databinding.ActivityChatScreenBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.model.ChatModel
import com.yulys.jobsearch.model.apiResponse.ConversationData
import com.yulys.jobsearch.model.apiResponse.ConversationModel
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.JobApplicantsViewModel
import com.yulys.jobsearch.viewModels.MessengerViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URI
import javax.inject.Inject

@AndroidEntryPoint
class ChatScreen : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityChatScreenBinding
    private val tag = "ChatScreen"
    private val layoutManager by lazy { LinearLayoutManager(this, RecyclerView.VERTICAL, true) }
    private val consumer by lazy {
        val options = Consumer.Options()
        options.connection.headers = mapOf("X-FOO" to "Bar",
            "Origin" to "https://yulys-apis-mobile-apis-wh1fktf.herokuapp.com")
        options.connection.reconnection = true
        ActionCable.createConsumer(URI(Constants.actionCableUrl), options)
    }
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val viewModel: MessengerViewModel by viewModels()
    private lateinit var chatList: MutableList<ConversationData>
    private lateinit var chatAdapter: ChatAdapter
    private var title = ""
    private var conversationId = 0
    private var isScrolling = false
    var currentPage = 1
    var lastPage = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            title = it.getString("title", "")
            conversationId = it.getInt("conversationId", 0)
        }
        init()
        initViewModel()
        setOnClick()
        initializeActionCable()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
        // Terminate connection
        consumer.disconnect()
    }

    private fun init(){
        binding.toolbar.title.text = title
        binding.toolbar.rightMostBtn.visibility = View.GONE
        binding.toolbar.rightMostBtn.setImageResource(R.drawable.video_cam_icon)
        binding.toolbar.rightBtn.visibility = View.GONE
        binding.toolbar.rightBtn.setImageResource(R.drawable.phone_icon)

        binding.chatRecycler.layoutManager = layoutManager
        chatList = mutableListOf()
        chatAdapter = ChatAdapter(chatList, this)
        binding.chatRecycler.adapter = chatAdapter
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.bottomBar.sendBtn.setOnClickListener(this)
        binding.bottomBar.editMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
            }
            true
        }
    }

    /**
     * function to send message
     * */
    private fun sendMessage(){
        val message = binding.bottomBar.editMessage.text.trim().toString()
        if (message.isEmpty()){
            binding.bottomBar.editMessage.error = "Enter message"
            binding.bottomBar.editMessage.requestFocus()
            return
        }

//        val paramsMap: MutableMap<String, Any> = HashMap()
//        paramsMap["Message[message]"] = message
//        paramsMap["conversation_id"] = conversationId
//
//        val json = Gson().toJson(paramsMap)
        val messageR: RequestBody = message.toRequestBody("text/plain".toMediaTypeOrNull())
        val conversationId: RequestBody = conversationId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        viewModel.sendMessage(sessionManager.getValue(SessionManager.tokenKey), messageR, conversationId)
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.conversationResponse.observe(this) {
            if (it.status == 200){
                it.pages?.let { pagination ->
                    currentPage = pagination.currentPage!!
                    lastPage = pagination.totalPages!!
                }
                if (it.data.size > 0) {
                    binding.NoDataFoundLay.visibility = View.GONE
                    chatList.addAll(it.data)
                }else {
                    binding.NoDataFoundLay.visibility = View.VISIBLE
                }
                chatAdapter.updateList(chatList)
                binding.chatRecycler.scrollToPosition(0)
            }else {
                Toast.makeText(this@ChatScreen, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.messageSendResponse.observe(this) {
            if (it.status == 200){
                chatList.add(0,it.data)
                chatAdapter.notifyItemInserted(0)
                binding.bottomBar.editMessage.setText("")
                binding.chatRecycler.scrollToPosition(0)
            }else {
                Toast.makeText(this@ChatScreen, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (it) {
                loadingDialog.show(supportFragmentManager, "LoadingDialog")
            } else {
                loadingDialog.dismiss()
            }
        }

        callConversationApi()
    }

    private fun callConversationApi(){
        viewModel.showConversation(sessionManager.getValue(SessionManager.tokenKey), conversationId, currentPage)
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.conversationResponse.removeObservers(this)
        viewModel.messageSendResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    /**
     * function to initialize action cable to receive messages
     * */
    private fun initializeActionCable(){

        val cableChannel = Channel("ChatConversationChannel")
        val subscription = consumer.subscriptions.create(cableChannel)

        subscription.onConnected = {
            // Called when the subscription has been successfully completed
            Log.d(tag, "connected")
        }

        subscription.onRejected = {
            // Called when the subscription is rejected by the server
            Log.d(tag, "rejected")
        }

        subscription.onReceived = { data: Any? ->
            Log.d(tag, "received $data")
        }

        subscription.onDisconnected = {
            // Called when the subscription has been closed
            Log.d(tag, "disconnected")
        }

        subscription.onFailed = { error ->
            // Called when the subscription encounters any error
            Log.e(tag, "failed with error: $error")
        }
        consumer.connect()
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                finish()
            }
            R.id.sendBtn -> {
                sendMessage()
            }
        }
    }
}