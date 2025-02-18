package com.yulys.jobsearch.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.vinted.actioncable.client.kotlin.ActionCable
import com.vinted.actioncable.client.kotlin.Channel
import com.vinted.actioncable.client.kotlin.Consumer
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.ChatScreen
import com.yulys.jobsearch.adapters.MessengerAdapter
import com.yulys.jobsearch.databinding.FragmentChatBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.ConversationData
import com.yulys.jobsearch.model.apiResponse.MessengerData
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.MessengerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URI
import javax.inject.Inject

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class ChatFragment : Fragment() {
    private lateinit var binding: FragmentChatBinding
    private var param1: String? = null
    private var param2: String? = null
    private val consumer by lazy {
        val options = Consumer.Options()
        options.connection.headers = mapOf("X-FOO" to "Bar",
            "Origin" to "https://yulys.com")
        options.connection.reconnection = true
        ActionCable.createConsumer(URI(Constants.actionCableUrl), options)
    }
    @Inject
    lateinit var loadingDialog: LoadingDialog
    @Inject
    lateinit var sessionManager: SessionManager
    private lateinit var messengerList: MutableList<MessengerData>
    private val messengerAdapter by lazy { MessengerAdapter(sessionManager) }
    private val layoutManager by lazy { LinearLayoutManager(requireContext()) }
    private var isScrolling = false
    private var currentPage = 1
    private var lastPage = 1
    private val tag = "ChatScreen"
    private var messagerecievecheck = 0
    private val viewModel: MessengerViewModel by viewModels()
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
//        fun newInstance(param1: String, param2: String) =
//            ChatFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }

        fun newInstance(param1: String, param2: String): ChatFragment {
            return ChatFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        initializeActionCable()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentChatBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        pullToRefresh()
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewModel()
    }

    override fun onResume() {
        super.onResume()
        currentPage = 1
        callMessengerApi()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListeners()
    }

    private fun init(){
            binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
            binding.toolbar.title.text = resources.getString(R.string.messages)

        binding.messengerRecycler.layoutManager = LinearLayoutManager(context)
        messengerList = mutableListOf()
        binding.messengerRecycler.adapter = messengerAdapter
        binding.messengerRecycler.itemAnimator = null
        messengerAdapter.itemClickListener = object : ItemClickListener{
            override fun onClick(position: Int) {
                val intent = Intent(requireContext(), ChatScreen::class.java)
                if (sessionManager.getValue(SessionManager.roleKey) == "employer"){
                    intent.putExtra("title", messengerList[position].name)
                }else {
                    intent.putExtra("title", messengerList[position].employer_name)
                }
                intent.putExtra("conversationId", messengerList[position].id)
                startActivity(intent)
            }
        }

        binding.messengerRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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
                            callMessengerApi()
                        }
                    }
                }
            }
        })
    }

    /**
     * function to set Listener for swipe to refresh
     * */
    private fun pullToRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            currentPage = 1
            callMessengerApi()
        }
    }

    private fun callMessengerApi(){
        viewModel.getMessengerChat(sessionManager.getValue(SessionManager.tokenKey), currentPage)
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.messengerResponse.observe(viewLifecycleOwner) {
            if (it.status == 200) {
                it.pages?.let { pagination ->
                    currentPage = pagination.currentPage!!
                    lastPage = pagination.totalPages!!
                }
                if (it.data.size > 0) {
                    if (binding.NoDataFoundLay.visibility == View.VISIBLE) {
                        binding.messengerRecycler.visibility = View.VISIBLE
                        binding.NoDataFoundLay.visibility = View.GONE
                    }
                    if (currentPage == 1) {
                        messengerList.clear()
                    }
                    messengerList.addAll(it.data)

                } else {
                    messengerList.clear()
                    binding.NoDataFoundLay.visibility = View.VISIBLE
                    binding.messengerRecycler.visibility = View.GONE
                }

                submitList()

            }
//            else {
//                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
//            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            val tag = "LoadingDialogChat"
            val fragment = childFragmentManager.findFragmentByTag(tag) as? LoadingDialog

            if (isLoading && messagerecievecheck == 0) {
                if (fragment == null || !fragment.isAdded) {
                    try {
                        if (isAdded && !isStateSaved) {
                            // Dismiss any existing LoadingDialog before adding a new one
                            fragment?.dismissAllowingStateLoss()

                            // Show the new LoadingDialog
                            loadingDialog.show(childFragmentManager, tag)
                        }
                    } catch (e: IllegalStateException) {
                        e.printStackTrace()  // Handle or log the error as needed
                    }
                }
            } else {
                fragment?.let {
                    try {
                        if (it.isAdded) {
                            it.dismissAllowingStateLoss()
                        }
                    } catch (e: IllegalStateException) {
                        e.printStackTrace()  // Handle or log the error as needed
                    }
                }
                messagerecievecheck = 0
            }

//            if (isLoading && messagerecievecheck == 0) {
//                if (!loadingDialog.isAdded) {
//                    loadingDialog.show(childFragmentManager, "LoadingDialog")
//                }
//            } else {
//                if (loadingDialog.isAdded) {
//                    loadingDialog.dismiss()
//                }
//                messagerecievecheck = 0
//            }
//            if (isLoading) {
//                loadingDialog.show(childFragmentManager, "LoadingDialogChat")
//            } else {
//                loadingDialog.dismiss()
//            }

        }
    }
    private fun initializeActionCable(){

        val cableChannel = Channel("UserConversationChannel", mapOf("id" to sessionManager.getIntValue(SessionManager.userIdKey)))
        val subscription = consumer.subscriptions.create(cableChannel)

        subscription.onConnected = {
            // Called when the subscription has been successfully completed
            Log.d(tag, "connectedFragment")
        }

        subscription.onRejected = {
            // Called when the subscription is rejected by the server
            Log.d(tag, "rejectedFragment")
        }

        subscription.onReceived = { data: Any? ->
            lifecycleScope.launch(Dispatchers.Main) {
                messagerecievecheck = 1
                currentPage = 1
                callMessengerApi()
                Log.d(tag, "receivedFragment $data")
            }

        }

        subscription.onDisconnected = {
            // Called when the subscription has been closed
            Log.d(tag, "disconnectedFragment")
        }

        subscription.onFailed = { error ->
            // Called when the subscription encounters any error
            Log.e(tag, "failed with error: $error")
        }
        consumer.connect()
    }

    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.messengerResponse.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

    private fun submitList(){
        val list = messengerList.map { it.copy() }
        messengerAdapter.submitList(list)
    }
}