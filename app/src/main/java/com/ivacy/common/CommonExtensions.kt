package com.ivacy.common

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.FragmentActivity
import com.ivacy.R
import com.nispok.snackbar.enums.SnackbarType

inline fun <reified T : Any> FragmentActivity.launchActivity(
    options: Bundle? = null,
    noinline init: Intent.() -> Unit = {}
) {
    val intent = newIntent<T>(this)
    intent.init()
    startActivity(intent, options)
    overridePendingTransition(R.anim.enter, R.anim.exit)
}

inline fun <reified T : Any> newIntent(context: Context): Intent =
    Intent(context, T::class.java)

fun Context.toast(msg: String) {
    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}

fun Context.toast(@StringRes resId: Int) {
    toast(getString(resId))
}

fun View.visible() {
    if (visibility == View.GONE || visibility == View.INVISIBLE) {
        visibility = View.VISIBLE
    }
}

fun View.invisible() {
    if (visibility == View.GONE || visibility == View.VISIBLE) {
        visibility = View.INVISIBLE
    }
}

fun View.gone() {
    if (visibility == View.VISIBLE) {
        visibility = View.GONE
    }
}

fun EditText.afterTextChanged(afterTextChanged: (String) -> Unit) {
    this.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(editable: Editable?) {
            afterTextChanged.invoke(editable.toString())
        }
    })
}

fun Activity.hideKeyboard() {
    val view: View? = currentFocus
    view?.let {
        val inputMethodManager =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }
}

fun FragmentActivity.finishWithPendingTransition() {
    finish()
    overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit)
}

fun View.addRipple() = with(TypedValue()) {
    context.theme.resolveAttribute(android.R.attr.selectableItemBackground, this, true)
    setBackgroundResource(resourceId)
}

fun View.addCircleRipple() = with(TypedValue()) {
    context.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, this, true)
    setBackgroundResource(resourceId)
}



fun Context.showSnackBarMultiline(message: String?) {
    var errorMessage = message ?: "Something went wrong"
    if (errorMessage.lowercase().contains("purevpn")) {
        errorMessage = "Something went wrong"
    }
    com.nispok.snackbar.SnackbarManager.show(
        com.nispok.snackbar.Snackbar.with(this) // context
            .type(SnackbarType.MULTI_LINE) // Set is as a multi-line snackbar
            .text(errorMessage) // text to be displayed
            .duration(com.nispok.snackbar.Snackbar.SnackbarDuration.LENGTH_LONG) // make it shorter
            .animation(true)
    ) // where it is displayed
}