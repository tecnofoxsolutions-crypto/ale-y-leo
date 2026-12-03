package com.aleyleo.app.view.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aleyleo.app.model.Rol
import com.aleyleo.app.view.componentes.CampoTexto
import com.aleyleo.app.view.componentes.LogoAleYLeo
import com.aleyleo.app.view.componentes.PantallaBase
import com.aleyleo.app.viewmodel.AuthViewModel
import com.aleyleo.app.R
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.height
import com.aleyleo.app.view.componentes.VersionLogo

// P02 Login: email y contraseña. Según el rol entra al Catálogo (cliente) o a Pedidos (admin).
@Composable
fun LoginScreen(
    onEntrarCliente: () -> Unit,
    onEntrarAdmin: () -> Unit,
    onIrARegistro: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val formulario by authViewModel.formulario.collectAsStateWithLifecycle()
    val sesionExpirada by authViewModel.sesionExpirada.collectAsStateWithLifecycle()

    // Para llamar funciones "suspend" (esperan al backend) desde el onClick de un botón.
    val scope = rememberCoroutineScope()

    PantallaBase(titulo = "Iniciar sesión") {

        // Cabecera: la "mesa del taller" (concepto de Emanuel) y el logo horizontal.
        Image(
            painter = painterResource(R.drawable.mesa_horizontal),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(MaterialTheme.shapes.medium)
        )
        LogoAleYLeo(
            version = VersionLogo.HORIZONTAL,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .align(Alignment.CenterHorizontally)
        )
        Text(
            text = "Bienvenida a Ale y Leo",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        CampoTexto(
            valor = formulario.email,
            onCambiar = authViewModel::cambiarEmail,
            etiqueta = "Email",
            error = null,
            tipoTeclado = KeyboardType.Email
        )
        CampoTexto(
            valor = formulario.password,
            onCambiar = authViewModel::cambiarPassword,
            etiqueta = "Contraseña",
            error = null,
            esPassword = true
        )

        // El backend respondió 401 en otra pantalla: el token de 24 horas venció.
        if (sesionExpirada) {
            Text("Tu sesión expiró. Vuelve a iniciar sesión.", color = MaterialTheme.colorScheme.error)
        }

        // Un solo mensaje para todo el formulario: no revela si falló el email o la contraseña.
        formulario.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = {
                scope.launch {
                    when (authViewModel.iniciarSesion()) {
                        Rol.CLIENTE -> onEntrarCliente()
                        Rol.ADMIN -> onEntrarAdmin()
                        null -> Unit // el error ya quedó en el formulario
                    }
                }
            },
            enabled = !formulario.cargando, // evita enviar dos veces mientras espera
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (formulario.cargando) "Ingresando..." else "Ingresar")
        }

        TextButton(onClick = onIrARegistro, modifier = Modifier.fillMaxWidth()) {
            Text("¿No tienes cuenta? Crear cuenta")
        }

        UsuariosDePrueba()
    }
}

// Ayuda para probar la app y grabar el video (usuarios ficticios que crea el DataSeeder del backend).
@Composable
private fun UsuariosDePrueba() {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Usuarios de prueba", style = MaterialTheme.typography.labelLarge)
            Text("Cliente: sofia@correo.cl / Cliente123", style = MaterialTheme.typography.bodySmall)
            Text("Admin: admin@aleyleo.cl / Admin123", style = MaterialTheme.typography.bodySmall)
        }
    }
}
