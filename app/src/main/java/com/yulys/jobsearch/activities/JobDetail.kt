package com.yulys.jobsearch.activities

import android.content.Intent
import android.content.res.ColorStateList
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Html
import android.view.View
import android.view.View.OnClickListener
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.JobTypeAdapter
import com.yulys.jobsearch.adapters.SkillsAdapter
import com.yulys.jobsearch.adapters.UserSkillsAdapter
import com.yulys.jobsearch.databinding.ActivityApplicationStatusBinding
import com.yulys.jobsearch.databinding.ActivityJobDetailBinding
import com.yulys.jobsearch.model.JobTypeModel
import com.yulys.jobsearch.model.apiResponse.*
import com.yulys.jobsearch.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class JobDetail : AppCompatActivity(), OnClickListener {
    private lateinit var binding: ActivityJobDetailBinding
    private lateinit var skillsAdapter: UserSkillsAdapter
    private lateinit var skillsList: MutableList<Skills>
    private var jobData: JobData? = null
    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intent?.let {
            jobData = it.getParcelableExtra("jobData") as JobData?
        }
        init()
        setOnClick()
    }

    private fun init(){
        binding.toolbar.title.visibility = View.GONE
        binding.toolbar.rightBtn.visibility = View.VISIBLE
        binding.toolbar.rightBtn.setImageResource(R.drawable.saved_job_icon)
        binding.toolbar.rightBtn.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.black))
        binding.toolbar.rightMostBtn.visibility = View.VISIBLE

        if (sessionManager.getValue(SessionManager.roleKey) == "employer"){
            binding.btnApply.visibility = View.GONE
        }

        skillsList = mutableListOf()
        jobData?.let { jobData ->
            binding.jobTitle.text = jobData.jobTitle
            binding.companyName.text = jobData.jobCompany
            binding.city.text = "${jobData.state} ${jobData.country}"
            binding.salary.text = "${jobData.minSalary} - ${jobData.maxSalary} / month"
            binding.employmentType.text = jobData.employmentType
            skillsList = jobData.skills
            binding.jobDesc.text = jobData.jobDescription
        }

//        binding.jobDesc.text = Html.fromHtml(
//            "<p>This is the test of bulets</p>\r\n\r\n<ol>\r\n\t<li>first bullet</li>\r\n\t<li>second bullet</li>\r\n</ol>\r\n\r\n<p>this is second bullets</p>\r\n\r\n<ul>\r\n\t<li>first&nbsp;</li>\r\n\t<li>second&nbsp;</li>\r\n\t<li>third</li>\r\n</ul>\r\n",
//            Html.FROM_HTML_MODE_COMPACT
//        )
        binding.miniQualification.text = Html.fromHtml(
            "<p>This is the test of bulets</p>\r\n\r\n<ol>\r\n\t<li>first bullet</li>\r\n\t<li>second bullet</li>\r\n</ol>\r\n\r\n<p>this is second bullets</p>\r\n\r\n<ul>\r\n\t<li>first&nbsp;</li>\r\n\t<li>second&nbsp;</li>\r\n\t<li>third</li>\r\n</ul>\r\n",
            Html.FROM_HTML_MODE_COMPACT
        )

        val layoutManager = FlexboxLayoutManager(this)
        layoutManager.flexDirection = FlexDirection.ROW
        layoutManager.justifyContent = JustifyContent.FLEX_START
        layoutManager.alignItems = AlignItems.FLEX_START
        binding.skillsRecycler.layoutManager = layoutManager
        skillsAdapter = UserSkillsAdapter(skillsList)
        binding.skillsRecycler.adapter = skillsAdapter
    }

    private fun setOnClick(){
        binding.toolbar.backBtn.setOnClickListener(this)
        binding.btnApply.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.backBtn -> finish()
            R.id.btnApply -> {
                val intent = Intent(this, ApplyJob::class.java)
                startActivity(intent)
            }
        }
    }
}