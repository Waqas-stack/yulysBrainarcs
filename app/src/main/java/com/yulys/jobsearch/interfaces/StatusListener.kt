package com.yulys.jobsearch.interfaces

interface StatusListener {
    fun onStatus(status: Pair<String,String>)
}