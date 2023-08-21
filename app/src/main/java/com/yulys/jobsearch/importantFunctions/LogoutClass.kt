package com.yulys.jobsearch.importantFunctions

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.LogoutViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody


@AndroidEntryPoint
class LogoutClass(private val token: String,
                  private val myStatusListener: StatusListener): DialogFragment() {
    private lateinit var viewModel: LogoutViewModel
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
        viewModel = ViewModelProvider(this)[LogoutViewModel::class.java]
        this.statusListener = myStatusListener
        initViewModel()
        val map: HashMap<String, Any> = HashMap()
        map["device_id"] = Utils.getDeviceID(requireContext())

        val json = Gson().toJson(map)
        val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)
        viewModel.logoutUser(token, requestBody)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListener()
    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        viewModel.logoutResponse.observe(viewLifecycleOwner) {
            statusListener?.onStatus(Pair(it.status.toString(),it.message!!))
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) {
            statusListener?.onStatus(Pair("",it))
            Toast.makeText(context, "$it", Toast.LENGTH_SHORT).show()
            Log.d("LogoutClass", "$it")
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
        viewModel.logoutResponse.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

}