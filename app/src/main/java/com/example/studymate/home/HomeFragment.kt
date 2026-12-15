package com.example.studymate.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.DeadlineTerdekatActivity
import com.example.studymate.DetailTugasActivity
import com.example.studymate.KalenderTugasActivity
import com.example.studymate.PencarianTugasActivity
import com.example.studymate.ReminderDeadlineActivity
import com.example.studymate.R
import com.example.studymate.SupabaseTaskAdapter
import com.example.studymate.TambahTugasActivity
import com.example.studymate.data.api.SupabaseApiClient
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private lateinit var taskAdapter: SupabaseTaskAdapter

    private var loadJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.activity_dashboard,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        val toolbar =
            view.findViewById<Toolbar>(
                R.id.toolbar
            )

        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(toolbar)

        (requireActivity() as AppCompatActivity)
            .supportActionBar?.apply {

                title = "Home Dashboard"

                setDisplayHomeAsUpEnabled(false)
            }

        // RECYCLERVIEW
        val recyclerHome =
            view.findViewById<RecyclerView>(
                R.id.recyclerHomeTugas
            )

        recyclerHome.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerHome.isNestedScrollingEnabled = false

        taskAdapter = SupabaseTaskAdapter(
            mutableListOf()
        ) { task ->

            startActivity(
                DetailTugasActivity.buatIntent(
                    requireContext(),
                    task
                )
            )
        }

        recyclerHome.adapter = taskAdapter

        // TAMBAH TUGAS
        view.findViewById<Button>(
            R.id.btnTambahTugas
        ).setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    TambahTugasActivity::class.java
                )
            )
        }

        // PENGINGAT DEADLINE
        view.findViewById<Button>(
            R.id.btnPengingatDeadline
        ).setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    ReminderDeadlineActivity::class.java
                )
            )
        }

        // KALENDER TUGAS
        view.findViewById<Button>(
            R.id.btnKalenderTugas
        ).setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    KalenderTugasActivity::class.java
                )
            )
        }

        // PENCARIAN TUGAS
        view.findViewById<Button>(
            R.id.btnPencarianTugas
        ).setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    PencarianTugasActivity::class.java
                )
            )
        }

        // DEADLINE TERDEKAT
        view.findViewById<MaterialCardView>(
            R.id.cardDeadlineTerdekat
        ).setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    DeadlineTerdekatActivity::class.java
                )
            )
        }
    }

    // REFRESH DATA
    override fun onResume() {

        super.onResume()

        if (::taskAdapter.isInitialized) {

            muatDashboard()
        }
    }

    // AMBIL DATA SUPABASE
    private fun muatDashboard() {

        val root = view ?: return

        loadJob?.cancel()

        val tvJumlahHariIni =
            root.findViewById<TextView>(
                R.id.tvJumlahHariIni
            )

        val tvJumlahDeadline =
            root.findViewById<TextView>(
                R.id.tvJumlahDeadline
            )

        val tvJumlahSelesai =
            root.findViewById<TextView>(
                R.id.tvJumlahSelesai
            )

        val tvJumlahBelumSelesai =
            root.findViewById<TextView>(
                R.id.tvJumlahBelumSelesai
            )

        val tvInfo =
            root.findViewById<TextView>(
                R.id.tvInfoHome
            )

        tvInfo.text = "Memuat data tugas..."

        tvJumlahHariIni.text = "—"
        tvJumlahDeadline.text = "—"
        tvJumlahSelesai.text = "—"
        tvJumlahBelumSelesai.text = "—"

        taskAdapter.tasks.clear()
        taskAdapter.notifyDataSetChanged()

        val hariIni = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())

        loadJob =
            viewLifecycleOwner.lifecycleScope.launch {

                try {

                    val response =
                        SupabaseApiClient.apiService.getTugas(
                            SupabaseApiClient.API_KEY
                        )

                    if (response.isSuccessful) {

                        val semuaTugas =
                            response.body() ?: emptyList()

                        // TUGAS SELESAI

                        val tugasSelesai =
                            semuaTugas.filter { tugas ->

                                tugas.status?.trim().equals(
                                    "Selesai",
                                    ignoreCase = true
                                )
                            }

                        // TUGAS BELUM SELESAI

                        val tugasBelumSelesai =
                            semuaTugas.filter { tugas ->

                                !tugas.status?.trim().equals(
                                    "Selesai",
                                    ignoreCase = true
                                )
                            }

                        // TUGAS HARI INI

                        val tugasHariIni =
                            tugasBelumSelesai.filter { tugas ->

                                tugas.deadline.take(10) == hariIni
                            }

                        // DEADLINE TERDEKAT

                        val deadlineTerdekat =
                            tugasBelumSelesai.filter { tugas ->

                                val deadline =
                                    tugas.deadline.take(10)

                                deadline.length == 10 &&
                                        deadline >= hariIni
                            }

                        // UPDATE ANGKA DASHBOARD

                        tvJumlahHariIni.text =
                            tugasHariIni.size.toString()

                        tvJumlahDeadline.text =
                            deadlineTerdekat.size.toString()

                        tvJumlahSelesai.text =
                            tugasSelesai.size.toString()

                        tvJumlahBelumSelesai.text =
                            tugasBelumSelesai.size.toString()

                        // UPDATE DAFTAR TUGAS

                        taskAdapter.tasks.clear()

                        taskAdapter.tasks.addAll(
                            tugasHariIni
                        )

                        taskAdapter.notifyDataSetChanged()

                        tvInfo.text =
                            if (tugasHariIni.isEmpty()) {

                                "Tidak ada tugas untuk hari ini."

                            } else {

                                "${tugasHariIni.size} tugas hari ini"
                            }

                    } else {

                        tvInfo.text =
                            "Gagal memuat data (${response.code()})"
                    }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    tvInfo.text =
                        "Gagal memuat data. Periksa koneksi internet."
                }
            }
    }

    override fun onDestroyView() {

        loadJob?.cancel()

        loadJob = null

        super.onDestroyView()
    }
}
