package com.yulys.jobsearch.importantFunctions

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.yulys.jobsearch.R
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.viewModels.SendFcmViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.RequestBody

@AndroidEntryPoint
//class SendFcmTokenClass(private val token: String,
//                      private val requestBody: RequestBody,
//                      private val myStatusListener: StatusListener
//): DialogFragment() {
//    private lateinit var viewModel: SendFcmViewModel
//    private var statusListener: StatusListener? = null
class SendFcmTokenClass : DialogFragment() {
    private lateinit var viewModel: SendFcmViewModel
    private var statusListener: StatusListener? = null
    private var token: String? = null
    private var requestBody: RequestBody? = null

//    companion object {
//        fun newInstance(token: String, requestBody: RequestBody, listener: StatusListener): SendFcmTokenClass {
//            val fragment = SendFcmTokenClass()
//            fragment.arguments = Bundle().apply {
//                putString("token", token)
//            }
//            fragment.statusListener = listener
//            fragment.token = token
//            fragment.requestBody = requestBody
//            return fragment
//        }
//    }

    companion object {
        fun newInstance(token: String): SendFcmTokenClass {
            val fragment = SendFcmTokenClass()
            val bundle = Bundle()
            bundle.putString("token", token)
            fragment.arguments = bundle
            return fragment
        }
    }
    fun setRequestBodyAndListener(requestBody: RequestBody, listener: StatusListener) {
        this.requestBody = requestBody
        this.statusListener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_logout_view, container, false)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT));
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[SendFcmViewModel::class.java]
//        this.statusListener = myStatusListener
        initViewModel()
//        viewModel.sendFcmToken(token, requestBody)
        token?.let { tk -> requestBody?.let { rb -> viewModel.sendFcmToken(tk, rb) } }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListener()
    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        viewModel.sendFcmResponse.observe(viewLifecycleOwner) {
//            if (it.status == 200){
//                statusListener?.onStatus(Pair(it.status.toString(), it.message.toString()))
//            }else {
                statusListener?.onStatus(Pair(it.status.toString(), it.message.toString()))
//            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) {
            statusListener?.onStatus(Pair("", it))
        }

        viewModel.loading.observe(viewLifecycleOwner) {
            if (!it) {
                dismiss()
            }
        }
    }

    /**
     * function to remove view model listeners
     * */
    fun removeViewModelListener(){
        viewModel.sendFcmResponse.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

}