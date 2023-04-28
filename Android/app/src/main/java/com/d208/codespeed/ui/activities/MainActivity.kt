package com.d208.codespeed.ui.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.d208.codespeed.R
import com.d208.codespeed.databinding.ActivityMainBinding
import com.d208.codespeed.ui.base.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {

    override val layoutResourceId: Int
        get() = R.layout.activity_main

    override fun initStartView() {

    }

    override fun initDataBinding() {

    }

    override fun initAfterBinding() {

    }
}