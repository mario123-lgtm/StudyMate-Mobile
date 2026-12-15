package com.example.studymate

import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.data.api.SupabaseApiClient
import com.example.studymate.data.model.TugasModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KalenderTugasActivity : AppCompatActivity() {

    private lateinit var calendarView: CalendarView
    private lateinit var recyclerTugas: RecyclerView
    private lateinit var tvTanggal: TextView
    private lateinit var tvInfo: TextView
    private lateinit var taskAdapter: SupabaseTaskAdapter

    private var semuaTugas = emptyList<TugasModel>()
    private var tanggalDipilih = ""
    private var loadJob: Job? = null
    private var dataSiap = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_kalender_tugas)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.kalenderRoot)
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        calendarView =
            findViewById(R.id.calendarTugas)

        recyclerTugas =
            findViewById(R.id.recyclerKalender)

        tvTanggal =
            findViewById(R.id.tvTanggalKalender)

        tvInfo =
            findViewById(R.id.tvInfoKalender)

        recyclerTugas.layoutManager =
            LinearLayoutManager(this)

        taskAdapter = SupabaseTaskAdapter(
            mutableListOf()
        ) { task ->

            startActivity(
                DetailTugasActivity.buatIntent(
                    this,
                    task
                )
            )
        }

        recyclerTugas.adapter = taskAdapter

        val formatTanggal = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        tanggalDipilih =
            formatTanggal.format(
                Date(calendarView.date)
            )

        tampilkanTanggal()

        calendarView.setOnDateChangeListener {
                _, year, month, dayOfMonth ->

            tanggalDipilih = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                year,
                month + 1,
                dayOfMonth
            )

            tampilkanTanggal()

            if (dataSiap) {
                filterTugas()
            }
        }

        findViewById<Button>(
            R.id.btnKembaliKalender
        ).setOnClickListener {

            finish()
        }

        findViewById<Button>(
            R.id.btnRefreshKalender
        ).setOnClickListener {

            muatTugas()
        }
    }

    override fun onResume() {

        super.onResume()

        if (::taskAdapter.isInitialized) {

            muatTugas()
        }
    }

    // AMBIL DATA SUPABASE
    private fun muatTugas() {

        loadJob?.cancel()

        dataSiap = false
        tvInfo.text = "Memuat data tugas..."

        taskAdapter.tasks.clear()
        taskAdapter.notifyDataSetChanged()

        loadJob = lifecycleScope.launch {

            try {

                val response =
                    SupabaseApiClient.apiService.getTugas(
                        SupabaseApiClient.API_KEY
                    )

                if (response.isSuccessful) {

                    semuaTugas =
                        response.body() ?: emptyList()

                    dataSiap = true

                    filterTugas()

                } else {

                    tvInfo.text =
                        "Gagal memuat tugas (${response.code()})"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                tvInfo.text =
                    "Gagal memuat data. Periksa koneksi internet."
            }
        }
    }
    // FILTER BERDASARKAN TANGGAL

    private fun filterTugas() {

        val hasil = semuaTugas.filter {

            it.deadline.take(10) == tanggalDipilih
        }

        taskAdapter.tasks.clear()

        taskAdapter.tasks.addAll(hasil)

        taskAdapter.notifyDataSetChanged()

        tvInfo.text = if (hasil.isEmpty()) {

            "Tidak ada tugas pada tanggal ini."

        } else {

            "${hasil.size} tugas ditemukan"
        }
    }
    // FORMAT TANGGAL

    private fun tampilkanTanggal() {

        val formatInput = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        val formatOutput = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale("id", "ID")
        )

        val tanggal = formatInput.parse(
            tanggalDipilih
        )

        tvTanggal.text = if (tanggal != null) {

            "Tugas pada ${formatOutput.format(tanggal)}"

        } else {

            "Tugas pada $tanggalDipilih"
        }
    }
}
