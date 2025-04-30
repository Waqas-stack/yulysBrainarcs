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
import com.yulys.jobsearch.viewModels.SocialLoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.RequestBody

@AndroidEntryPoint
// class SocialLogin(val requestBody: RequestBody, private val myStatusListener: StatusListener): DialogFragment() {
class SocialLogin : DialogFragment() {

    private lateinit var viewModel: SocialLoginViewModel
    private var statusListener: StatusListener? = null
    var token = ""
    private val sessionManager by lazy { SessionManager(requireContext()) }



    private lateinit var requestBody: RequestBody
    companion object {
        fun newInstance(
            requestBody: RequestBody,
            statusListener: StatusListener
        ): SocialLogin {
            val fragment = SocialLogin()
            fragment.setArguments(requestBody, statusListener)
            return fragment
        }
    }

    private fun setArguments(requestBody: RequestBody, statusListener: StatusListener) {
        this.requestBody = requestBody
        this.statusListener = statusListener
    }





    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_logout_view, container, false)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[SocialLoginViewModel::class.java]
//        this.statusListener = myStatusListener
        initViewModel()
        if(!::requestBody.isInitialized){
            Toast.makeText(context, "Something went wrong! please try again", Toast.LENGTH_SHORT).show()
            dismiss()
            return
        }else{
            viewModel.loginUser(requestBody)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListener()
    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        viewModel.socialLoginResponse.observe(this) {
            if (it.status == 200){
                it.data!![0].let { user ->
                    if (token.isNotEmpty()) {
                        Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
                        sessionManager.createUserSession(
                            user.id,
                            user.first_name,
                            user.last_name,
                            user.email,
                            user.role,
                            token,
                            true,
                            user.mobile_code,
                            user.mobile,
                            user.country,
                            user.state,
                            user.gender,
                            user.city,
                            user.address,
                            user.zipcode,
                            user.race,
                            user.vateran_status,
                            user.disability,
                            user.file_url,
                            user.document_url
                        )
                        val roleSelected: Boolean = user.role_selected ?: false
                        sessionManager.setIsRoleSelectedSession(roleSelected)
                        statusListener?.onStatus(Pair(user.role.toString(),user.role_selected.toString()))

                    }else {
                        Toast.makeText(context, "success with empty token", Toast.LENGTH_SHORT).show()
                    }
                }
            }else {
                Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.token.observe(this){
            token = it
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(context, "$it", Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) {
            if (!it) {
                dismiss()
            }
        }
    }

    /**
     * function to remove view model listeners
     * */
    fun removeViewModelListener(){
        viewModel.socialLoginResponse.removeObservers(viewLifecycleOwner)
        viewModel.token.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

}