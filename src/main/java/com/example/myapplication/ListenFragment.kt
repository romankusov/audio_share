package com.example.myapplication

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class ListenFragment : Fragment() {

    private var isScanning = false
    private val handler = Handler(Looper.getMainLooper())
    private var scanRunnable: Runnable? = null

    private lateinit var statusDot: View
    private lateinit var statusText: TextView
    private lateinit var findCard: MaterialCardView
    private lateinit var findButtonText: TextView
    private lateinit var scanProgress: ProgressBar
    private lateinit var recyclerView: RecyclerView
    private lateinit var volumeSeek: SeekBar

    private val broadcasterList = mutableListOf<BroadcasterItem>()
    private lateinit var adapter: BroadcasterAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_listen, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        statusDot = view.findViewById(R.id.listenStatusDot)
        statusText = view.findViewById(R.id.listenStatusText)
        findCard = view.findViewById(R.id.findButtonCard)
        findButtonText = view.findViewById(R.id.findButtonText)
        scanProgress = view.findViewById(R.id.scanProgress)
        recyclerView = view.findViewById(R.id.broadcastersList)
        volumeSeek = view.findViewById(R.id.volumeSeek)

        // Настройка RecyclerView
        adapter = BroadcasterAdapter { item ->
            // Подключение к ведущему
            statusText.text = "Подключено к ${item.name}"
            statusDot.setBackgroundResource(R.drawable.circle_green)
            statusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_green))
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Управление громкостью
        volumeSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                // TODO: Изменение громкости
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Кнопка поиска
        findCard.setOnClickListener {
            toggleScan()
        }

        // Загрузка демо-данных
        loadDemoData()
    }

    private fun toggleScan() {
        isScanning = !isScanning
        if (isScanning) {
            startScan()
        } else {
            stopScan()
        }
    }

    private fun startScan() {
        val context = requireContext()
        findButtonText.visibility = View.GONE
        scanProgress.visibility = View.VISIBLE
        findCard.setStrokeColor(ContextCompat.getColorStateList(context, R.color.accent_red))

        statusText.text = "ИДЁТ ПОИСК..."
        statusDot.setBackgroundResource(R.drawable.circle_orange)
        statusText.setTextColor(ContextCompat.getColor(context, R.color.accent_orange))

        broadcasterList.clear()
        adapter.updateList(broadcasterList)

        scanRunnable = object : Runnable {
            var count = 0
            override fun run() {
                if (!isScanning) return

                count++
                val fakeDevices = listOf(
                    "Pixel 8 Pro",
                    "Samsung S24",
                    "OnePlus 12",
                    "Xiaomi 14",
                    "Nothing Phone 2"
                )

                if (count <= fakeDevices.size) {
                    broadcasterList.add(
                        BroadcasterItem(
                            name = fakeDevices[count - 1],
                            ip = "192.168.1.${100 + count * 7}",
                            isLive = true
                        )
                    )
                    adapter.updateList(broadcasterList)
                }

                if (count < 8) {
                    handler.postDelayed(this, 600)
                } else {
                    stopScan()
                    statusText.text = "Найдено ${broadcasterList.size} ведущих"
                    statusDot.setBackgroundResource(R.drawable.circle_green)
                    statusText.setTextColor(ContextCompat.getColor(context, R.color.accent_green))
                }
            }
        }
        handler.post(scanRunnable!!)
    }

    private fun stopScan() {
        isScanning = false
        scanRunnable?.let { handler.removeCallbacks(it) }
        scanRunnable = null

        findButtonText.visibility = View.VISIBLE
        scanProgress.visibility = View.GONE
        findCard.setStrokeColor(ContextCompat.getColorStateList(requireContext(), R.color.tab_inactive))

        if (broadcasterList.isEmpty()) {
            statusText.text = "НЕ ПОДКЛЮЧЕНО"
            statusDot.setBackgroundResource(R.drawable.circle_gray)
            statusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted))
        }
    }

    private fun loadDemoData() {
        broadcasterList.addAll(
            listOf(
                BroadcasterItem("Pixel 8 Pro", "192.168.1.100", true),
                BroadcasterItem("Samsung S24", "192.168.1.101", true),
                BroadcasterItem("OnePlus 12", "192.168.1.102", false)
            )
        )
        adapter.updateList(broadcasterList)
        statusText.text = "Найдено ${broadcasterList.size} ведущих"
        statusDot.setBackgroundResource(R.drawable.circle_green)
        statusText.setTextColor(ContextCompat.getColor(
            requireContext(), R.color.accent_green))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopScan()
    }
}

data class BroadcasterItem(
    val name: String,
    val ip: String,
    val isLive: Boolean
)