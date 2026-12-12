package com.jeyssonperez.fittrackgym.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.jeyssonperez.fittrackgym.FitTrackApp
import com.jeyssonperez.fittrackgym.databinding.ActivityRegistroBinding
import com.jeyssonperez.fittrackgym.domain.model.UiState
import kotlinx.coroutines.launch

class RegistroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroBinding
    private val viewModel: AuthViewModel by viewModels {
        (application as FitTrackApp).viewModelFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.txtVolverLogin.setOnClickListener {
            finish()
        }

        binding.cmdRegistrar.setOnClickListener {
            val nombre = binding.txtNombres.text.toString().trim()
            val correo = binding.txtCorreo.text.toString().trim()
            val clave = binding.txtPassword.text.toString().trim()
            val confirmarClave = binding.txtConfirmarPassword.text.toString().trim()

            if (nombre.isEmpty()) {
                binding.txtNombres.error = "Ingrese su nombre"
                binding.txtNombres.requestFocus()
                return@setOnClickListener
            }
            if (correo.isEmpty()) {
                binding.txtCorreo.error = "Ingrese su correo"
                binding.txtCorreo.requestFocus()
                return@setOnClickListener
            }
            if (clave.length < 6) {
                binding.txtPassword.error = "La contrasena debe tener al menos 6 caracteres"
                binding.txtPassword.requestFocus()
                return@setOnClickListener
            }
            if (confirmarClave.isEmpty()) {
                binding.txtConfirmarPassword.error = "Confirme su contrasena"
                binding.txtConfirmarPassword.requestFocus()
                return@setOnClickListener
            }
            if (clave != confirmarClave) {
                binding.txtConfirmarPassword.error = "Las contrasenas no coinciden"
                binding.txtConfirmarPassword.requestFocus()
                return@setOnClickListener
            }

            viewModel.registrarUsuario(nombre, correo, clave)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.authState.collect { estado ->
                    when (estado) {
                        is UiState.Idle -> {
                            binding.progressRegistro.visibility = View.GONE
                            binding.cmdRegistrar.isEnabled = true
                        }
                        is UiState.Loading -> {
                            binding.progressRegistro.visibility = View.VISIBLE
                            binding.cmdRegistrar.isEnabled = false
                        }
                        is UiState.Success -> {
                            binding.progressRegistro.visibility = View.GONE
                            Toast.makeText(
                                this@RegistroActivity,
                                "Usuario registrado correctamente",
                                Toast.LENGTH_SHORT
                            ).show()
                            finish()
                        }
                        is UiState.Error -> {
                            binding.progressRegistro.visibility = View.GONE
                            binding.cmdRegistrar.isEnabled = true
                            Toast.makeText(this@RegistroActivity, "Error: ${estado.message}", Toast.LENGTH_LONG).show()
                            viewModel.resetState()
                        }
                    }
                }
            }
        }
    }
}
