package com.android.bankingapp.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.QueryMap
import retrofit2.http.Url

interface Api {


    @FormUrlEncoded
    @POST
    suspend fun callPostAPI(
        @Url apiName: String,
        @FieldMap params: Map<String, @JvmSuppressWildcards Any>
    ): Response<ResponseBody>

    @POST
    suspend fun callRawAPI(
        @Url apiName: String,
        @Body rawParams: RequestBody
    ): Response<ResponseBody>


    @GET
    suspend fun callGetAPI(
        @Url apiName: String,
        @QueryMap params: Map<String, @JvmSuppressWildcards Any>
    ): Response<ResponseBody>



    @Multipart
    @POST("{url}")
    suspend fun uploadImage(
        @Path(value = "url", encoded = true) url: String,
        @PartMap params: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part file: MultipartBody.Part
    ): Response<ResponseBody>

}