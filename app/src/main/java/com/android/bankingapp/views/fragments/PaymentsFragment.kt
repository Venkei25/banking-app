package com.android.bankingapp.views.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.android.bankingapp.BaseFragment
import com.android.bankingapp.databinding.FragmentComingSoonBinding

class PaymentsFragment : BaseFragment() {

    private lateinit var mBinding: FragmentComingSoonBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mBinding = FragmentComingSoonBinding.inflate(layoutInflater)
        return mBinding.root
    }

}