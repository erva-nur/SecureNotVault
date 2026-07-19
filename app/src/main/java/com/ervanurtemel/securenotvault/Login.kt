package com.ervanurtemel.securenotvault

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class Login : AppCompatActivity() {

    private lateinit var txtPinIndicator: TextView
    private var inputPin = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        txtPinIndicator = findViewById(R.id.txt_pin_indicator)

        val buttonIds = listOf(
            R.id.btn0,
            R.id.btn1,
            R.id.btn2,
            R.id.btn3,
            R.id.btn4,
            R.id.btn5,
            R.id.btn6,
            R.id.btn7,
            R.id.btn8,
            R.id.btn9
        )

        buttonIds.forEach { id ->
            findViewById<Button>(id)
                .setOnClickListener {
                    onNumberClicked((it as Button).text.toString())
                }
        }

        findViewById<Button>(R.id.btn_delete)
            .setOnClickListener {
                onDeleteClicked()
            }

        val fromRegister =
            intent.getBooleanExtra("FROM_REGISTER", false)

        val sessionTimeout =
            intent.getBooleanExtra("SESSION_TIMEOUT", false)

        if (!fromRegister && !sessionTimeout) {

            val prefs = getSecurePreferences()
            val savedPassword = prefs.getString("user_password", "")

            if (!savedPassword.isNullOrEmpty()) {
                checkAndShowBiometricPrompt()
            }
        }
    }


    private fun getSecurePreferences(): EncryptedSharedPreferences {

        val mainKey = MasterKey.Builder(this)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()


        return EncryptedSharedPreferences.create(
            this,
            "secure_vault_prefs",
            mainKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences
    }


    private fun verifyPin() {

        try {

            val prefs = getSecurePreferences()

            val savedPassword =
                prefs.getString("user_password", "")


            Log.d(
                "LOGIN_DEBUG",
                "Entered: '$inputPin' | Saved: '$savedPassword'"
            )


            if (savedPassword.isNullOrEmpty()) {

                Toast.makeText(
                    this,
                    "No registered account found, please register first.",
                    Toast.LENGTH_SHORT
                ).show()


                val intent =
                    Intent(this, RegisterPage::class.java)

                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                finish()


            } else if (savedPassword == inputPin) {


                startActivity(
                    Intent(this, Notes::class.java)
                )

                finish()


            } else {


                Toast.makeText(
                    this,
                    "Incorrect password!",
                    Toast.LENGTH_SHORT
                ).show()


                inputPin = ""

                updatePinIndicator()
            }


        } catch (e: Exception) {

            Log.e(
                "LOGIN_ERROR",
                "Security error: ${e.message}"
            )
        }
    }


    private fun onNumberClicked(number: String) {

        if (inputPin.length < 4) {

            inputPin += number

            updatePinIndicator()

            if (inputPin.length == 4) {
                verifyPin()
            }
        }
    }


    private fun onDeleteClicked() {

        if (inputPin.isNotEmpty()) {

            inputPin =
                inputPin.dropLast(1)

            updatePinIndicator()
        }
    }


    private fun updatePinIndicator() {

        txtPinIndicator.text =
            "● ".repeat(inputPin.length) +
                    "_ ".repeat(4 - inputPin.length)
    }


    fun forgotPassword(view: View) {

        val builder =
            androidx.appcompat.app.AlertDialog.Builder(this)


        builder.setTitle("Reset Vault")


        builder.setMessage(
            "Resetting your password will permanently delete all notes in your vault for security reasons. Do you want to continue?"
        )


        builder.setPositiveButton("Yes") { _, _ ->

            val intent =
                Intent(this, RegisterPage::class.java)

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)

            finish()
        }


        builder.setNegativeButton(
            "Cancel",
            null
        )


        builder.setCancelable(false)

        builder.create().show()
    }


    private fun checkAndShowBiometricPrompt() {

        try {

            val biometricManager =
                androidx.biometric.BiometricManager.from(this)


            if (
                biometricManager.canAuthenticate(
                    androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
                )
                ==
                androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS
            ) {

                showBiometricPrompt()
            }


        } catch (e: Exception) {

            Log.e(
                "BIO_ERROR",
                e.message.toString()
            )
        }
    }

    private fun showBiometricPrompt() {

        val executor =
            androidx.core.content.ContextCompat.getMainExecutor(this)

        val biometricPrompt =
            androidx.biometric.BiometricPrompt(
                this,
                executor,
                object :
                    androidx.biometric.BiometricPrompt.AuthenticationCallback() {

                    override fun onAuthenticationSucceeded(
                        result: androidx.biometric.BiometricPrompt.AuthenticationResult
                    ) {
                        super.onAuthenticationSucceeded(result)

                        val prefs = getSecurePreferences()
                        val savedPassword =
                            prefs.getString("user_password", "")

                        if (savedPassword.isNullOrEmpty()) {

                            Toast.makeText(
                                this@Login,
                                "No registered account found, please register first.",
                                Toast.LENGTH_SHORT
                            ).show()

                            startActivity(
                                Intent(
                                    this@Login,
                                    RegisterPage::class.java
                                )
                            )

                            finish()
                            return
                        }

                        startActivity(
                            Intent(
                                this@Login,
                                Notes::class.java
                            )
                        )

                        finish()
                    }
                }
            )

        val promptInfo =
            androidx.biometric.BiometricPrompt.PromptInfo.Builder()
                .setTitle("Vault Login")
                .setSubtitle("Scan your fingerprint")
                .setNegativeButtonText("Cancel")
                .build()

        biometricPrompt.authenticate(promptInfo)
    }
}


