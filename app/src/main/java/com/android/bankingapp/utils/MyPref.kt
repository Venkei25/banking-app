package com.android.bankingapp.utils


import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job


object MyPref {

    const val PREF_NAME = Constants.SP_NAME
    var preferences: SharedPreferences? = null
    private var editor: SharedPreferences.Editor? = null
    private val viewModelJob = Job() // Create a Job for this Activity
    private val coroutineScope = CoroutineScope(Dispatchers.IO + viewModelJob)

    fun initialize(context: Context) {
        if (preferences == null) {
            preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            editor = preferences!!.edit()
        }
    }

    fun setPref(key: String?, value: String?) {
        editor!!.putString(key, value)
        editor!!.apply()
    }

    fun getPref(key: String?): String? {
        return preferences!!.getString(key, "")
    }

    fun setIntPref(key: String?, value: Int) {
        editor!!.putInt(key, value)
        editor!!.apply()
    }

    fun getIntPref(key: String?): Int {
        return preferences!!.getInt(key, 0)
    }

    fun setBooleanPref(key: String?, value: Boolean) {
        editor!!.putBoolean(key, value)
        editor!!.apply()
    }

    fun getBooleanPref(key: String?): Boolean {
        return preferences!!.getBoolean(key, false)
    }

    fun clear() {
        editor!!.clear()
        editor!!.apply()
    }

    fun getToken():String?{
       return getPref(Constants.TOKEN)!!
    }

//    fun <T>saveObjClass(controls: T,key:String) {
//        val json = Gson().toJson(controls)
//        editor!!.putString(key, json)
//        editor!!.apply()
//    }

    fun <T> saveObjClass(data: T, key: String) {
        val json = Gson().toJson(data)
        preferences?.edit()?.putString(key, json)?.apply()
    }

    inline fun <reified T> getObjClass(key: String): T? {
        val json = preferences?.getString(key, null) ?: return null
        val type = object : com.google.gson.reflect.TypeToken<T>() {}.type
        return Gson().fromJson(json, type)
    }

//    inline fun <reified T> getObjClass(key: String): T? {
//        val json = preferences!!.getString(key, null) ?: return null
//        return Gson().fromJson(json, T::class.java)
//    }

    fun <T> saveArrayList(list: ArrayList<T>, key: String) {
        val json = Gson().toJson(list)
        editor!!.putString(key, json)
        editor!!.apply()
    }

    inline fun <reified T> getArrayList(key: String): ArrayList<T>? {
        val json = preferences!!.getString(key, null) ?: return null
        return Gson().fromJson(json, object : TypeToken<ArrayList<T>>() {}.type)
    }

    fun remove(key: String) {
        val editor = preferences!!.edit()
        editor.remove(key)
        editor.apply()
    }
}