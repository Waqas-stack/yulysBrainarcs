package com.yulys.jobsearch.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.TabView
import com.google.android.material.tabs.TabLayoutMediator
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.MyPagerAdapter
import com.yulys.jobsearch.databinding.ActivityNotificationScreenBinding
import com.yulys.jobsearch.fragments.ApplicationNotificationFragment
import com.yulys.jobsearch.fragments.GeneralNotificaitonFragment

class NotificationScreen : AppCompatActivity() {
    private lateinit var binding: ActivityNotificationScreenBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
        initViewPager()

        binding.toolbar.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun init(){
        binding.toolbar.title.text = resources.getText(R.string.notification)

    }

    private fun initViewPager(){
        binding.viewPager.isUserInputEnabled = false
        val pagerAdapter = MyPagerAdapter(this)
        pagerAdapter.addFragment(
            GeneralNotificaitonFragment.newInstance("", ""), resources.getText(R.string.general).toString())
        pagerAdapter.addFragment(
            ApplicationNotificationFragment.newInstance("", ""), resources.getText(R.string.application).toString())

        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.currentItem = 0
        binding.viewPager.offscreenPageLimit = 2

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
        }.attach()

        binding.tabLayout.getTabAt(0)?.text = resources.getText(R.string.general)
        binding.tabLayout.getTabAt(1)?.text = resources.getText(R.string.application)
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                binding.viewPager.currentItem = tab!!.position
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })
    }
}