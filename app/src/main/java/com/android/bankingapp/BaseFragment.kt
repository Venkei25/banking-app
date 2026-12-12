package com.android.bankingapp

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.LiveData
import com.android.bankingapp.utils.Constants
import com.android.bankingapp.utils.LogUtils
import com.android.bankingapp.views.CommonActivity
import com.android.bankingapp.vm.ApiVM
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

@AndroidEntryPoint
open class BaseFragment : Fragment() {

    @Inject
    lateinit var apiCall: ApiVM


    fun showToast(msg: String) {
        Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
    }

    fun checkInternet() {
        if (!isNetworkAvailable()) {
            val intent = Intent(activity, CommonActivity::class.java)
            intent.putExtra(Constants.COMMON_TYPE, Constants.COMMON_INTERNET)
            startActivity(intent)

        }
    }


    fun isNetworkAvailable(): Boolean {
        // Get the ConnectivityManager system service
        val connectivityManager =
            requireActivity().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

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
        apiType: Int,
        params: Map<String, Any>,
        onSuccess: (Any) -> Unit,
        onFailure: (JSONObject) -> Unit
    ) {

        liveData.removeObservers(this)

        liveData.observe(this) { responseString ->

            if (responseString.isNullOrBlank()) return@observe

            try {
                val response = responseString.trim()

                when {
                    response.startsWith("[") -> {
                        onSuccess(JSONArray(response))
                    }

                    response.startsWith("{") -> {
                        val jsonObject = JSONObject(response)

                        if (jsonObject.optInt("status_code") in
                            listOf(4401, 4402, 4403)
                        ) {
                            return@observe
                        }

                        onSuccess(jsonObject)
                    }

                    else -> {
                        onFailure(JSONObject(responseString))
                        LogUtils.e(
                            "observeApiResponse==>",
                            "Invalid response format: $endPoint"
                        )
                    }
                }

            } catch (e: Exception) {
                onFailure(JSONObject(responseString))
                LogUtils.e(
                    "observeApiResponse==>",
                    "Parsing error: ${e.message}"
                )
            }
        }

        apiCall.callAPI(endPoint, params, apiType)
    }

}