package com.jeyssonperez.fittrackgym.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.jeyssonperez.fittrackgym.FitTrackApp
import com.jeyssonperez.fittrackgym.databinding.ActivityLoginBinding
import com.jeyssonperez.fittrackgym.domain.model.UiState
import com.jeyssonperez.fittrackgym.ui.main.MainActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels {
        (application as FitTrackApp).viewModelFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mantiene la sesion iniciada si el usuario ya esta autenticado en Firebase
        if (viewModel.haySesionActiva()) {
            irAMainActivity()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarEventos()
        observarEstado()
    }

    private fun configurarEventos() {
        binding.cmdIngresar.setOnClickListener {
            val correo = binding.txtCorreo.text.toString().trim()
            val clave = binding.txtPassword.text.toString().trim()

            if (correo.isEmpty()) {
                binding.txtCorreo.error = "Ingrese su correo"
                binding.txtCorreo.requestFocus()
                return@setOnClickListener
            }
            if (clave.isEmpty()) {
                binding.txtPassword.error = "Ingrese su contrasena"
                binding.txtPassword.requestFocus()
                return@setOnClickListener
            }
            viewModel.iniciarSesion(correo, clave)
        }

        binding.txtRegistrarte.setOnClickListener {
            val ventana = Intent(this, RegistroActivity::class.java)
            startActivity(ventana)
        }
    }

    private fun observarEstado() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.authState.collect { estado ->
                    when (estado) {
                        is UiState.Idle -> {
                            binding.progressLogin.visibility = View.GONE
                            binding.cmdIngresar.isEnabled = true
                        }
                        is UiState.Loading -> {
                            binding.progressLogin.visibility = View.VISIBLE
                            binding.cmdIngresar.isEnabled = false
                        }
                        is UiState.Success -> {
                            binding.progressLogin.visibility = View.GONE
                            Toast.makeText(this@LoginActivity, "Bienvenido ${estado.data.nombre}", Toast.LENGTH_SHORT).show()
                            irAMainActivity()
                        }
                        is UiState.Error -> {
                            binding.progressLogin.visibility = View.GONE
                            binding.cmdIngresar.isEnabled = true
                            Toast.makeText(this@LoginActivity, estado.message, Toast.LENGTH_LONG).show()
                            viewModel.resetState()
                        }
                    }
                }
            }
        }
    }

    private fun irAMainActivity() {
        val ventana = Intent(this, MainActivity::class.java)
        startActivity(ventana)
        finish()
    }
}
