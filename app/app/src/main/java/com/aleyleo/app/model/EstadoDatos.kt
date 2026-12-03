package com.aleyleo.app.model

// En qué situación están los datos de una pantalla que se cargan desde el backend (AP-15).
// La pantalla muestra: Cargando -> la ruedita; Error -> el mensaje y "Reintentar";
// Listo -> los datos (o el estado vacío si la lista no tiene nada).
sealed class EstadoDatos {
    object Cargando : EstadoDatos()
    object Listo : EstadoDatos()
    data class Error(val mensaje: String) : EstadoDatos()
}

// Convierte la respuesta de un repositorio ("null si salió bien, o el mensaje de error") en un estado.
fun estadoDesde(error: String?): EstadoDatos {
    return if (error == null) EstadoDatos.Listo else EstadoDatos.Error(error)
}
