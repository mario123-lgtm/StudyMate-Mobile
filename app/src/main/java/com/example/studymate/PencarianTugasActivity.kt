package com.example.studymate

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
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

class PencarianTugasActivity : AppCompatActivity() {

    private lateinit var searchView: SearchView
    private lateinit var recyclerTugas: RecyclerView
    private lateinit var tvInfo: TextView
    private lateinit var taskAdapter: SupabaseTaskAdapter

    private var semuaTugas = emptyList<TugasModel>()
    private var loadJob: Job? = null
    private var dataSiap = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_pencarian_tugas)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.pencarianRoot)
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

        searchView =
            findViewById(R.id.searchTugas)

        recyclerTugas =
            findViewById(R.id.recyclerPencarian)

        tvInfo =
            findViewById(R.id.tvInfoPencarian)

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

        searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(
                    query: String?
                ): Boolean {

                    if (dataSiap) {
                        filterTugas(query.orEmpty())
                    }

                    searchView.clearFocus()

                    return true
                }

                override fun onQueryTextChange(
                    newText: String?
                ): Boolean {

                    if (dataSiap) {
                        filterTugas(newText.orEmpty())
                    }

                    return true
                }
            }
        )

        findViewById<Button>(
            R.id.btnRefreshPencarian
        ).setOnClickListener {

            muatTugas()
        }

        findViewById<Button>(
            R.id.btnKembaliPencarian
        ).setOnClickListener {

            finish()
        }

        searchView.clearFocus()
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

                    filterTugas(
                        searchView.query.toString()
                    )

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

    // =========================
    // FILTER PENCARIAN
    // =========================

    private fun filterTugas(keyword: String) {

        val kataKunci = keyword.trim()

        val hasil = semuaTugas.filter { tugas ->

            tugas.judul.contains(
                kataKunci,
                ignoreCase = true
            ) ||

                    tugas.kategori.contains(
                        kataKunci,
                        ignoreCase = true
                    )
        }

        taskAdapter.tasks.clear()

        taskAdapter.tasks.addAll(hasil)

        taskAdapter.notifyDataSetChanged()

        tvInfo.text = if (hasil.isEmpty()) {

            "Tidak ada tugas ditemukan."

        } else {

            "${hasil.size} tugas ditemukan"
        }
    }
}