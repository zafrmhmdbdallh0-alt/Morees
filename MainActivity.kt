// © 2026 Mohamed Murshid — All rights reserved. Developed by Mohamed Murshid.
package com.murshid.morseflash

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader

class MainActivity : Activity() {
    private lateinit var web: WebView
    private var pending: PermissionRequest? = null

    inner class TorchBridge {
        private val cm: CameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        private val camId: String? = findFlashCamera()

        private fun findFlashCamera(): String? {
            try {
                for (id in cm.cameraIdList) {
                    val c = cm.getCameraCharacteristics(id)
                    val hasFlash = c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                    val back = c.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                    if (hasFlash && back) return id
                }
            } catch (e: Exception) {
            }
            return null
        }

        @JavascriptInterface
        fun available(): Boolean = camId != null

        @JavascriptInterface
        fun set(on: Boolean) {
            val id = camId ?: return
            try {
                cm.setTorchMode(id, on)
            } catch (e: Exception) {
            }
        }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        web = WebView(this)
        setContentView(web)
        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this)).build()
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.addJavascriptInterface(TorchBridge(), "Torch")
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(v: WebView, r: WebResourceRequest) =
                loader.shouldInterceptRequest(r.url)
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(req: PermissionRequest) {
                runOnUiThread {
                    val need = ArrayList<String>()
                    for (r in req.resources) {
                        if (r == PermissionRequest.RESOURCE_VIDEO_CAPTURE) need.add(Manifest.permission.CAMERA)
                        if (r == PermissionRequest.RESOURCE_AUDIO_CAPTURE) need.add(Manifest.permission.RECORD_AUDIO)
                    }
                    val missing = need.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
                    if (missing.isEmpty()) {
                        req.grant(req.resources)
                    } else {
                        pending = req
                        requestPermissions(missing.toTypedArray(), 7)
                    }
                }
            }
        }
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }

    override fun onRequestPermissionsResult(c: Int, p: Array<String>, g: IntArray) {
        val r = pending
        pending = null
        if (r != null) {
            var ok = g.isNotEmpty()
            for (x in g) if (x != PackageManager.PERMISSION_GRANTED) ok = false
            if (ok) r.grant(r.resources) else r.deny()
        }
    }
}
