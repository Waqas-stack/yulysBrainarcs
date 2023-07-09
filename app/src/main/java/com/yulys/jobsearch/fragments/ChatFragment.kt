package com.yulys.jobsearch.fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.ChatScreen
import com.yulys.jobsearch.adapters.ApplicationNotiAdapter
import com.yulys.jobsearch.adapters.MessengerAdapter
import com.yulys.jobsearch.databinding.FragmentChatBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.ApplicationNotificationModel
import com.yulys.jobsearch.model.MessengerModel

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class ChatFragment : Fragment() {
    private lateinit var binding: FragmentChatBinding
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var messengerList: MutableList<MessengerModel>
    private val messengerAdapter by lazy { MessengerAdapter() }
    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ChatFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ChatFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
//        return inflater.inflate(R.layout.fragment_chat, container, false)

        binding = FragmentChatBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        return view
    }

    private fun init(){
            binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
            binding.toolbar.title.text = resources.getString(R.string.message)

        binding.messengerRecycler.layoutManager = LinearLayoutManager(context)
        messengerList = getDumyList()
        binding.messengerRecycler.adapter = messengerAdapter
        messengerAdapter.submitList(messengerList)
        messengerAdapter.itemClickListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                val intent = Intent(requireContext(), ChatScreen::class.java)
                intent.putExtra("title", messengerList[position].name)
                startActivity(intent)
            }
        }
    }

    private fun getDumyList(): MutableList<MessengerModel>{
        val list = mutableListOf<MessengerModel>()
        for (u in 1 until 5){
            when(u){
                1 -> {
                    list.add(MessengerModel(id = u,
                        name = "Dribble Inc.",
                        lastMessage = "Ok do we have a deal?",
                        time = "06:00",
                        messageCount = 2))
                }
                2 -> {
                    list.add(MessengerModel(id = u,
                        name = "Sketch",
                        lastMessage = "Ok do we have a deal?",
                        time = "12:20",
                        messageCount = 3))
                }
                3 -> {
                    list.add(MessengerModel(id = u,
                        name = "Google",
                        lastMessage = "Ok do we have a deal?",
                        time = "Yesterday",
                        messageCount = 0))
                }
                4 -> {
                    list.add(MessengerModel(id = u,
                        name = "Apple Inc.",
                        lastMessage = "Ok do we have a deal?",
                        time = "Yesterday",
                        messageCount = 0))
                }
            }
        }

        return list
    }
}