package com.example.studymate

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class TentangAplikasiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_tentang_aplikasi)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.tentangRoot)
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

        val tvVersi =
            findViewById<TextView>(R.id.tvVersiAplikasi)

        val packageInfo =
            packageManager.getPackageInfo(packageName, 0)

        tvVersi.text =
            "Versi ${packageInfo.versionName.orEmpty()}"

        findViewById<Button>(
            R.id.btnKembaliTentang
        ).setOnClickListener {

            finish()
        }
    }
}
