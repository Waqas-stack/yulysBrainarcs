package com.example.yulys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import com.example.yulys.R
import com.example.yulys.adapters.MyPagerAdapter
import com.example.yulys.databinding.ActivityIntroBinding
import com.example.yulys.databinding.ActivityLoginBinding
import com.example.yulys.fragments.IntroFragment
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class Intro : AppCompatActivity() {
    private lateinit var binding: ActivityIntroBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViewPager()

        binding.btnNext.setOnClickListener {
            val posi = binding.viewPager.currentItem
            if(posi == 2){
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
            IntroFragment.newInstance("We are the best job portal platform",
            "Lorem Ipsum is simply dummy text of the printing and typesetting industry. "), "one")
        pagerAdapter.addFragment(IntroFragment.newInstance("We are the best job portal platform",
            "Lorem Ipsum is simply dummy text of the printing and typesetting industry. "), "two")
        pagerAdapter.addFragment(IntroFragment.newInstance("We are the best job portal platform",
            "Lorem Ipsum is simply dummy text of the printing and typesetting industry. "), "three")

        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.currentItem = 0

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
        }.attach()

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab!!.position == 2){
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