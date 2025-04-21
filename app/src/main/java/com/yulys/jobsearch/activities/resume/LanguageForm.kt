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
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.LanguageAdapter
import com.yulys.jobsearch.adapters.UserSkillsAdapter
import com.yulys.jobsearch.databinding.ActivityLanguageFormBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiParams.LanguageParam
import com.yulys.jobsearch.model.apiParams.SkillParam
import com.yulys.jobsearch.model.apiResponse.Languages
import com.yulys.jobsearch.model.apiResponse.Skills
import com.yulys.jobsearch.model.apiResponse.User
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.UpdateResumeViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

@AndroidEntryPoint
class LanguageForm : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityLanguageFormBinding
    private lateinit var languages: MutableList<Languages>
    private var myUser: User? = null
    private val viewModel: UpdateResumeViewModel by viewModels()
    private lateinit var languageAdapter: LanguageAdapter
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private var isUpdate = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLanguageFormBinding.inflate(layoutInflater)
        setContentView(binding.root)


        intent?.let {
            myUser = it.getParcelableExtra("language") as User?
            languages = myUser?.language as MutableList<Languages>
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
        binding.toolbar.title.text = resources.getString(R.string.languages)

        val layoutManager2 = FlexboxLayoutManager(this)
        layoutManager2.flexDirection = FlexDirection.ROW
        layoutManager2.justifyContent = JustifyContent.FLEX_START
        layoutManager2.alignItems = AlignItems.FLEX_START
        binding.languageRecycler.layoutManager = layoutManager2
        languageAdapter = LanguageAdapter(languages, true)
        binding.languageRecycler.adapter = languageAdapter
        languageAdapter.itemListener = object : ItemClickListener {
            override fun onClick(position: Int) {
                updateSkills(languages[position].id.toString(), languages[position].name.toString(), true)
            }
        }

    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.addLanguageBtn.setOnClickListener(this)

        binding.editLanguage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addLanguageFunction()
                true
            }
            false
        }

        onBackPressedDispatcher.addCallback(this /* lifecycle owner */) {
            if (isUpdate){
                val returnIntent = Intent()
                returnIntent.putExtra("user", myUser)
                returnIntent.putExtra("type", "language")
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
    private fun addLanguageFunction() {

        if (binding.editLanguage.text.isEmpty()){
            binding.editLanguage.error = "please enter Language"
            binding.editLanguage.requestFocus()
            return
        }
        val searchPredicate: (Languages) -> Boolean =
            { it.name?.lowercase() == binding.editLanguage.text.trim().toString().lowercase() }
        val found = languages.any(searchPredicate)
        if (!found) {
            updateSkills("", binding.editLanguage.text.toString(), false)
        } else {
            binding.editLanguage.setText("")
            Toast.makeText(this, "already added", Toast.LENGTH_SHORT).show()
        }

    }

    private fun updateSkills(id: String, title: String, isDelete: Boolean){

        val list = mutableListOf<LanguageParam>()

        val paramsMap: MutableMap<String, Any> = HashMap()
        val userMap: MutableMap<String, Any> = HashMap()
        list.add(LanguageParam(id, title, if (isDelete) "1" else ""))

        userMap["languages_attributes"] = list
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
                binding.editLanguage.setText("")
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                it.data?.let {list ->
                    if (list.isNotEmpty()){
                        isUpdate = true
                        myUser = list[0]
                        languages.clear()
                        languages = list[0].language as MutableList<Languages>
                        languageAdapter.updateList(languages)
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
                    returnIntent.putExtra("type", "language")
                    setResult(RESULT_OK, returnIntent)
                    finish()
                }else {
                    finish()
                }
            }
            R.id.addLanguageBtn ->{
                addLanguageFunction()
            }
        }
    }
}