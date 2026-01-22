package com.opensociety.sparrow.chatextensions

import android.view.View
import android.view.inputmethod.InputMethodManager

class NumberPickerHelper(
    private val numberPickerView: View,
    private val chatMessageInput: View,
    private val inputMethodManager: InputMethodManager
) {

    private var isNumberPickerVisible = false

    fun toggleNumberPickerVisibility() {
        if (isNumberPickerVisible) {
            hideNumberPicker()
        } else {
            showNumberPicker()
        }
    }

    private fun showNumberPicker() {
        inputMethodManager.hideSoftInputFromWindow(chatMessageInput.windowToken, 0)
        numberPickerView.visibility = View.VISIBLE
        isNumberPickerVisible = true
    }

    private fun hideNumberPicker() {
        numberPickerView.visibility = View.GONE
        isNumberPickerVisible = false
    }
}

