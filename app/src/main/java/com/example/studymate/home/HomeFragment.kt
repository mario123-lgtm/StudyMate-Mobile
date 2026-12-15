package com.example.studymate.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import com.example.studymate.DeadlineTerdekatActivity
import com.example.studymate.KalenderTugasActivity
import com.example.studymate.PencarianTugasActivity
import com.example.studymate.ReminderDeadlineActivity
import com.example.studymate.R
import com.example.studymate.TambahTugasActivity
import com.google.android.material.card.MaterialCardView

class HomeFragment : Fragment() {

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

        val btnTambahTugas =
            view.findViewById<Button>(
                R.id.btnTambahTugas
            )

        val btnPengingatDeadline =
            view.findViewById<Button>(
                R.id.btnPengingatDeadline
            )

        val btnKalenderTugas =
            view.findViewById<Button>(
                R.id.btnKalenderTugas
            )

        val btnPencarianTugas =
            view.findViewById<Button>(
                R.id.btnPencarianTugas
            )

        val cardDeadlineTerdekat =
            view.findViewById<MaterialCardView>(
                R.id.cardDeadlineTerdekat
            )

        // TAMBAH TUGAS

        btnTambahTugas.setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    TambahTugasActivity::class.java
                )
            )
        }

        // PENGINGAT DEADLINE

        btnPengingatDeadline.setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    ReminderDeadlineActivity::class.java
                )
            )
        }

        // KALENDER TUGAS

        btnKalenderTugas.setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    KalenderTugasActivity::class.java
                )
            )
        }

        // PENCARIAN TUGAS

        btnPencarianTugas.setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    PencarianTugasActivity::class.java
                )
            )
        }

        // DEADLINE TERDEKAT - BARU

        cardDeadlineTerdekat.setOnClickListener {

            startActivity(
                Intent(
                    requireContext(),
                    DeadlineTerdekatActivity::class.java
                )
            )
        }
    }
}
