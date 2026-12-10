
package com.example.studymate

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.data.api.SupabaseApiClient
import com.example.studymate.data.model.TugasModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class DaftarTugasActivity : AppCompatActivity() {

    private lateinit var recyclerTugas: RecyclerView
    private lateinit var taskAdapter: SupabaseTaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_daftar_tugas)

        val toolbar =
            findViewById<Toolbar>(R.id.toolbar)

        setSupportActionBar(toolbar)

        supportActionBar?.apply {

            title = "Daftar Tugas"

            setDisplayHomeAsUpEnabled(true)
        }

        toolbar.setNavigationOnClickListener {

            finish()
        }

        recyclerTugas =
            findViewById(R.id.recyclerTugas)

        recyclerTugas.layoutManager =
            LinearLayoutManager(this)

        taskAdapter =
            SupabaseTaskAdapter(
                mutableListOf()
            ) { task ->

                bukaDetailTugas(task)
            }

        recyclerTugas.adapter = taskAdapter

        val swipeCallback =
            object : ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT or
                        ItemTouchHelper.RIGHT
            ) {

                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean {

                    return false
                }

                override fun onSwiped(
                    viewHolder: RecyclerView.ViewHolder,
                    direction: Int
                ) {

                    val position =
                        viewHolder.bindingAdapterPosition

                    if (
                        position != RecyclerView.NO_POSITION &&
                        position in taskAdapter.tasks.indices
                    ) {

                        val tugas =
                            taskAdapter.tasks[position]

                        hapusTugas(tugas)
                    }
                }
            }

        ItemTouchHelper(
            swipeCallback
        ).attachToRecyclerView(recyclerTugas)
    }
    // READ DATA SUPABASE
    private fun tampilkanTugas() {

        lifecycleScope.launch {

            try {

                val response =
                    SupabaseApiClient
                        .apiService
                        .getTugas(
                            SupabaseApiClient.API_KEY
                        )

                if (response.isSuccessful) {

                    val data =
                        response.body() ?: emptyList()

                    taskAdapter.tasks.clear()

                    taskAdapter.tasks.addAll(data)

                    taskAdapter.notifyDataSetChanged()

                } else {

                    val error =
                        response.errorBody()?.string()
                            ?: "Tidak ada detail error"

                    Toast.makeText(
                        this@DaftarTugasActivity,
                        "Gagal memuat tugas: $error",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Toast.makeText(
                    this@DaftarTugasActivity,
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    // BUKA DETAIL TUGAS
    private fun bukaDetailTugas(
        task: TugasModel
    ) {

        val intent =
            DetailTugasActivity.buatIntent(
                this,
                task
            )

        startActivity(intent)
    }

    // DELETE TUGAS
    private fun hapusTugas(
        tugas: TugasModel
    ) {

        lifecycleScope.launch {

            try {

                val response =
                    SupabaseApiClient
                        .apiService
                        .hapusTugas(
                            SupabaseApiClient.API_KEY,
                            "eq.${tugas.id}"
                        )

                if (response.isSuccessful) {

                    val position =
                        taskAdapter.tasks.indexOfFirst {
                            it.id == tugas.id
                        }

                    if (position >= 0) {

                        taskAdapter.tasks.removeAt(position)

                        taskAdapter.notifyItemRemoved(
                            position
                        )
                    }

                    Snackbar.make(
                        recyclerTugas,
                        "Tugas berhasil dihapus",
                        Snackbar.LENGTH_LONG
                    ).show()

                } else {

                    pulihkanItem(tugas)

                    val error =
                        response.errorBody()?.string()
                            ?: "Tidak ada detail error"

                    Toast.makeText(
                        this@DaftarTugasActivity,
                        "Hapus gagal: $error",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                pulihkanItem(tugas)

                Toast.makeText(
                    this@DaftarTugasActivity,
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    // PULIHKAN ITEM
    private fun pulihkanItem(
        tugas: TugasModel
    ) {

        val position =
            taskAdapter.tasks.indexOfFirst {
                it.id == tugas.id
            }

        if (position >= 0) {

            taskAdapter.notifyItemChanged(position)
        }
    }

    // REFRESH DATA
    override fun onResume() {

        super.onResume()

        if (::taskAdapter.isInitialized) {

            tampilkanTugas()
        }
    }
}
