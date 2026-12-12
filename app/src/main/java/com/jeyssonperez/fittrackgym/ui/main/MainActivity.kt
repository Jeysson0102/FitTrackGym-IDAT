package com.jeyssonperez.fittrackgym.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jeyssonperez.fittrackgym.FitTrackApp
import com.jeyssonperez.fittrackgym.R
import com.jeyssonperez.fittrackgym.databinding.ActivityMainBinding
import com.jeyssonperez.fittrackgym.ui.auth.LoginActivity
import com.jeyssonperez.fittrackgym.ui.contacto.ContactosFragment
import com.jeyssonperez.fittrackgym.ui.ejercicios.EjerciciosFragment
import com.jeyssonperez.fittrackgym.ui.entrenamientos.EntrenamientosFragment
import com.jeyssonperez.fittrackgym.ui.home.HomeFragment
import com.jeyssonperez.fittrackgym.ui.progreso.ProgresoFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val app by lazy { application as FitTrackApp }
    private var enInicio = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (app.container.authRepository.getUsuarioActual() == null) {
            redirigirALogin()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.nav_open,
            R.string.nav_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        cargarHeaderUsuario()
        configurarNavegacion()
        observarConectividad()

        if (savedInstanceState == null) {
            reemplazarFragmento(HomeFragment(), "Inicio", esInicio = true)
            binding.navigationView.setCheckedItem(R.id.nav_home)
        }

        // Boton Atras: cierra menu -> vuelve a Inicio -> pregunta si salir o cerrar sesion
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    binding.drawerLayout.isDrawerOpen(GravityCompat.START) -> {
                        binding.drawerLayout.closeDrawer(GravityCompat.START)
                    }
                    !enInicio -> {
                        reemplazarFragmento(HomeFragment(), "Inicio", esInicio = true)
                        binding.navigationView.setCheckedItem(R.id.nav_home)
                    }
                    else -> {
                        mostrarDialogoSalida()
                    }
                }
            }
        })
    }

    private fun cargarHeaderUsuario() {
        val header = binding.navigationView.getHeaderView(0)
        val txtNombre = header.findViewById<TextView>(R.id.txtHeaderNombre)
        val txtCorreo = header.findViewById<TextView>(R.id.txtHeaderCorreo)

        lifecycleScope.launch {
            val perfil = app.container.authRepository.obtenerPerfilCompleto()
            txtNombre.text = perfil?.nombre ?: "Entrenador FitTrack"
            txtCorreo.text = perfil?.correo ?: ""
        }
    }

    private fun configurarNavegacion() {
        binding.navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> reemplazarFragmento(HomeFragment(), "Inicio", esInicio = true)
                R.id.nav_entrenamientos -> reemplazarFragmento(EntrenamientosFragment(), "Entrenamientos")
                R.id.nav_ejercicios -> reemplazarFragmento(EjerciciosFragment(), "Catalogo de Ejercicios")
                R.id.nav_progreso -> reemplazarFragmento(ProgresoFragment(), "Progreso Fisico")
                R.id.nav_contactos -> reemplazarFragmento(ContactosFragment(), "Sedes y Contacto")
                R.id.nav_logout -> confirmarCerrarSesion()
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    fun navegarAEntrenamientos() {
        reemplazarFragmento(EntrenamientosFragment(), "Entrenamientos")
        binding.navigationView.setCheckedItem(R.id.nav_entrenamientos)
    }

    private fun reemplazarFragmento(fragment: Fragment, titulo: String, esInicio: Boolean = false) {
        enInicio = esInicio
        supportActionBar?.title = titulo
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun observarConectividad() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                app.container.networkMonitor.isOnline.collect { online ->
                    if (online) {
                        binding.txtEstadoConexion.setText(R.string.estado_online)
                        binding.txtEstadoConexion.setBackgroundColor(
                            ContextCompat.getColor(this@MainActivity, R.color.success)
                        )
                        app.container.syncScheduler.programarSincronizacionInmediata()
                    } else {
                        binding.txtEstadoConexion.setText(R.string.estado_offline)
                        binding.txtEstadoConexion.setBackgroundColor(
                            ContextCompat.getColor(this@MainActivity, R.color.warning)
                        )
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_sync -> {
                ejecutarSincronizacionManual()
                true
            }
            R.id.action_logout -> {
                confirmarCerrarSesion()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun ejecutarSincronizacionManual() {
        val user = app.container.authRepository.getUsuarioActual() ?: return
        lifecycleScope.launch {
            Toast.makeText(this@MainActivity, "Actualizando datos...", Toast.LENGTH_SHORT).show()
            app.container.entrenamientoRepository.sincronizarConNube(user.uid)
                .onSuccess { cantidad ->
                    Toast.makeText(
                        this@MainActivity,
                        "Datos actualizados ($cantidad cambios)",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .onFailure {
                    Toast.makeText(this@MainActivity, "Sin conexion en este momento", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun mostrarDialogoSalida() {
        MaterialAlertDialogBuilder(this)
            .setTitle("FitTrack Gym")
            .setMessage("Que deseas hacer?")
            .setNegativeButton("Cancelar", null)
            .setNeutralButton("Cerrar sesion") { _, _ ->
                app.container.authRepository.cerrarSesion()
                redirigirALogin()
            }
            .setPositiveButton("Salir") { _, _ ->
                finish()
            }
            .show()
    }

    private fun confirmarCerrarSesion() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Cerrar sesion")
            .setMessage("Deseas salir de tu cuenta actual?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Cerrar sesion") { _, _ ->
                app.container.authRepository.cerrarSesion()
                redirigirALogin()
            }
            .show()
    }

    private fun redirigirALogin() {
        val ventana = Intent(this, LoginActivity::class.java)
        startActivity(ventana)
        finish()
    }
}