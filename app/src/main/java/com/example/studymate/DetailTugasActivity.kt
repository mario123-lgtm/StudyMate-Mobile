package com.example.studymate

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.studymate.data.api.SupabaseApiClient
import com.example.studymate.data.model.TugasModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class DetailTugasActivity : AppCompatActivity() {

    private var tugasId = -1L
    private var tugas: TugasModel? = null
    private var loadJob: Job? = null

    private lateinit var btnEdit: Button
    private lateinit var btnMuatUlang: Button
    private lateinit var tvInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_tugas)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.detailRoot)
        ) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            view.setPadding(
                bars.left, bars.top,
                bars.right, bars.bottom
            )
            insets
        }

        tugasId = intent.getLongExtra("id", -1L)

        if (tugasId == -1L) {
            Toast.makeText(
                this,
                "ID tugas tidak tersedia",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        btnEdit = findViewById(R.id.btnEditDetail)
        btnMuatUlang = findViewById(R.id.btnMuatUlangDetail)
        tvInfo = findViewById(R.id.tvInfoDetail)

        btnEdit.isEnabled = false

        findViewById<Button>(
            R.id.btnKembaliDetail
        ).setOnClickListener {
            finish()
        }

        btnMuatUlang.setOnClickListener {
            muatTugas()
        }

        btnEdit.setOnClickListener {

            val data = tugas ?: return@setOnClickListener

            val intent = Intent(
                this,
                TambahTugasActivity::class.java
            )

            intent.putExtra("id", data.id)
            intent.putExtra("judul", data.judul)
            intent.putExtra("mataKuliah", data.kategori)
            intent.putExtra("deadline", data.deadline)
            intent.putExtra("prioritas", data.prioritas)

            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()

        if (::btnEdit.isInitialized) {
            muatTugas()
        }
    }

    private fun muatTugas() {

        loadJob?.cancel()

        btnEdit.isEnabled = false
        btnMuatUlang.isEnabled = false

        tvInfo.visibility = View.VISIBLE
        tvInfo.text = "Memuat detail tugas..."

        loadJob = lifecycleScope.launch {

            try {

                val response =
                    SupabaseApiClient.apiService.getTugasById(
                        SupabaseApiClient.API_KEY,
                        "eq.$tugasId"
                    )

                if (!response.isSuccessful) {
                    tvInfo.text =
                        "Gagal memuat tugas (${response.code()})"

                    return@launch
                }

                val data = response.body()?.firstOrNull()

                if (data == null) {

                    tugas = null

                    tvInfo.text = "Tugas tidak ditemukan."

                    findViewById<View>(
                        R.id.cardDetailTugas
                    ).visibility = View.GONE

                    return@launch
                }

                tugas = data

                tampilkan(data)

                tvInfo.visibility = View.GONE
                btnEdit.isEnabled = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                tvInfo.text =
                    "Gagal memuat tugas. Periksa koneksi."

            } finally {

                btnMuatUlang.isEnabled = true
            }
        }
    }

    private fun tampilkan(data: TugasModel) {

        findViewById<View>(
            R.id.cardDetailTugas
        ).visibility = View.VISIBLE

        findViewById<TextView>(
            R.id.tvDetailJudul
        ).text = data.judul

        findViewById<TextView>(
            R.id.tvDetailKategori
        ).text = data.kategori

        findViewById<TextView>(
            R.id.tvDetailDeadline
        ).text = data.deadline

        findViewById<TextView>(
            R.id.tvDetailPrioritas
        ).text = data.prioritas

        findViewById<TextView>(
            R.id.tvDetailStatus
        ).text = data.status?.takeIf {
            it.isNotBlank()
        } ?: "Belum tercatat"

        findViewById<TextView>(
            R.id.tvDetailCatatan
        ).text = data.catatan?.takeIf {
            it.isNotBlank()
        } ?: "Tidak ada catatan"
    }

    companion object {

        fun buatIntent(
            context: Context,
            task: TugasModel
        ): Intent {

            return Intent(
                context,
                DetailTugasActivity::class.java
            ).putExtra("id", task.id)
        }
    }
}
