package com.android.bankingapp.utils

import com.android.bankingapp.BuildConfig

object Constants {

    const val SP_NAME ="com.android.bankingapp"
    const val TOKEN ="${SP_NAME}_token"
    const val IS_LOGGED_IN ="${SP_NAME}_is_logged"
    const val NO_INTERNET ="No Internet connection "
    const val COMMON_INTERNET ="No Internet connection "
    const val COMMON_TYPE ="COMMON_TYPE"
    const val SUCCESS ="SUCCESS"
    const val GET_API =1
    const val MULTIPART_API =2
    const val POST_API =3
    const val TOKEN_EXPIRED =100
    const val SPLASH_DELAY: Long =1500


    const val USERNAME= BuildConfig.TEST_USER
    const val PASSWORD=BuildConfig.TEST_PASSWORD

}