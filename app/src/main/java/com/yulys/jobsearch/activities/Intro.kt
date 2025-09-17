package com.yulys.jobsearch.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import com.yulys.jobsearch.adapters.MyPagerAdapter
import com.yulys.jobsearch.databinding.ActivityIntroBinding
import com.yulys.jobsearch.fragments.IntroFragment
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class Intro : AppCompatActivity() {
    private lateinit var binding: ActivityIntroBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViewPager()

        binding.btnNext.setOnClickListener {
            val posi = binding.viewPager.currentItem
            if(posi == 0){
                val intent = Intent(this, LoginOption::class.java)
                startActivity(intent)
                finish()
            }

            if (posi < binding.tabLayout.tabCount) {
                binding.viewPager.currentItem = posi + 1
            }
        }
    }

    private fun initViewPager(){
        binding.viewPager.isUserInputEnabled = false
        val pagerAdapter = MyPagerAdapter(this)
        pagerAdapter.addFragment(
            IntroFragment.newInstance("Find the best jobs around you, fast.",
            "Build your profile, explore and apply to your favourite jobs and get contacted by employers on the go."),
            "one")
//        pagerAdapter.addFragment(IntroFragment.newInstance("Find the best jobs around you, fast.",
//            "Build your profile, explore and apply to your favourite jobs and get contacted by employers on the go."),
//            "two")
//        pagerAdapter.addFragment(IntroFragment.newInstance("Find the best jobs around you, fast.",
//            "Build your profile, explore and apply to your favourite jobs and get contacted by employers on the go."),
//            "three")

        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.currentItem = 0

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
        }.attach()

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab!!.position == 0){
                    binding.btnNext.text = "Done"
                }else{
                    binding.btnNext.text = "Next"
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })
    }
}