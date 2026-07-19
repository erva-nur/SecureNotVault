package com.ervanurtemel.securenotvault

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class RegisterPage : AppCompatActivity() {


    private lateinit var txtRegisterPinIndicator: TextView

    private var registerPin = ""



    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_register_page)



        txtRegisterPinIndicator =
            findViewById(R.id.txt_reg_pin_indicator)




        val buttonIds = listOf(

            R.id.reg_btn0,
            R.id.reg_btn1,
            R.id.reg_btn2,
            R.id.reg_btn3,
            R.id.reg_btn4,
            R.id.reg_btn5,
            R.id.reg_btn6,
            R.id.reg_btn7,
            R.id.reg_btn8,
            R.id.reg_btn9
        )



        buttonIds.forEach { id ->

            findViewById<Button>(id)
                .setOnClickListener {

                    numberClicked(
                        (it as Button).text.toString()
                    )
                }
        }



        findViewById<Button>(R.id.reg_btn_delete)
            .setOnClickListener {

                deleteClicked()
            }




        findViewById<Button>(R.id.btn_agree_register)
            .setOnClickListener {

                savePassword()
            }
    }






    private fun numberClicked(number: String) {


        if(registerPin.length < 4) {


            registerPin += number


            updateRegisterPin()
        }
    }







    private fun deleteClicked() {


        if(registerPin.isNotEmpty()) {


            registerPin =
                registerPin.dropLast(1)


            updateRegisterPin()
        }
    }







    private fun updateRegisterPin() {


        val indicatorText =
            StringBuilder()



        for(i in 0 until 4) {


            indicatorText.append(

                if(i < registerPin.length)
                    "● "
                else
                    "_ "
            )
        }



        txtRegisterPinIndicator.text =
            indicatorText.toString().trim()
    }







    private fun savePassword() {


        if(registerPin.length < 4) {


            Toast.makeText(
                this,
                "Please enter a 4-digit PIN!",
                Toast.LENGTH_SHORT
            ).show()


            return
        }




        try {


            val mainKey =
                MasterKey.Builder(this)

                    .setKeyScheme(
                        MasterKey.KeyScheme.AES256_GCM
                    )

                    .build()




            val encryptedPrefs =
                EncryptedSharedPreferences.create(

                    this,

                    "secure_vault_prefs",

                    mainKey,

                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,

                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )




            encryptedPrefs.edit()
                .putString(
                    "user_password",
                    registerPin
                )
                .apply()





            Toast.makeText(

                this,

                "Your vault has been created successfully!",

                Toast.LENGTH_LONG

            ).show()





            val intent =
                Intent(
                    this,
                    Login::class.java
                )



            intent.putExtra(
                "FROM_REGISTER",
                true
            )



            startActivity(intent)


            finish()



        } catch(e: Exception) {


            android.util.Log.e(

                "REG_ERROR",

                "Registration error: ${e.message}"

            )



            Toast.makeText(

                this,

                "Error: ${e.message}",

                Toast.LENGTH_LONG

            ).show()
        }
    }
}