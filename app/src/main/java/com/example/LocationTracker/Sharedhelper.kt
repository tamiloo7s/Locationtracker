package com.example.LocationTracker

import android.content.Context
import android.content.SharedPreferences


class Sharedhelper {

    var sharedPreferences: SharedPreferences? = null
    var editor: SharedPreferences.Editor? = null


    fun putBoolean(context: Context, Key: String?, Value: Boolean?) {
        try {
            sharedPreferences = context.getSharedPreferences("Cache", Context.MODE_PRIVATE)
            editor = sharedPreferences!!.edit()
            editor?.putBoolean(Key, Value!!)
            editor?.apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getBoolean(contextGetKey: Context, Key: String): Boolean {
        sharedPreferences = contextGetKey.getSharedPreferences("Cache", Context.MODE_PRIVATE)
        return sharedPreferences!!.getBoolean(Key, false)
    }

    fun putString(context: Context, Key: String?, Value: String?) {
        try {
            sharedPreferences = context.getSharedPreferences("Cache", Context.MODE_PRIVATE)
            editor = sharedPreferences!!.edit()
            editor?.putString(Key, Value)
            editor?.apply()
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    fun getString(contextGetKey: Context, Key: String?): String? {
        sharedPreferences = contextGetKey.getSharedPreferences("Cache", Context.MODE_PRIVATE)
        return sharedPreferences!!.getString(Key, "")
    }




}