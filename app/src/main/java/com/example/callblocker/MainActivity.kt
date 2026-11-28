package com.example.callblocker

import android.app.role.RoleManager
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnRole: MaterialButton
    private lateinit var tvLog: TextView
    private lateinit var etLength: TextInputEditText
    private lateinit var etWhitelist: TextInputEditText

    private val roleLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { refresh() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        btnRole = findViewById(R.id.btnRole)
        tvLog = findViewById(R.id.tvLog)
        etLength = findViewById(R.id.etLength)
        etWhitelist = findViewById(R.id.etWhitelist)
        val swEnabled = findViewById<MaterialSwitch>(R.id.swEnabled)
        val swNormalize = findViewById<MaterialSwitch>(R.id.swNormalize)

        swEnabled.isChecked = Prefs.enabled(this)
        swNormalize.isChecked = Prefs.normalize(this)
        etLength.setText(Prefs.length(this).toString())
        etWhitelist.setText(Prefs.whitelistText(this))

        swEnabled.setOnCheckedChangeListener { _, v -> Prefs.setEnabled(this, v) }
        swNormalize.setOnCheckedChangeListener { _, v -> Prefs.setNormalize(this, v) }

        btnRole.setOnClickListener {
            val rm = getSystemService(RoleManager::class.java)
            if (rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
                !rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
            ) {
                roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
            }
        }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
            val len = etLength.text?.toString()?.toIntOrNull()
            if (len == null || len !in 3..20) {
                etLength.error = "Nhập số từ 3 đến 20"
                return@setOnClickListener
            }
            Prefs.setLength(this, len)
            Prefs.setWhitelistText(this, etWhitelist.text?.toString().orEmpty())
            Toast.makeText(this, "Đã lưu", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnClearLog).setOnClickListener {
            Prefs.clearLog(this)
            refresh()
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val held = getSystemService(RoleManager::class.java)
            .isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        tvStatus.text = if (held) "Trạng thái: đã cấp quyền, ứng dụng đang hoạt động."
        else "Trạng thái: chưa cấp quyền. Nhấn nút bên dưới và chọn ứng dụng này."
        btnRole.isEnabled = !held
        val log = Prefs.log(this)
        tvLog.text = if (log.isEmpty()) "Chưa chặn cuộc gọi nào." else log.joinToString("\n")
    }
}
