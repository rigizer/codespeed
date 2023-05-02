package com.d208.codespeed.ui.base

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.d208.codespeed.R
import com.google.android.material.card.MaterialCardView

class CustomInterviewResult: ConstraintLayout {
    private lateinit var tvNum: TextView
    lateinit var tvResult: TextView
    lateinit var cvInterviewResult: MaterialCardView
    lateinit var cvInterviewResultNum: MaterialCardView

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet): super(context, attrs) {
        init()
        getAttrs(attrs)
    }

    private fun init() {
        val view = LayoutInflater.from(context).inflate(R.layout.custom_interview_result, this, false)
        addView(view)
        tvNum = findViewById(R.id.tv_custom_interview_result_num)
        tvResult = findViewById(R.id.tv_custom_interview_result)
        cvInterviewResult = findViewById(R.id.cv_interview_result)
        cvInterviewResultNum = findViewById(R.id.cv_custom_interview_result_num)
    }

    // attrs.xml 파일로부터 속성 정보 확보 - typedArray
    private fun getAttrs(attrs: AttributeSet) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomInterviewResult)
        setTypedArray(typedArray)
    }

    // 속성값을 view 요소들에 연결
    private fun setTypedArray(typedArray: TypedArray) {
        tvNum.text = typedArray.getText(R.styleable.CustomInterviewResult_num)
        typedArray.recycle()
    }

    fun setAttrs(isCorrect: Boolean) {
        if (isCorrect) {
            tvResult.text = "맞았습니다"
            cvInterviewResult.strokeColor = ContextCompat.getColor(context, R.color.emerald_300)
            cvInterviewResultNum.setCardBackgroundColor(ContextCompat.getColor(context, R.color.emerald_400))
        } else {
            tvResult.text = "틀렸습니다"
            cvInterviewResult.strokeColor = ContextCompat.getColor(context, R.color.sunset)
            cvInterviewResultNum.setCardBackgroundColor(ContextCompat.getColor(context, R.color.sunset))
        }

        invalidate()
        requestLayout()
    }
}