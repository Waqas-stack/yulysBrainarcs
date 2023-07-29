package com.yulys.jobsearch.activities.resume

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.View.OnClickListener
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.viewModels
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.SkillsAdapter
import com.yulys.jobsearch.adapters.UserSkillsAdapter
import com.yulys.jobsearch.databinding.ActivityProjectFormBinding
import com.yulys.jobsearch.databinding.ActivitySkillFormBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiParams.ProjectParam
import com.yulys.jobsearch.model.apiParams.SkillParam
import com.yulys.jobsearch.model.apiResponse.Projects
import com.yulys.jobsearch.model.apiResponse.Skills
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.UpdateResumeViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

@AndroidEntryPoint
class SkillForm : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivitySkillFormBinding
    private lateinit var skills: MutableList<Skills>
    private val viewModel: UpdateResumeViewModel by viewModels()
    private lateinit var skillsAdapter: UserSkillsAdapter
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySkillFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            skills = (it.getParcelableExtra("skills") as MutableList<Skills>?)!!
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
        binding.toolbar.title.text = resources.getString(R.string.skills)

        val layoutManager = FlexboxLayoutManager(this)
        layoutManager.flexDirection = FlexDirection.ROW
        layoutManager.justifyContent = JustifyContent.FLEX_START
        layoutManager.alignItems = AlignItems.FLEX_START
        binding.skillsRecycler.layoutManager = layoutManager
        skillsAdapter = UserSkillsAdapter(skills, true)
        binding.skillsRecycler.adapter = skillsAdapter
        skillsAdapter.itemListener = object : ItemClickListener {
            override fun onClick(position: Int) {
                updateSkills(skills[position].id.toString(), skills[position].title.toString(), true)
            }
        }

    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)

        binding.editSkill.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                if (binding.editSkill.text.isNotEmpty()) {
                    addSkillAndQuestionFunction()
                }
                true
            }
            false
        }
    }

    /**
     * function to add skill in list from edit texts
     * */
    private fun addSkillAndQuestionFunction() {
        if (binding.editSkill.text.isNotEmpty()) {
            val searchPredicate: (String) -> Boolean =
                { it.lowercase() == binding.editSkill.text.trim().toString().lowercase() }
//            val found = skills.any(searchPredicate)
//            if (!found) {
                updateSkills("", binding.editSkill.text.toString(), false)
//                skillsList.add(binding.editSkill.text.trim().toString())
//                skillsAdapter.notifyItemInserted(skillsList.size)
//                previewSkillsAdapter.notifyItemInserted(skillsList.size)
//                binding.editSkill.setText("")
//            } else {
//                Toast.makeText(this, "already added", Toast.LENGTH_SHORT).show()
//            }
        }

    }

    private fun updateSkills(id: String, title: String, isDelete: Boolean){

        val list = mutableListOf<SkillParam>()

        val paramsMap: MutableMap<String, Any> = HashMap()
        val userMap: MutableMap<String, Any> = HashMap()
        list.add(SkillParam(id, title, if (isDelete) "1" else ""))

        userMap["userskills_attributes"] = list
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
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                it.data?.let {list ->
                    if (list.isNotEmpty()){
                        skills.clear()
                        skills = list[0].userskill as MutableList<Skills>
                        skillsAdapter.updateList(skills)
//                        val returnIntent = Intent()
//                        returnIntent.putExtra("user", list[0])
//                        returnIntent.putExtra("type", "skills")
//                        setResult(RESULT_OK, returnIntent)
//                        finish()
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
                loadingDialog.show(supportFragmentManager, "LoadingDialogUpdateResume")
            } else {
                loadingDialog.dismiss()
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

        }
    }
}