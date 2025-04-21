package com.yulys.jobsearch.activities

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import android.widget.AbsListView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.vinted.actioncable.client.kotlin.ActionCable
import com.vinted.actioncable.client.kotlin.Channel
import com.vinted.actioncable.client.kotlin.Consumer
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.ChatAdapter
import com.yulys.jobsearch.databinding.ActivityChatScreenBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.ChatModel
import com.yulys.jobsearch.model.apiResponse.ConversationData
import com.yulys.jobsearch.model.apiResponse.ConversationModel
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.JobApplicantsViewModel
import com.yulys.jobsearch.viewModels.MessengerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.net.URI
import javax.inject.Inject

@AndroidEntryPoint
class ChatScreen : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityChatScreenBinding
    private val tag = "ChatScreen"
    private var myPdfPath: String = ""
    private val layoutManager by lazy { LinearLayoutManager(this, RecyclerView.VERTICAL, true) }
    private val consumer by lazy {
        val options = Consumer.Options()
        options.connection.headers = mapOf("X-FOO" to "Bar",
            "Origin" to "https://yulys.com")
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
    private var status = ""
    private var type = "message"
    private var conversationId = 0
    private var isScrolling = false
    var currentPage = 1
    var lastPage = 0
    private var checkscroll = 1
    private var checksendmessage = 0

    private val pdfLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let {
                val pdfUri: Uri? = it.data
                pdfUri?.let { uri ->
                    val fileName = Utils.getPdfFileName(this, uri)
                    val fileExtension = Utils.getFileExtension(fileName)
                    if (fileExtension == "doc" || fileExtension == "docx" || fileExtension == "pdf") {
                        type = "pdf"
                        binding.bottomBar.typeLay.mainLay.visibility = View.VISIBLE
                        binding.bottomBar.typeLay.typeText.text = fileName
                        myPdfPath = Utils.getPathFromUri(this, uri, fileExtension).toString()
                    }else {
                        Toast.makeText(this, "please select document only", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private val requestStoragePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                selectPDF()
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            status = it.getString("status", "")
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
        binding.bottomBar.attachmentImage.visibility = View.INVISIBLE
        binding.toolbar.rightBtn.setImageResource(R.drawable.phone_icon)

        binding.chatRecycler.layoutManager = layoutManager
        chatList = mutableListOf()
        chatAdapter = ChatAdapter(chatList, this)
        binding.chatRecycler.adapter = chatAdapter

        binding.chatRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == AbsListView.OnScrollListener.SCROLL_STATE_TOUCH_SCROLL) {
                    isScrolling = true
                }
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val currentItems: Int = layoutManager.childCount
                val totalItems: Int = layoutManager.itemCount
                val scrollOutItems: Int = layoutManager.findFirstVisibleItemPosition()
                if (isScrolling && currentItems + scrollOutItems == totalItems) {
                    isScrolling = false
                    if (currentPage < lastPage) {
                        currentPage++
                        lifecycleScope.launch {
//                            delay(1000)
                            callConversationApi()
                        }
                    }
                }
            }
        })
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.bottomBar.sendBtn.setOnClickListener(this)
        binding.bottomBar.attachmentImage.setOnClickListener(this)
        binding.bottomBar.typeLay.crossIcon.setOnClickListener(this)
        binding.bottomBar.editMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
            }
            true
        }
        onBackPressedDispatcher.addCallback(this /* lifecycle owner */) {
            viewModel.showConversation(sessionManager.getValue(SessionManager.tokenKey), conversationId, 1)
            if (status == "New Message"){
                val role = sessionManager.pref?.getString(SessionManager.roleKey, null)
                if (role == "user") {
                    var intent = Intent(this@ChatScreen, JobSeekerMain::class.java)
                    intent = handleNotificationIntent(intent)
                    startActivity(intent)
                    finish()
                } else {
                    var intent = Intent(this@ChatScreen, EmployerMain::class.java)
                    intent = handleNotificationIntent(intent)
                    startActivity(intent)
                    finish()
                }
            }
            finish()
        }
    }

    /**
     * function to send message
     * */
    private fun sendMessage(){
        checksendmessage = 1
        val message = binding.bottomBar.editMessage.text.trim().toString()
        val messageR: RequestBody = message.toRequestBody("text/plain".toMediaTypeOrNull())
        val conversationId: RequestBody = conversationId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        when(type){
            "message" -> {
                if (message.isEmpty()){
                    binding.bottomBar.editMessage.error = "Enter message"
                    binding.bottomBar.editMessage.requestFocus()
                    return
                }
                binding.bottomBar.editMessage.setText("")
                viewModel.sendMessage(sessionManager.getValue(SessionManager.tokenKey), messageR, conversationId)
            }
            "pdf" -> {

                var filePart: MultipartBody.Part? = null
                if (myPdfPath != "") {
                    val fileRequestBody = File(myPdfPath).asRequestBody("application/*".toMediaTypeOrNull())
                    filePart = MultipartBody.Part.createFormData("message[file]", File(myPdfPath).name, fileRequestBody)
                }
                viewModel.sendMessage(sessionManager.getValue(SessionManager.tokenKey), messageR, conversationId, filePart)
            }
        }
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
                if (checkscroll == 1){
                    binding.chatRecycler.scrollToPosition(0)
                    checkscroll = 0
                }
//                binding.chatRecycler.scrollToPosition(0)
            }
//            else {
//                Toast.makeText(this@ChatScreen, it.message, Toast.LENGTH_SHORT).show()
//            }
        }

        viewModel.messageSendResponse.observe(this) {
            binding.bottomBar.progressLoading.visibility = View.GONE
            binding.bottomBar.sendBtn.visibility = View.VISIBLE
            checksendmessage = 0
            if (it.status == 200){
                chatList.add(0,it.data)
                chatAdapter.notifyItemInserted(0)
                binding.chatRecycler.scrollToPosition(0)

                if (chatList.size > 0) {
                    binding.NoDataFoundLay.visibility = View.GONE
                }else {
                    binding.NoDataFoundLay.visibility = View.VISIBLE
                }

                when(type){
                    "pdf" -> {
                        type = "message"
                        binding.bottomBar.typeLay.mainLay.visibility = View.GONE
                    }
                }
            }
//            else {
//                Toast.makeText(this@ChatScreen, it.message, Toast.LENGTH_SHORT).show()
//            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) { isLoading ->
//            if (it) {
//                loadingDialog.show(supportFragmentManager, "LoadingDialogConversation")
//            } else {
//                loadingDialog.dismiss()
//            }
            if (isLoading && checksendmessage == 0) {
                if (!loadingDialog.isAdded) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogChatScreen")
                }
            } else {
                if (loadingDialog.isAdded) {
                    loadingDialog.dismiss()
                }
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

        val cableChannel = Channel("ConversationApiChannel", mapOf("conversation_id" to conversationId))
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
            data?.let {
                val data: Map<String, Any> = it as Map<String, Any>
                Log.d(tag, "received ${data["message"]}")

                val id: Double = data["id"] as Double
                val message = data["message"] as String
                val conversation_id: Double = data["conversation_id"] as Double
                val user_id: Double = data["user_id"] as Double
                val read: Boolean = data["read"] as Boolean
                val email_sent: Boolean = data["email_sent"] as Boolean
                val message_type: String = data["message_type"] as String
                val created_at: String = data["created_at"] as String
                val updated_at: String = data["updated_at"] as String
                val file_url: String = data["file_url"] as String
                val message_kind: Double = data["message_kind"] as Double

                if (user_id.toInt() != sessionManager.getIntValue(SessionManager.userIdKey)){ // put this check to prevent my own message to be shown
                    val model = ConversationData(id.toInt(), message,
                        conversation_id.toInt(), user_id.toInt(), read, email_sent, message_type,
                        created_at, updated_at, file_url, message_kind.toInt())

                    model.let {
                        lifecycleScope.launch {
                            withContext(Dispatchers.Main){
                                chatList.add(0,it)
                                chatAdapter.notifyItemInserted(0)
                                binding.chatRecycler.scrollToPosition(0)
                            }
                        }
                    }
                }
            }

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

    private fun selectPDF() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "application/*"
        pdfLauncher.launch(intent)
    }

    private fun requestStoragePermission() {
        if (Utils.shouldShowRequestPermissionRational(this)) {
            MyAlertDialogs.showDialog(this,
                "Permission Needed",
                "Storage Permission is needed to get pdf document from your phone",
                "ok", "", object : AlertDialogListener {
                    override fun onNegativeClick() {}
                    override fun onPositiveClick() {
                        requestStoragePermissionLauncher.launch(Utils.storagePermissions()[0])
                    }
                })

        } else {
            requestStoragePermissionLauncher.launch(Utils.storagePermissions()[0])
        }
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                viewModel.showConversation(sessionManager.getValue(SessionManager.tokenKey), conversationId, 1)
                if (status == "New Message"){
                    val role = sessionManager.pref?.getString(SessionManager.roleKey, null)
                    if (role == "user") {
                        var intent = Intent(this, JobSeekerMain::class.java)
                        intent = handleNotificationIntent(intent)
                        startActivity(intent)
                        finish()
                    } else {
                        var intent = Intent(this, EmployerMain::class.java)
                        intent = handleNotificationIntent(intent)
                        startActivity(intent)
                        finish()
                    }
                }
                finish()
            }
            R.id.crossIcon -> {
                type = "message"
                binding.bottomBar.typeLay.mainLay.visibility = View.GONE
            }
            R.id.sendBtn -> {
                binding.bottomBar.sendBtn.visibility = View.INVISIBLE
                binding.bottomBar.progressLoading.visibility = View.VISIBLE
                binding.bottomBar.progressLoading.setProgress(50);
                sendMessage()
            }
            R.id.attachmentImage -> {
                if (Utils.checkStoragePermissions(this)) {
                    selectPDF()
                }else {
                    requestStoragePermission()
                }
            }
        }
    }
    private fun handleNotificationIntent(intent: Intent): Intent{
        intent.putExtra("title", title)
        intent.putExtra("conversationId", conversationId)
        return intent
    }
}