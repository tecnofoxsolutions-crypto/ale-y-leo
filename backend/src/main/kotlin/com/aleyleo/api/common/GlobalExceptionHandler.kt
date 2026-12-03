package com.aleyleo.api.common

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import com.fasterxml.jackson.databind.exc.InvalidFormatException
import org.springframework.http.ResponseEntity
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import org.springframework.web.multipart.MultipartException
import org.springframework.web.multipart.support.MissingServletRequestPartException
import org.springframework.web.servlet.resource.NoResourceFoundException

// Atrapa las excepciones de todos los controllers y responde siempre con un ApiError (sección 6.2).
@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    // 400: un DTO con @Valid no pasó las validaciones (@NotBlank, @Email, @Positive...).
    // Devuelve qué campo falló y por qué.
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validacion(e: MethodArgumentNotValidException): ResponseEntity<ApiError> {
        val campos = e.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "Valor inválido") }
        return responder(HttpStatus.BAD_REQUEST, "VALIDACION", "Hay campos con errores", campos)
    }

    // 400: el JSON viene mal formado o con un tipo incorrecto (por ejemplo, texto en un número).
    // Si se sabe qué campo trae el valor equivocado (por ejemplo "estado": "VOLANDO"), se nombra.
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun jsonInvalido(e: HttpMessageNotReadableException): ResponseEntity<ApiError> {
        val campo = (e.cause as? InvalidFormatException)?.path?.lastOrNull()?.fieldName
        val mensaje = if (campo != null) "El campo '$campo' tiene un valor no válido"
        else "El cuerpo de la petición no es un JSON válido"
        return responder(HttpStatus.BAD_REQUEST, "JSON_INVALIDO", mensaje)
    }

    // 415: se envió otro tipo de contenido (por ejemplo texto plano) donde se espera JSON (BE-20).
    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    fun tipoNoSoportado(e: HttpMediaTypeNotSupportedException): ResponseEntity<ApiError> =
        responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "TIPO_NO_SOPORTADO", "Esta ruta espera el cuerpo en formato JSON")

    // 405: la ruta existe, pero no con ese método (por ejemplo DELETE donde solo hay GET) (BE-20).
    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun metodoNoPermitido(e: HttpRequestMethodNotSupportedException): ResponseEntity<ApiError> =
        responder(HttpStatus.METHOD_NOT_ALLOWED, "METODO_NO_PERMITIDO", "El método ${e.method} no está permitido en esta ruta")

    // 400: falta un parámetro obligatorio de la URL (BE-20).
    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun faltaParametro(e: MissingServletRequestParameterException): ResponseEntity<ApiError> =
        responder(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", "Falta el parámetro '${e.parameterName}'")

    // 400: un parámetro de la URL con un tipo incorrecto (por ejemplo, /api/artesanias/abc).
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun parametroInvalido(e: MethodArgumentTypeMismatchException): ResponseEntity<ApiError> =
        responder(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", "El parámetro '${e.name}' no es válido")

    // 404: la ruta no existe (por ejemplo, una URL mal escrita).
    @ExceptionHandler(NoResourceFoundException::class)
    fun rutaInexistente(e: NoResourceFoundException): ResponseEntity<ApiError> =
        responder(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "La ruta no existe")

    // 400: problemas con la imagen subida (BE-12).
    @ExceptionHandler(ArchivoInvalidoException::class)
    fun archivoInvalido(e: ArchivoInvalidoException): ResponseEntity<ApiError> =
        responder(HttpStatus.BAD_REQUEST, "ARCHIVO_INVALIDO", e.message ?: "Archivo inválido")

    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun archivoMuyGrande(e: MaxUploadSizeExceededException): ResponseEntity<ApiError> =
        responder(HttpStatus.BAD_REQUEST, "ARCHIVO_INVALIDO", "La imagen pesa más de 5 MB")

    // 400: la subida no viene como multipart/form-data (BE-20). MaxUploadSizeExceededException
    // también es una MultipartException, pero Spring usa el handler más específico (el de arriba).
    @ExceptionHandler(MultipartException::class)
    fun noEsMultipart(e: MultipartException): ResponseEntity<ApiError> =
        responder(HttpStatus.BAD_REQUEST, "ARCHIVO_INVALIDO", "La imagen se envía como multipart/form-data en el campo 'archivo'")

    @ExceptionHandler(MissingServletRequestPartException::class)
    fun faltaArchivo(e: MissingServletRequestPartException): ResponseEntity<ApiError> =
        responder(HttpStatus.BAD_REQUEST, "ARCHIVO_INVALIDO", "Falta el archivo (campo '${e.requestPartName}')")

    @ExceptionHandler(NoEncontradoException::class)
    fun noEncontrado(e: NoEncontradoException): ResponseEntity<ApiError> =
        responder(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", e.message ?: "Recurso no encontrado")

    @ExceptionHandler(CredencialesInvalidasException::class)
    fun credencialesInvalidas(e: CredencialesInvalidasException): ResponseEntity<ApiError> =
        responder(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", e.message ?: "Email o contraseña incorrectos")

    @ExceptionHandler(AccesoDenegadoException::class)
    fun accesoDenegado(e: AccesoDenegadoException): ResponseEntity<ApiError> =
        responder(HttpStatus.FORBIDDEN, "ACCESO_DENEGADO", e.message ?: "No tienes acceso a este recurso")

    // 409: email o RUT repetido, transición de estado no permitida, stock insuficiente...
    @ExceptionHandler(ConflictoException::class)
    fun conflicto(e: ConflictoException): ResponseEntity<ApiError> =
        responder(HttpStatus.CONFLICT, e.codigo, e.message ?: "Conflicto con el estado actual")

    // 500: cualquier otro error. Se registra en el log, pero al cliente no se le muestran detalles internos.
    @ExceptionHandler(Exception::class)
    fun inesperado(e: Exception): ResponseEntity<ApiError> {
        log.error("Error no controlado", e)
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO", "Ocurrió un error inesperado")
    }

    private fun responder(
        status: HttpStatus,
        error: String,
        mensaje: String,
        campos: Map<String, String>? = null
    ): ResponseEntity<ApiError> =
        ResponseEntity.status(status).body(ApiError(status.value(), error, mensaje, campos))
}
