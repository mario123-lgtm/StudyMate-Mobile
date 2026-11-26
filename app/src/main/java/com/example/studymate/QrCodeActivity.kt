package com.example.studymate

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.studymate.data.api.SupabaseApiClient
import com.example.studymate.data.model.TugasModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class QrCodeActivity : AppCompatActivity() {

    private lateinit var spinnerTugas: Spinner
    private lateinit var btnGenerate: Button
    private lateinit var ivQrCode: ImageView

    private var daftarTugas = listOf<TugasModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr_code)

        spinnerTugas = findViewById(R.id.spinnerTugas)
        btnGenerate = findViewById(R.id.btnGenerate)
        ivQrCode = findViewById(R.id.ivQrCode)

        val btnBack = findViewById<Button>(R.id.btnBack)

        btnGenerate.isEnabled = false

        // Mengambil daftar tugas dari Supabase
        loadTugas()

        spinnerTugas.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    ivQrCode.setImageDrawable(null)

                    btnGenerate.isEnabled =
                        position > 0 &&
                                position <= daftarTugas.size
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    btnGenerate.isEnabled = false
                }
            }

        btnGenerate.setOnClickListener {

            val posisi = spinnerTugas.selectedItemPosition

            val tugas =
                daftarTugas.getOrNull(posisi - 1)

            if (tugas == null) {
                Toast.makeText(
                    this,
                    "Pilih tugas terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val isiQR = """
                StudyMate
                Judul: ${tugas.judul}
                Deadline: ${tugas.deadline}
                Kategori: ${tugas.kategori}
                Prioritas: ${tugas.prioritas}
            """.trimIndent()

            try {
                ivQrCode.setImageBitmap(createQR(isiQR))
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Gagal membuat QR Code",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadTugas() {

        tampilkanDropdown(listOf("Memuat daftar tugas..."))

        lifecycleScope.launch {

            try {

                val response =
                    SupabaseApiClient.apiService.getTugas(
                        SupabaseApiClient.API_KEY
                    )

                if (response.isSuccessful) {

                    daftarTugas =
                        response.body().orEmpty()

                    if (daftarTugas.isEmpty()) {

                        tampilkanDropdown(
                            listOf("Belum ada tugas")
                        )

                    } else {

                        val namaTugas =
                            listOf("Pilih tugas") +
                                    daftarTugas.map { it.judul }

                        tampilkanDropdown(namaTugas)
                    }

                } else {

                    tampilkanDropdown(
                        listOf("Gagal memuat tugas")
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                tampilkanDropdown(
                    listOf("Gagal memuat tugas")
                )

                Toast.makeText(
                    this@QrCodeActivity,
                    "Gagal mengambil data Supabase",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun tampilkanDropdown(
        data: List<String>
    ) {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            data
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerTugas.adapter = adapter
    }

    private fun createQR(text: String): Bitmap {

        val writer = QRCodeWriter()

        val matrix = writer.encode(
            text,
            BarcodeFormat.QR_CODE,
            500,
            500,
            mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
        )

        return Bitmap.createBitmap(
            500,
            500,
            Bitmap.Config.RGB_565
        ).apply {

            for (x in 0 until 500) {
                for (y in 0 until 500) {

                    setPixel(
                        x,
                        y,
                        if (matrix.get(x, y))
                            Color.BLACK
                        else
                            Color.WHITE
                    )
                }
            }
        }
    }
}
