
package com.example.studymate.data.api

import com.example.studymate.data.model.ReminderDeadlineModel
import com.example.studymate.data.model.ReminderDeadlineRequest
import com.example.studymate.data.model.TugasModel
import com.example.studymate.data.model.TugasRequest
import com.example.studymate.data.model.UserModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    // Mendaftarkan pengguna baru
    @Headers(
        "Content-Type: application/json",
        "Prefer: return=minimal"
    )
    @POST("rest/v1/users")
    suspend fun registerUser(
        @Header("apikey") apiKey: String,
        @Body user: UserModel
    ): Response<Unit>

    // Menambahkan tugas baru
    @Headers(
        "Content-Type: application/json",
        "Prefer: return=minimal"
    )
    @POST("rest/v1/tugas")
    suspend fun tambahTugas(
        @Header("apikey") apiKey: String,
        @Body tugas: TugasRequest
    ): Response<Unit>

    // Mengambil seluruh data tugas
    @GET("rest/v1/tugas")
    suspend fun getTugas(
        @Header("apikey") apiKey: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<TugasModel>>

    // Mengambil detail berdasarkan ID tugas
    @GET("rest/v1/tugas")
    suspend fun getTugasById(
        @Header("apikey") apiKey: String,
        @Query("id") id: String,
        @Query("select") select: String = "*"
    ): Response<List<TugasModel>>

    // Memperbarui informasi tugas
    @Headers(
        "Content-Type: application/json",
        "Prefer: return=minimal"
    )
    @PATCH("rest/v1/tugas")
    suspend fun updateTugas(
        @Header("apikey") apiKey: String,
        @Query("id") id: String,
        @Body tugas: TugasRequest
    ): Response<Unit>

    // Memperbarui status penyelesaian tugas
    @Headers(
        "Content-Type: application/json",
        "Prefer: return=representation"
    )
    @PATCH("rest/v1/tugas")
    suspend fun updateStatusTugas(
        @Header("apikey") apiKey: String,
        @Query("id") id: String,
        @Body status: Map<String, String>
    ): Response<List<TugasModel>>

    // Menghapus tugas
    @DELETE("rest/v1/tugas")
    suspend fun hapusTugas(
        @Header("apikey") apiKey: String,
        @Query("id") id: String
    ): Response<Unit>

    // Menambahkan pengingat deadline
    @Headers(
        "Content-Type: application/json",
        "Prefer: return=minimal"
    )
    @POST("rest/v1/reminder_deadline")
    suspend fun tambahReminder(
        @Header("apikey") apiKey: String,
        @Body reminder: ReminderDeadlineRequest
    ): Response<Unit>

    // Mengambil seluruh data pengingat
    @GET("rest/v1/reminder_deadline")
    suspend fun getReminder(
        @Header("apikey") apiKey: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<ReminderDeadlineModel>>

    // Memperbarui pengingat deadline
    @Headers(
        "Content-Type: application/json",
        "Prefer: return=minimal"
    )
    @PATCH("rest/v1/reminder_deadline")
    suspend fun updateReminder(
        @Header("apikey") apiKey: String,
        @Query("id") id: String,
        @Body reminder: ReminderDeadlineRequest
    ): Response<Unit>

    // Menghapus pengingat deadline
    @DELETE("rest/v1/reminder_deadline")
    suspend fun hapusReminder(
        @Header("apikey") apiKey: String,
        @Query("id") id: String
    ): Response<Unit>
}
