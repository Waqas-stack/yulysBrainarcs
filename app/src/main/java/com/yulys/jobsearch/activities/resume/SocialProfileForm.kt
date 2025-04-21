package com.yulys.jobsearch.activities.resume

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.HobbiesAdapter
import com.yulys.jobsearch.adapters.SocialProfileAdapter
import com.yulys.jobsearch.databinding.ActivitySocialProfileFormBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiParams.SkillParam
import com.yulys.jobsearch.model.apiParams.SocialProfileParam
import com.yulys.jobsearch.model.apiResponse.Hobbies
import com.yulys.jobsearch.model.apiResponse.Profile
import com.yulys.jobsearch.model.apiResponse.User
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.UpdateResumeViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

@AndroidEntryPoint
class SocialProfileForm : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivitySocialProfileFormBinding
    private lateinit var social: MutableList<Profile>
    private var myUser: User? = null
    private val viewModel: UpdateResumeViewModel by viewModels()
    private lateinit var profileAdapter: SocialProfileAdapter
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private var isUpdate = false
    private var iscross = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySocialProfileFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            myUser = it.getParcelableExtra("socialProfile") as User?
            social = myUser?.profile as MutableList<Profile>
        }
        init()
        initViewModel()
        setOnClick()
    }

    override fun onDestroy() {
        super.onDestroy()
        removeViewModelListeners()
    }

    private fun init(){
        binding.toolbar.title.text = resources.getString(R.string.linkedIn)

        binding.socialRecycler.layoutManager = LinearLayoutManager(this)
        if (social.isNotEmpty()) {
            profileAdapter = SocialProfileAdapter(mutableListOf(social[social.size - 1]), true)
        }else{
            profileAdapter = SocialProfileAdapter(social, true)
        }
        binding.socialRecycler.adapter = profileAdapter
        profileAdapter.itemListener = object : ItemClickListener {
            override fun onClick(position: Int) {
                iscross = true
                updateSocialProfile(social[social.size - 1].id.toString(), social[social.size - 1].profile_url.toString(), true)
            }
        }

    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.addSocialBtn.setOnClickListener(this)

        binding.editSocial.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addSocialProfileFunction()
                true
            }
            false
        }

        onBackPressedDispatcher.addCallback(this /* lifecycle owner */) {
            if (isUpdate){
                val returnIntent = Intent()
                returnIntent.putExtra("user", myUser)
                returnIntent.putExtra("type", "socialProfile")
                setResult(RESULT_OK, returnIntent)
                finish()
            }else {
                finish()
            }
        }
    }

    /**
     * function to add skill in list from edit texts
     * */
    private fun addSocialProfileFunction() {

        if (binding.editSocial.text.isEmpty()){
            binding.editSocial.error = "please enter Social link"
            binding.editSocial.requestFocus()
            return
        }
        iscross = false

        val searchPredicate: (Profile) -> Boolean =
            { it.profile_url?.lowercase() == binding.editSocial.text.trim().toString().lowercase() }
        val found = social.any(searchPredicate)
        if (!found) {
            updateSocialProfile("", binding.editSocial.text.toString(), false)
        } else {
            binding.editSocial.setText("")
            Toast.makeText(this, "already added", Toast.LENGTH_SHORT).show()
        }
//        val searchPredicate: (Profile) -> Boolean =
//            { it.profile_url?.lowercase() == binding.editSocial.text.trim().toString().lowercase() }
//        val found = social.any(searchPredicate)
//        if (!found) {
//            updateSocialProfile("", binding.editSocial.text.toString(), false)
//        } else {
//            binding.editSocial.setText("")
//            Toast.makeText(this, "already added", Toast.LENGTH_SHORT).show()
//        }

    }

    private fun updateSocialProfile(id: String, url: String, isDelete: Boolean){

        val list = mutableListOf<SocialProfileParam>()

        val paramsMap: MutableMap<String, Any> = HashMap()
        val userMap: MutableMap<String, Any> = HashMap()
        list.add(SocialProfileParam(id = id,
            profile_name = "", profile_url = url, _destroy = if (isDelete) "1" else ""))

        userMap["profiles_attributes"] = list
        paramsMap["user"] = userMap

        val json = Gson().toJson(paramsMap)
        val requestBody: RequestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
        viewModel.updateResume(sessionManager.getValue(SessionManager.tokenKey),
            sessionManager.getIntValue(SessionManager.userIdKey),requestBody)
    }

    /**
     * function to initialize view model listeners
     * */
    private fun initViewModel(){
        viewModel.updateResResponse.observe(this) {
            if (it.status == 200) {
                binding.editSocial.setText("")
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                it.data?.let {list ->
                    if (list.isNotEmpty()){
                        isUpdate = true
                        myUser = list[0]
                        if (iscross == true){
                            social.clear()
                            profileAdapter.updateList(social)
                        }else{
                            social.clear()
                            social = list[0].profile as MutableList<Profile>
                            if (social.isNotEmpty()) {
                                profileAdapter.updateList(mutableListOf(social[list[0].profile!!.size -1]))
                            }
                        }
//                        profileAdapter.updateList(mutableListOf(social[list[0].profile!!.size -1]))
                    }else {
                        Toast.makeText(this, "data list is empty", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.errorMessage.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                val existingDialog = supportFragmentManager.findFragmentByTag("LoadingDialogUpdateResume")
                if (existingDialog == null) {
                    loadingDialog.show(supportFragmentManager, "LoadingDialogUpdateResume")
                }
//                loadingDialog.show(supportFragmentManager, "LoadingDialogUpdateResume")
            } else {
                if (loadingDialog.isAdded) {
                    loadingDialog.dismiss()
                }
            }

        }

    }
    /**
     * function to remove view model callback listeners
     * */
    private fun removeViewModelListeners(){
        viewModel.updateResResponse.removeObservers(this)
        viewModel.errorMessage.removeObservers(this)
        viewModel.loading.removeObservers(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> {
                if (isUpdate){
                    val returnIntent = Intent()
                    returnIntent.putExtra("user", myUser)
                    returnIntent.putExtra("type", "socialProfile")
                    setResult(RESULT_OK, returnIntent)
                    finish()
                }else {
                    finish()
                }
            }
            R.id.addSocialBtn ->{
                addSocialProfileFunction()
            }
        }
    }
}