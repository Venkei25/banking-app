
package com.android.bankingapp.vm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.android.bankingapp.network.ApiRepo
import com.android.bankingapp.network.EndPoints
import com.android.bankingapp.utils.Constants
import com.android.bankingapp.utils.Handlers
import com.android.bankingapp.utils.LogUtils

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject

import javax.inject.Inject

@HiltViewModel
class ApiVM @Inject constructor(
    private val repository: ApiRepo
) : ViewModel() {

    private val tag = "ApiVM==>"

    private val apiResponseMap =  mutableMapOf<String, MutableLiveData<String>>()

    val getApiUsers: LiveData<String> get() = getApiLiveData(EndPoints.GET_USERS)

    fun getApiLiveData(apiName: String): MutableLiveData<String> {
        return apiResponseMap.getOrPut(apiName) {
            MutableLiveData()
        }
    }

    fun callAPI(
        apiName: String,
        params: Map<String, Any>,
        apiType: Int
    ) {

        val liveData = getApiLiveData(apiName)

        viewModelScope.launch {

            liveData.value = null

            try {
                LogUtils.d(tag, "$apiName => $params")

                val response = repository.callAPI(
                    apiName,
                    params,
                    apiType
                )

                if (response == null) {
                    LogUtils.e(tag, "Empty response: $apiName")
                    return@launch
                }

                if (response.code() == 401) {
                    doLogout()
                    return@launch
                }

                if (response.isSuccessful && response.body() != null) {

                    val responseString = response.body()?.string().orEmpty()
                    val trimmedResponse = responseString.trim()

                    LogUtils.d(tag, "Response => $responseString")

                    when {
                        trimmedResponse.startsWith("[") -> {
                            // Valid JSON array
                            liveData.postValue(responseString)
                        }

                        trimmedResponse.startsWith("{") -> {
                            val jsonObject = JSONObject(responseString)

                            when (jsonObject.optInt("status_code")) {
                                4401, 4402, 4403 -> {
                                    doLogout()
                                    return@launch
                                }
                            }

                            liveData.postValue(responseString)
                        }

                        else -> {
                            LogUtils.e(tag, "Invalid JSON response: $apiName")
                            liveData.postValue(null)
                        }
                    }

                } else {
                    LogUtils.e(tag, "API Error $apiName => ${response.code()}")
                    liveData.postValue(null)
                }

            } catch (e: Exception) {
                LogUtils.e(  tag,"API call $apiName failed => ${e.message}"   )
            }
        }
    }

    private fun doLogout() {

        LogUtils.e(tag, "Logout Called")

        Handlers.applicationHandler
            .obtainMessage(Constants.TOKEN_EXPIRED)
            .sendToTarget()
    }
}
