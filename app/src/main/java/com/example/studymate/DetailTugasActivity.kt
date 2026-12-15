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
    private var sedangUpdate = false

    private lateinit var btnEdit: Button
    private lateinit var btnMuatUlang: Button
    private lateinit var btnTandaiSelesai: Button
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
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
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
        btnTandaiSelesai = findViewById(R.id.btnTandaiSelesai)
        tvInfo = findViewById(R.id.tvInfoDetail)

        btnEdit.isEnabled = false
        btnTandaiSelesai.isEnabled = false

        findViewById<Button>(
            R.id.btnKembaliDetail
        ).setOnClickListener {
            finish()
        }

        btnMuatUlang.setOnClickListener {
            muatTugas()
        }

        // Membuka halaman edit tugas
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

        // Mengubah status tugas
        btnTandaiSelesai.setOnClickListener {
            ubahStatusTugas()
        }
    }

    override fun onResume() {
        super.onResume()

        if (::btnEdit.isInitialized && !sedangUpdate) {
            muatTugas()
        }
    }

    // Mengambil detail tugas dari Supabase
    private fun muatTugas() {

        if (sedangUpdate) return

        loadJob?.cancel()

        tugas = null

        btnEdit.isEnabled = false
        btnMuatUlang.isEnabled = false
        btnTandaiSelesai.isEnabled = false

        findViewById<View>(
            R.id.cardDetailTugas
        ).visibility = View.GONE

        tvInfo.visibility = View.VISIBLE
        tvInfo.text = "Memuat detail tugas..."

        loadJob = lifecycleScope.launch {

            try {

                val response = SupabaseApiClient
                    .apiService
                    .getTugasById(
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
                    tvInfo.text = "Tugas tidak ditemukan."
                    return@launch
                }

                tugas = data

                tampilkan(data)

                tvInfo.visibility = View.GONE

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                tvInfo.text =
                    "Gagal memuat tugas. Periksa koneksi."

            } finally {

                aturTombol()
            }
        }
    }

    // Menampilkan informasi tugas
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
        } ?: "Belum Selesai"

        findViewById<TextView>(
            R.id.tvDetailCatatan
        ).text = data.catatan?.takeIf {
            it.isNotBlank()
        } ?: "Tidak ada catatan"

        tampilkanTombolStatus(data)
    }

    // Menyesuaikan tombol berdasarkan status tugas
    private fun tampilkanTombolStatus(data: TugasModel) {

        val selesai = data.status?.trim().equals(
            "Selesai",
            ignoreCase = true
        )

        btnTandaiSelesai.text = if (selesai) {
            "Tandai Belum Selesai"
        } else {
            "Tandai Selesai"
        }
    }

    // Menyimpan perubahan status ke Supabase
    private fun ubahStatusTugas() {

        val data = tugas ?: return

        if (sedangUpdate) return

        val statusBaru = if (
            data.status?.trim().equals(
                "Selesai",
                ignoreCase = true
            )
        ) {
            "Belum Selesai"
        } else {
            "Selesai"
        }

        sedangUpdate = true

        btnTandaiSelesai.isEnabled = false
        btnEdit.isEnabled = false
        btnMuatUlang.isEnabled = false

        btnTandaiSelesai.text = "Memperbarui..."

        lifecycleScope.launch {

            try {

                val response = SupabaseApiClient
                    .apiService
                    .updateStatusTugas(
                        SupabaseApiClient.API_KEY,
                        "eq.$tugasId",
                        mapOf("status" to statusBaru)
                    )

                if (response.isSuccessful) {

                    val dataBaru =
                        response.body()?.firstOrNull()

                    if (
                        dataBaru != null &&
                        dataBaru.id == tugasId &&
                        dataBaru.status == statusBaru
                    ) {

                        tugas = dataBaru

                        tampilkan(dataBaru)

                        Toast.makeText(
                            this@DetailTugasActivity,
                            "Status tugas berhasil diperbarui",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        Toast.makeText(
                            this@DetailTugasActivity,
                            "Perubahan status belum terkonfirmasi",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                } else {

                    val error = response.errorBody()?.string()
                        ?: "Tidak ada detail error"

                    Toast.makeText(
                        this@DetailTugasActivity,
                        "Gagal mengubah status: $error",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Toast.makeText(
                    this@DetailTugasActivity,
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                sedangUpdate = false

                tugas?.let {
                    tampilkanTombolStatus(it)
                }

                aturTombol()
            }
        }
    }

    private fun aturTombol() {

        btnEdit.isEnabled =
            tugas != null && !sedangUpdate

        btnTandaiSelesai.isEnabled =
            tugas != null && !sedangUpdate

        btnMuatUlang.isEnabled = !sedangUpdate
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
