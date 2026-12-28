package com.stormbrowser.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.text.InputType
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import java.net.URLEncoder

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var addressBar: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 8, 8, 8)
        }

        addressBar = EditText(this).apply {
            hint = "Search or enter website"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_GO
        }

        val goButton = Button(this).apply {
            text = "Go"
            setOnClickListener {
                loadAddress(addressBar.text.toString())
            }
        }

        toolbar.addView(
            addressBar,
            LinearLayout.LayoutParams(0, 52, 1f)
        )

        toolbar.addView(goButton)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(
                    view: WebView?,
                    url: String?
                ) {
                    super.onPageFinished(view, url)

                    if (url != null) {
                        addressBar.setText(url)
                    }
                }
            }

            webChromeClient = WebChromeClient()
        }

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        fun addButton(
            label: String,
            action: () -> Unit
        ) {
            val button = Button(this).apply {
                text = label
                setOnClickListener { action() }
            }

            navigation.addView(
                button,
                LinearLayout.LayoutParams(0, 52, 1f)
            )
        }

        addButton("Back") {
            if (webView.canGoBack()) webView.goBack()
        }

        addButton("Forward") {
            if (webView.canGoForward()) webView.goForward()
        }

        addButton("Refresh") {
            webView.reload()
        }

        addButton("Home") {
            webView.loadUrl("https://www.google.com")
        }

        addressBar.setOnEditorActionListener {
            _, actionId, _ ->

            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadAddress(addressBar.text.toString())
                true
            } else {
                false
            }
        }

        root.addView(toolbar)

        root.addView(
            webView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(navigation)

        setContentView(root)

        webView.loadUrl("https://www.google.com")
    }

    private fun loadAddress(input: String) {
        val text = input.trim()

        if (text.isEmpty()) return

        val address = when {
            text.startsWith("https://", true) ||
            text.startsWith("http://", true) -> text

            text.contains(" ") ||
            !text.contains(".") ->
                "https://www.google.com/search?q=" +
                    URLEncoder.encode(text, "UTF-8")

            else -> "https://$text"
        }

        webView.loadUrl(address)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }

        super.onDestroy()
    }
}
