package com.example.yulys.interfaces

import com.example.yulys.model.RecommendedJobModel

interface JobItemListener {
    fun onUpdate(position: Int, model: RecommendedJobModel)
}