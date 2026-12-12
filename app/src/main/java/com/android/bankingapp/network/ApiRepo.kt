    package com.android.bankingapp.network

    import android.annotation.SuppressLint
    import android.content.Context
    import android.os.Build
    import android.provider.Settings
    import com.android.bankingapp.utils.Constants
    import com.android.bankingapp.utils.LogUtils
    import com.android.bankingapp.utils.Utilities
    import com.google.gson.Gson
    import okhttp3.MediaType.Companion.toMediaTypeOrNull
    import okhttp3.MultipartBody
    import okhttp3.RequestBody
    import okhttp3.RequestBody.Companion.asRequestBody
    import okhttp3.RequestBody.Companion.toRequestBody
    import okhttp3.ResponseBody
    import retrofit2.Response
    import java.io.File
    import javax.inject.Inject

    class ApiRepo @Inject constructor(
        private val api: Api,
        private val context: Context

    ) {
        private val tag = "ApiRepo==>"

        suspend fun callAPI(
            apiName: String,
            params: Map<String, Any>,
            apiType: Int
        ): Response<ResponseBody>? {
            if (!Utilities.isNetworkAvailable(context)) {
                try {
                    Utilities.showToast(context, Constants.NO_INTERNET)
                } catch (e: Exception) {
                    LogUtils.e(tag, "Exception ${e.message}")
                }

                return null
            }

            val enhancedParams = params.toMutableMap().apply {
                put("device_id", getDeviceId())
                put("model", Build.MODEL ?: "unknown")
                put("manufacturer", Build.MANUFACTURER ?: "unknown")
                put("brand", Build.BRAND ?: "unknown")
                put("platform", "Android")
                put("os_version", Build.VERSION.RELEASE ?: "unknown")
                put("sdk_version", Build.VERSION.SDK_INT)
                put("app_version", getAppVersion())
                put("channel", "Staff App")
            }
            LogUtils.d(tag,"FINAL PARAMS ${enhancedParams}")


            return when (apiType) {



                0 -> api.callPostAPI(apiName, enhancedParams)
                Constants.GET_API -> api.callGetAPI(apiName, enhancedParams)
                2 -> {
                    val jsonPayload =
                        convertMapToJson(enhancedParams) // Function to convert Map to JSON String
                    val requestBody: RequestBody =
                        jsonPayload.toRequestBody("application/json".toMediaTypeOrNull())
                    LogUtils.d("ApiRepo==>", "$apiName => $requestBody")
                    api.callRawAPI(apiName, requestBody)
                }


                Constants.MULTIPART_API -> {
                    // Extract file and convert rest to RequestBody
                    val file = enhancedParams["file"] as File
                    enhancedParams.remove("file")

                    val partMap = enhancedParams.mapValues {
                        it.value.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                    }

                    val filePart = MultipartBody.Part.createFormData(
                        "file",  // 🔁 this should match your backend param name
                        file.name,
                        file.asRequestBody("image/*".toMediaTypeOrNull())
                    )

                    api.uploadImage(apiName, partMap, filePart)
                }


                else -> api.callPostAPI(apiName, enhancedParams)
            }
        }

        private fun convertMapToJson(map: Map<String, Any>): String {
            return Gson().toJson(map)
        }

        @SuppressLint("HardwareIds")
        private fun getDeviceId(): String {
            return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }

        private fun getAppVersion(): String {
            return try {
                val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                pInfo.versionName ?: "unknown"
            } catch (e: Exception) {
                "unknown"
            }
        }

    }