package com.android.bankingapp.utils

import android.util.Log
import com.android.bankingapp.BuildConfig

object LogUtils {


    fun d(tag:String, message:String){
        if (BuildConfig.DEBUG){
            Log.d(tag,message)
        }
    }

    fun e(tag:String, message:String){
        if (BuildConfig.DEBUG){
            Log.e(tag,message)
        }
    }

    fun w(tag:String, message:String){
        if (BuildConfig.DEBUG){
            Log.w(tag,message)
        }
    }

    fun i(tag:String, message:String){
        if (BuildConfig.DEBUG){
            Log.i(tag,message)
        }
    }

    fun v(tag:String, message:String){
        if (BuildConfig.DEBUG){
            Log.v(tag,message)
        }
    }
}