package com.yulys.jobsearch.importantFunctions

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.yulys.jobsearch.R
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.ApplicantStatusViewModel
import com.yulys.jobsearch.viewModels.MessengerViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.RequestBody

@AndroidEntryPoint
class CreateChatClass(private val token: String,
                      private val requestBody: RequestBody,
                      private val myStatusListener: StatusListener
): DialogFragment() {
    private lateinit var viewModel: MessengerViewModel
    private var statusListener: StatusListener? = null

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
        viewModel = ViewModelProvider(this)[MessengerViewModel::class.java]
        this.statusListener = myStatusListener
        initViewModel()
        viewModel.createConversation(token, requestBody)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListener()
    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        viewModel.createChatResponse.observe(viewLifecycleOwner) {
            if (it.status == 200){
                statusListener?.onStatus(Pair(it.status.toString(), it.message.toString()))
                Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
            }else {
                statusListener?.onStatus(Pair(it.status.toString(), it.message.toString()))
            }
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
        viewModel.createChatResponse.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

}