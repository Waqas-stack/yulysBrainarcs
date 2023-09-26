package com.yulys.jobsearch.interfaces

interface TripleStatusListener {
    fun onStatus(status: Triple<String,String, String>)
}