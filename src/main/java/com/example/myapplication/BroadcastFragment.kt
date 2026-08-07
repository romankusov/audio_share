package com.example.myapplication

import android.animation.AnimatorInflater
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView

class BroadcastFragment : Fragment() {

    private var isBroadcasting = false
    private var seconds = 0
    private val handler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null

    private lateinit var statusDot: View
    private lateinit var statusText: TextView
    private lateinit var broadcastCard: MaterialCardView
    private lateinit var broadcastButtonText: TextView
    private lateinit var broadcastIcon: ImageView   // <-- изменено с View на ImageView
    private lateinit var pulseRing: View
    private lateinit var timerText: TextView
    private lateinit var listenerCount: TextView
    private lateinit var deviceName: TextView
    private lateinit var deviceIp: TextView
    private lateinit var shareButton: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_broadcast, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        statusDot = view.findViewById(R.id.statusDot)
        statusText = view.findViewById(R.id.statusText)
        broadcastCard = view.findViewById(R.id.broadcastButtonCard)
        broadcastButtonText = view.findViewById(R.id.broadcastButtonText)
        broadcastIcon = view.findViewById(R.id.broadcastIcon)   // теперь ImageView
        pulseRing = view.findViewById(R.id.pulseRing)
        timerText = view.findViewById(R.id.timerText)
        listenerCount = view.findViewById(R.id.listenerCount)
        deviceName = view.findViewById(R.id.deviceName)
        deviceIp = view.findViewById(R.id.deviceIp)
        shareButton = view.findViewById(R.id.shareButton)

        // Устанавливаем информацию об устройстве
        deviceName.text = Build.MODEL
        deviceIp.text = "192.168.1.42" // заглушка, позже будет реальный IP

        // Начальное состояние
        updateUI(false)

        broadcastCard.setOnClickListener {
            toggleBroadcast()
        }

        shareButton.setOnClickListener {
            shareBroadcast()
        }
    }

    private fun toggleBroadcast() {
        isBroadcasting = !isBroadcasting
        updateUI(isBroadcasting)

        if (isBroadcasting) {
            startTimer()
            // TODO: Запустить вещание аудио
        } else {
            stopTimer()
            // TODO: Остановить вещание
        }
    }

    private fun updateUI(active: Boolean) {
        val context = requireContext()

        if (active) {
            statusDot.setBackgroundResource(R.drawable.circle_red)
            statusText.text = "ИДЁТ ТРАНСЛЯЦИЯ"
            statusText.setTextColor(ContextCompat.getColor(context, R.color.accent_red))

            broadcastButtonText.text = "СТОП"
            broadcastButtonText.setTextColor(ContextCompat.getColor(context, R.color.accent_red))
            broadcastIcon.setImageResource(R.drawable.ic_stop)
            broadcastIcon.setColorFilter(ContextCompat.getColor(context, R.color.accent_red))

            broadcastCard.setStrokeColor(ContextCompat.getColorStateList(context, R.color.accent_red))

            pulseRing.visibility = View.VISIBLE
            val pulseAnim = AnimatorInflater.loadAnimator(context, R.anim.pulse_animation)
            pulseAnim.setTarget(pulseRing)
            pulseAnim.start()

            listenerCount.text = "👥 0 слушателей"
            listenerCount.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))

        } else {
            statusDot.setBackgroundResource(R.drawable.circle_gray)
            statusText.text = "ОЖИДАНИЕ"
            statusText.setTextColor(ContextCompat.getColor(context, R.color.text_muted))

            broadcastButtonText.text = "СТАРТ"
            broadcastButtonText.setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            broadcastIcon.setImageResource(R.drawable.ic_mic)
            broadcastIcon.setColorFilter(ContextCompat.getColor(context, R.color.text_muted))

            broadcastCard.setStrokeColor(ContextCompat.getColorStateList(context, R.color.tab_inactive))

            pulseRing.visibility = View.GONE
            pulseRing.animate().cancel()

            timerText.text = "00:00:00"
            listenerCount.text = "👥 0 слушателей"
            listenerCount.setTextColor(ContextCompat.getColor(context, R.color.text_muted))
        }
    }

    private fun startTimer() {
        seconds = 0
        timerRunnable = object : Runnable {
            override fun run() {
                seconds++
                val h = seconds / 3600
                val m = (seconds % 3600) / 60
                val s = seconds % 60
                timerText.text = String.format("%02d:%02d:%02d", h, m, s)
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(timerRunnable!!)
    }

    private fun stopTimer() {
        timerRunnable?.let { handler.removeCallbacks(it) }
        timerRunnable = null
    }

    private fun shareBroadcast() {
        // TODO: Поделиться ссылкой/QR
        statusText.text = "📤 Ссылка скопирована"
        handler.postDelayed({
            if (isBroadcasting) {
                statusText.text = "ИДЁТ ТРАНСЛЯЦИЯ"
            } else {
                statusText.text = "ОЖИДАНИЕ"
            }
        }, 2000)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopTimer()
    }
}