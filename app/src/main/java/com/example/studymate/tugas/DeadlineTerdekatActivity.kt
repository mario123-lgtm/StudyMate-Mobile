package com.example.studymate

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.data.api.SupabaseApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeadlineTerdekatActivity : AppCompatActivity() {

    private lateinit var recyclerTugas: RecyclerView
    private lateinit var taskAdapter: SupabaseTaskAdapter
    private lateinit var tvInfo: TextView
    private lateinit var tvTanggal: TextView

    private var loadJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_deadline_terdekat)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.deadlineRoot)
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

        recyclerTugas =
            findViewById(R.id.recyclerDeadline)

        tvInfo =
            findViewById(R.id.tvInfoDeadline)

        tvTanggal =
            findViewById(R.id.tvTanggalDeadline)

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

        findViewById<Button>(
            R.id.btnRefreshDeadline
        ).setOnClickListener {

            muatTugas()
        }

        findViewById<Button>(
            R.id.btnKembaliDeadline
        ).setOnClickListener {

            finish()
        }
    }

    override fun onResume() {

        super.onResume()

        if (::taskAdapter.isInitialized) {

            muatTugas()
        }
    }

    // =========================
    // AMBIL DATA SUPABASE
    // =========================

    private fun muatTugas() {

        loadJob?.cancel()

        tvInfo.text = "Memuat deadline tugas..."

        taskAdapter.tasks.clear()
        taskAdapter.notifyDataSetChanged()

        val hariIni = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())

        val tanggalIndonesia = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale("id", "ID")
        ).format(Date())

        tvTanggal.text = "Hari ini: $tanggalIndonesia"

        loadJob = lifecycleScope.launch {

            try {

                val response =
                    SupabaseApiClient.apiService.getTugas(
                        SupabaseApiClient.API_KEY
                    )

                if (response.isSuccessful) {

                    val semuaTugas =
                        response.body() ?: emptyList()

                    // FILTER DEADLINE TERDEKAT

                    val hasil = semuaTugas.filter { tugas ->

                        val deadline =
                            tugas.deadline.take(10)

                        deadline.length == 10 &&
                                deadline >= hariIni &&
                                !tugas.status.equals(
                                    "Selesai",
                                    ignoreCase = true
                                )

                    }.sortedBy { tugas ->

                        tugas.deadline
                    }

                    taskAdapter.tasks.clear()
                    taskAdapter.tasks.addAll(hasil)
                    taskAdapter.notifyDataSetChanged()

                    tvInfo.text = if (hasil.isEmpty()) {

                        "Tidak ada deadline tugas mendatang."

                    } else {

                        "${hasil.size} tugas mendatang"
                    }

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
}
