package com.android.bankingapp

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import com.android.bankingapp.databinding.CustomAlertBinding
import com.android.bankingapp.utils.Constants
import com.android.bankingapp.utils.LogUtils
import com.android.bankingapp.utils.MyPref
import com.android.bankingapp.utils.Utilities
import com.android.bankingapp.utils.capitalText
import com.android.bankingapp.utils.text
import com.android.bankingapp.views.CommonActivity
import com.android.bankingapp.views.auth.Login
import com.android.bankingapp.vm.ApiVM
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import javax.inject.Inject
import kotlin.jvm.java

@AndroidEntryPoint
open class BaseActivity : AppCompatActivity() {


    @Inject
    lateinit var apiCall: ApiVM

    fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    fun checkInternet() {
        if (!Utilities.isNetworkAvailable(this)) {
            val intent = Intent(this, CommonActivity::class.java)
            intent.putExtra(Constants.COMMON_TYPE, Constants.COMMON_INTERNET)
            startActivity(intent)
            finish()
        }
    }


    fun isNetworkAvailable(): Boolean {
        // Get the ConnectivityManager system service
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // For devices running Android 10 (API 29) and above
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            return capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } else {
            // For older versions of Android (below Android 10)
            val activeNetworkInfo = connectivityManager.activeNetworkInfo
            return activeNetworkInfo?.isConnected == true
        }
    }


    fun observeApiResponse(
        liveData: LiveData<String>,
        endPoint: String,
        apiType:Int,
        params: Map<String, Any>,
        onSuccess: (JSONObject) -> Unit,
        onFailure: (JSONObject) -> Unit,
    ) {

        LogUtils.d("observeApiResponse==>", "endPoint $endPoint params $params ")

        liveData.removeObservers(this)
        apiCall.callAPI(endPoint, params, apiType)
        liveData.observe(this) { responseString ->
            if (responseString != null) {

                LogUtils.d("observeApiResponse==>", responseString)

                val response = JSONObject(responseString)
                if (response.optBoolean(Constants.SUCCESS)) {
                    onSuccess(response)
                } else {
                    onFailure(response)
                }
            }
        }
    }


    interface OnDialogListener {
        fun onPositiveClick()
        fun onNegativeClick()
    }


    fun buttonsAlert(title: String, msg: String, listener: OnDialogListener) {
        val binding = CustomAlertBinding.inflate(layoutInflater)
        val dialog = Dialog(this)
        dialog.setContentView(binding.root)

        dialog.window?.setLayout(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        // Set the background of the dialog (optional, if you have a custom background)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent) // Set your custom background resource here

        dialog.window?.setDimAmount(0.6f)
        dialog.show()
        binding.tvTitle.text(title.capitalText())
        binding.tvMessage.text(msg.capitalText())
        binding.tvYes.setOnClickListener {
            listener.onPositiveClick()
            dialog.dismiss()
        }

        binding.tvNo.setOnClickListener {
            listener.onNegativeClick()
            dialog.dismiss()
        }
    }



    fun logout() {
        buttonsAlert(
            "Alert...!",
            "Are you sure , do you want to logout? Once logout you can't access the app.Click YES to proceed",
            object : OnDialogListener {
                override fun onPositiveClick() {

                    onLogout()
                }

                override fun onNegativeClick() {

                }
            })
    }

    private fun onLogout() {
        MyPref.clear()
        val intent = Intent(this, Login::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }



}