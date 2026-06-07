package com.example.nophish

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private var isConnected = false
    private lateinit var btnConnect: View
    private lateinit var tvStatus: TextView
    private lateinit var tvStatusSub: TextView
    private lateinit var logoImage: ImageView
    private lateinit var waveView: WaveView
    private lateinit var pulseRing1: View
    private lateinit var pulseRing2: View
    private lateinit var tvTimer: TextView
    private lateinit var tvIpAddress: TextView

    private var timerSeconds = 0
    private val timerHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (isConnected) {
                timerSeconds++
                val hours = timerSeconds / 3600
                val minutes = (timerSeconds % 3600) / 60
                val seconds = timerSeconds % 60
                tvTimer.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                timerHandler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
        startIdleAnimation()
    }

    private fun initViews() {
        btnConnect = findViewById(R.id.btnConnect)
        tvStatus = findViewById(R.id.tvStatus)
        tvStatusSub = findViewById(R.id.tvStatusSub)
        logoImage = findViewById(R.id.logoImage)
        waveView = findViewById(R.id.waveView)
        pulseRing1 = findViewById(R.id.pulseRing1)
        pulseRing2 = findViewById(R.id.pulseRing2)
        tvTimer = findViewById(R.id.tvTimer)
        tvIpAddress = findViewById(R.id.tvIpAddress)
    }

    private fun setupClickListeners() {
        btnConnect.setOnClickListener {
            if (!isConnected) {
                connectVPN()
            } else {
                disconnectVPN()
            }
        }
    }

    private fun connectVPN() {
        isConnected = true
        tvStatus.text = "TERHUBUNG"
        tvStatusSub.text = "Koneksi Aman Aktif"
        tvIpAddress.text = "IP: 192.168.1.***"

        // Change button appearance
        btnConnect.background = ContextCompat.getDrawable(this, R.drawable.btn_disconnect)
        val btnText = btnConnect.findViewById<TextView>(R.id.btnText)
        btnText?.text = "PUTUSKAN"

        // Start wave animation
        waveView.startAnimation()

        // Start pulse rings
        startPulseAnimation()

        // Start timer
        timerSeconds = 0
        timerHandler.post(timerRunnable)
        tvTimer.visibility = View.VISIBLE

        // Animate logo
        animateLogo(true)
    }

    private fun disconnectVPN() {
        isConnected = false
        tvStatus.text = "KETUK UNTUK TERHUBUNG"
        tvStatusSub.text = "Tidak Terlindungi"
        tvIpAddress.text = "IP: Tersembunyi"

        // Change button appearance
        btnConnect.background = ContextCompat.getDrawable(this, R.drawable.btn_connect)
        val btnText = btnConnect.findViewById<TextView>(R.id.btnText)
        btnText?.text = "HUBUNGKAN"

        // Stop wave animation
        waveView.stopAnimation()

        // Stop pulse
        stopPulseAnimation()

        // Stop timer
        timerHandler.removeCallbacks(timerRunnable)
        tvTimer.visibility = View.INVISIBLE

        // Animate logo
        animateLogo(false)
    }

    private fun startIdleAnimation() {
        // Gentle float animation for logo
        val floatAnim = ObjectAnimator.ofFloat(logoImage, "translationY", 0f, -20f, 0f)
        floatAnim.duration = 3000
        floatAnim.repeatCount = ValueAnimator.INFINITE
        floatAnim.interpolator = AccelerateDecelerateInterpolator()
        floatAnim.start()
    }

    private fun animateLogo(connecting: Boolean) {
        if (connecting) {
            ObjectAnimator.ofFloat(logoImage, "scaleX", 1f, 1.15f, 1f).apply {
                duration = 500
                start()
            }
            ObjectAnimator.ofFloat(logoImage, "scaleY", 1f, 1.15f, 1f).apply {
                duration = 500
                start()
            }
        } else {
            ObjectAnimator.ofFloat(logoImage, "scaleX", 1f, 0.9f, 1f).apply {
                duration = 400
                start()
            }
            ObjectAnimator.ofFloat(logoImage, "scaleY", 1f, 0.9f, 1f).apply {
                duration = 400
                start()
            }
        }
    }

    private fun startPulseAnimation() {
        pulseRing1.visibility = View.VISIBLE
        pulseRing2.visibility = View.VISIBLE

        animatePulseRing(pulseRing1, 0)
        animatePulseRing(pulseRing2, 600)
    }

    private fun animatePulseRing(ring: View, delay: Long) {
        ring.alpha = 0.8f
        ring.scaleX = 0.5f
        ring.scaleY = 0.5f

        val scaleX = ObjectAnimator.ofFloat(ring, "scaleX", 0.5f, 1.8f)
        val scaleY = ObjectAnimator.ofFloat(ring, "scaleY", 0.5f, 1.8f)
        val alpha = ObjectAnimator.ofFloat(ring, "alpha", 0.8f, 0f)

        android.animation.AnimatorSet().apply {
            playTogether(scaleX, scaleY, alpha)
            duration = 1800
            startDelay = delay
            interpolator = DecelerateInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (isConnected) {
                        start()
                    }
                }
            })
            start()
        }
    }

    private fun stopPulseAnimation() {
        pulseRing1.visibility = View.INVISIBLE
        pulseRing2.visibility = View.INVISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        timerHandler.removeCallbacks(timerRunnable)
    }
}