package com.android.bankingapp.models

import java.io.Serializable


data class Account(
    val accountType: String,
    val accountNumber: String,
    val balance: String
) : Serializable


data class User(
    val id: Int,
    val name: String,
    val username: String,
    val email: String
)
