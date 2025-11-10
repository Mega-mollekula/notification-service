package com.example.notificationservice

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.concurrent.TimeUnit
import android.widget.Toast
import androidx.work.WorkManager
import androidx.lifecycle.Observer
import androidx.work.*
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private var workId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etMessage = findViewById<EditText>(R.id.etMessage)
        val etDelay = findViewById<EditText>(R.id.etDelay)
        val btnSchedule = findViewById<Button>(R.id.btnSchedule)
        val btnCancel = findViewById<Button>(R.id.btnCancel)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        btnSchedule.setOnClickListener {
            val message = etMessage.text.toString().trim()
            val delayStr = etDelay.text.toString().trim()

            if (message.isEmpty() || delayStr.isEmpty()) {
                Toast.makeText(this, "Введите текст и задержку", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val delaySec = delayStr.toLongOrNull() ?: 0L
            if (delaySec <= 0) {
                Toast.makeText(this, "Введите положительное число", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = Data.Builder()
                .putString("message", message)
                .build()

            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInputData(data)
                .setInitialDelay(delaySec, TimeUnit.SECONDS) // для теста в секундах
                .addTag("one_time_reminder")
                .build()

            WorkManager.getInstance(this).enqueue(request)
            workId = request.id.toString()

            tvStatus.text = "Статус: ЗАПЛАНИРОВАНО через $delaySec сек"

            WorkManager.getInstance(this)
                .getWorkInfoByIdLiveData(request.id)
                .observe(this, Observer { info ->
                    if (info != null) {
                        tvStatus.text = "Статус: ${info.state.name}"
                    }
                })
        }

        btnCancel.setOnClickListener {
            workId?.let {
                WorkManager.getInstance(this).cancelWorkById(UUID.fromString(it))
                tvStatus.text = "Статус: ОТМЕНЕНО"
            } ?: Toast.makeText(this, "Нет запланированной задачи", Toast.LENGTH_SHORT).show()
        }
    }
}

