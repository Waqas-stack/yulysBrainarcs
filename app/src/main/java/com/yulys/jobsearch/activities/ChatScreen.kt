package com.yulys.jobsearch.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.ChatAdapter
import com.yulys.jobsearch.databinding.ActivityChatScreenBinding
import com.yulys.jobsearch.model.ChatModel
import com.yulys.jobsearch.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChatScreen : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityChatScreenBinding
    private val layoutManager by lazy { LinearLayoutManager(this, RecyclerView.VERTICAL, true) }
    @Inject
    lateinit var sessionManager: SessionManager
    private lateinit var chatList: MutableList<ChatModel>
    private lateinit var chatAdapter: ChatAdapter
    private var title = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent.extras?.let {
            title = it.getString("title", "")
        }
        init()
        setOnClick()
    }

    private fun init(){
        binding.toolbar.title.text = title
        binding.toolbar.rightMostBtn.visibility = View.VISIBLE
        binding.toolbar.rightMostBtn.setImageResource(R.drawable.video_cam_icon)
        binding.toolbar.rightBtn.visibility = View.VISIBLE
        binding.toolbar.rightBtn.setImageResource(R.drawable.phone_icon)

        binding.chatRecycler.layoutManager = layoutManager
        chatList = mutableListOf()
        chatList = getDumyList()
        chatAdapter = ChatAdapter(chatList, this)
        binding.chatRecycler.adapter = chatAdapter
    }

    private fun setOnClick(){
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

        chatList.add(0, ChatModel(id = 4,
            from = sessionManager.getIntValue(SessionManager.userIdKey),
            message = message,
            messageType = 0))
        chatAdapter.notifyItemInserted(0)

        binding.bottomBar.editMessage.setText("")
    }

    private fun getDumyList(): ArrayList<ChatModel>{
        val list = ArrayList<ChatModel>()
        for (u in 1 until 5){
            when(u){
                1 -> {
                    val model = ChatModel(id = u,
                        from = 12,
                        message = "asdvadsva afvava asvasv av asdv a",
                        messageType = 0)
                    list.add(model)
                }
                2 -> {
                    val model =  ChatModel(id = u,
                        from = sessionManager.getIntValue(SessionManager.userIdKey),
                        message = "asdvav asdv a",
                        messageType = 0)
                    list.add(model)
                }
                3 -> {
                    val model = ChatModel(id = u,
                        from = 12,
                        message = "asdvav as123455 5467 dv a",
                        messageType = 0)
                    list.add(model)
                }
                4 -> {
                    val model = ChatModel(id = u,
                        from = sessionManager.getIntValue(SessionManager.userIdKey),
                        message = " `213`23`23`2 asdvav as123455 5467 dv a",
                        messageType = 0)
                    list.add(model)
                }
            }
        }

        return list
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.sendBtn -> {
                sendMessage()
            }
        }
    }
}