package com.android.bankingapp.utils

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.text.Html
import android.view.View
import android.widget.CheckBox
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.Serializable
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Locale


fun String?.checkText(): Boolean {
    return !this.isNullOrEmpty()
}


fun Long.formatIndianCurrency(): String {
    val formatter = DecimalFormat("##,##,###")
    return formatter.format(this)
}


fun AppCompatTextView.text(msg: String?) {
    try {
        this.text = if (!msg.isNullOrEmpty()) msg else "N/A"
    } catch (e: Exception) {
        this.text = "N/A"
    }
}


fun String.to12HourFormat(): String {
    return try {
        val sdf24 = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val sdf12 = SimpleDateFormat("hh:mm a", Locale.getDefault())
        sdf12.format(sdf24.parse(this) ?: return this)
    } catch (e: Exception) {
        this
    }
}

fun AppCompatButton.text(msg: String) {
    msg?.let {
        this.text = it
    }
}

fun AppCompatTextView.textColor(color:Int){
    this.setTextColor(ContextCompat.getColor(this.context,color))
}

fun AppCompatImageView.tintColor(color:Int){
    this.setColorFilter(
        ContextCompat.getColor(this.context, color)
    )
}

fun View.showOrGone(show: Boolean) {
    visibility = if (show) {
        View.VISIBLE
    } else {
        View.GONE
    }
}

fun AppCompatTextView.htmlText(str:String){
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        this.text = Html.fromHtml(str, Html.FROM_HTML_MODE_LEGACY)
    }
}


fun CheckBox.htmlText(str:String){
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        this.text = Html.fromHtml(str, Html.FROM_HTML_MODE_LEGACY)
    }
}
fun String?.safe(): String? {
    return if (this.isNullOrBlank() || this.equals("null", true)) null else this
}

fun AppCompatTextView.capitalText(str: String) {
    str?.let {msg->
        this.text = msg.lowercase(Locale.getDefault())
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }
 }

fun String.capitalText(): String {
    return this.lowercase(Locale.getDefault())
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}


fun AppCompatTextView.color(src:Int){
    this.setTextColor(ContextCompat.getColor(this.context,src))
}

fun AppCompatImageView.iconTint(src:Int){
    this.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this.context,src))
}


fun View.show(isVisible:Boolean) {
    visibility = if (isVisible) View.VISIBLE else View.GONE
}


fun View.show() {
    visibility = View.VISIBLE
}

fun View.gone() {
    visibility = View.GONE
}

fun View.hide() {
    visibility = View.INVISIBLE
}





fun View.setVisible(visible: Boolean) {
    visibility = if (visible) View.VISIBLE else View.GONE
}





fun AppCompatImageView.resource(msg: Int) {
   this.setImageResource(msg)
}

fun AppCompatImageView.resourceBack(msg: Int) {
    this.setBackgroundResource(msg)
}


inline fun <reified T : Parcelable> Intent.parcelable(key: String): T? = when {
    Build.VERSION.SDK_INT >= 33 -> getParcelableExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelableExtra(key) as? T
}

inline fun <reified T : Parcelable> Bundle.parcelable(key: String): T? = when {
    Build.VERSION.SDK_INT >= 33 -> getParcelable(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelable(key) as? T
}

inline fun <reified T : Parcelable> Bundle.parcelableArrayList(key: String): ArrayList<T>? = when {
    Build.VERSION.SDK_INT >= 33 -> getParcelableArrayList(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelableArrayList(key)
}

inline fun <reified T : Parcelable> Intent.parcelableArrayList(key: String): ArrayList<T>? = when {
    Build.VERSION.SDK_INT >= 33 -> getParcelableArrayListExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelableArrayListExtra(key)
}

inline fun <reified T : Parcelable> Intent.parcelableData(key: String): T? = when {
    Build.VERSION.SDK_INT >= 33 -> getParcelableExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelableExtra(key)
}

inline fun <reified T : Serializable> Intent.serializeData(key: String): T? = when {
    Build.VERSION.SDK_INT >= 33 -> getSerializableExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") (getSerializableExtra(key) as T?)
}


inline fun <reified T : Serializable> Intent.serializeArrayList(key: String): ArrayList<T> {
    return when {
        Build.VERSION.SDK_INT >= 33 -> getSerializableExtra(key) as ArrayList<T>
        else -> @Suppress("DEPRECATION") (getSerializableExtra(key) as ArrayList<T>)
    }
}

inline fun <reified T : Serializable> Bundle.serializeArrayList(key: String): ArrayList<T> {
    return when {
        Build.VERSION.SDK_INT >= 33 -> getSerializable(key)!! as ArrayList<T>
        else -> @Suppress("DEPRECATION") (getSerializable(key) as ArrayList<T>)
    }
}

inline fun <reified T : Serializable> Bundle.serializeData(key: String): T? = when {
    Build.VERSION.SDK_INT >= 33 -> getSerializable(key, T::class.java)
    else -> @Suppress("DEPRECATION") (getSerializable(key) as T?)
}


inline fun <reified T> convertData(responseData: String): T {
    return Gson().fromJson(responseData, T::class.java)
}
inline fun <reified T> convertList(responseData: String): ArrayList<T> {
    val gson = Gson()
    val companyListType = object : TypeToken<ArrayList<T>>() {}.type
    return gson.fromJson(responseData, companyListType)
}




fun AppCompatTextView.background(drawable:Int) {
    this.background = ContextCompat.getDrawable(this.context,drawable)
}

fun View.background(drawable:Int) {
    this.background = ContextCompat.getDrawable(this.context,drawable)
}
fun AppCompatButton.textColor(drawable:Int) {
    this.setTextColor(ContextCompat.getColor(this.context,drawable))
}





