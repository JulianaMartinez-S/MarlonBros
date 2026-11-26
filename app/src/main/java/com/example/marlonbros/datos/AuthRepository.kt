package com.example.marlonbros.datos

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val coleccionUsuarios = db.collection("usuarios")
    private val coleccionCodigos = db.collection("codigos_autorizados")

    fun obtenerUidActual(): String? = auth.currentUser?.uid

    fun cerrarSesion() {
        auth.signOut()
    }

    suspend fun registrarCliente(
        nombre: String,
        correo: String,
        contrasena: String
    ): Result<Usuario> {
        return try {
            val resultadoAuth = auth
                .createUserWithEmailAndPassword(correo.trim(), contrasena)
                .await()

            val uid = resultadoAuth.user?.uid
                ?: return Result.failure(Exception("No se pudo obtener el ID del usuario."))

            val nuevoCliente = Usuario(
                uid = uid,
                nombre = nombre.trim(),
                correo = correo.trim(),
                rol = Usuario.ROL_CLIENTE
            )

            coleccionUsuarios.document(uid).set(nuevoCliente).await()
            Result.success(nuevoCliente)
        } catch (e: Exception) {
            Result.failure(Exception(traducirErrorFirebase(e)))
        }
    }

    suspend fun registrarEmpleado(
        nombre: String,
        codigoEmpleado: String,
        correo: String,
        contrasena: String,
        departamento: String
    ): Result<Usuario> {
        return try {
            val codigoLimpio = codigoEmpleado.trim().uppercase()
            val docCodigoRef = coleccionCodigos.document(codigoLimpio)
            val snapshotCodigo = docCodigoRef.get().await()

            if (!snapshotCodigo.exists()) {
                return Result.failure(Exception("El código de empleado '$codigoLimpio' no existe."))
            }

            val disponible = snapshotCodigo.getBoolean("disponible") ?: false
            if (!disponible) {
                return Result.failure(Exception("El código '$codigoLimpio' ya fue utilizado o está inactivo."))
            }

            val resultadoAuth = auth
                .createUserWithEmailAndPassword(correo.trim(), contrasena)
                .await()

            val uid = resultadoAuth.user?.uid
                ?: return Result.failure(Exception("No se pudo obtener el ID del trabajador."))

            val nuevoEmpleado = Usuario(
                uid = uid,
                nombre = nombre.trim(),
                correo = correo.trim(),
                rol = Usuario.ROL_TRABAJADOR,
                codigoEmpleado = codigoLimpio,
                departamento = departamento
            )

            // Guardamos el usuario y marcamos el código como usado en un lote atómico
            val lote = db.batch()
            lote.set(coleccionUsuarios.document(uid), nuevoEmpleado)
            lote.update(
                docCodigoRef,
                mapOf(
                    "disponible" to false,
                    "usadoPorUid" to uid
                )
            )
            lote.commit().await()

            Result.success(nuevoEmpleado)
        } catch (e: Exception) {
            Result.failure(Exception(traducirErrorFirebase(e)))
        }
    }

    suspend fun iniciarSesion(
        correo: String,
        contrasena: String,
        rolEsperado: String? = null
    ): Result<Usuario> {
        return try {
            val resultadoAuth = auth
                .signInWithEmailAndPassword(correo.trim(), contrasena)
                .await()

            val uid = resultadoAuth.user?.uid
                ?: return Result.failure(Exception("No se pudo validar la sesión."))

            val usuario = obtenerPerfilUsuario(uid).getOrThrow()

            if (rolEsperado != null && usuario.rol != rolEsperado) {
                auth.signOut()
                val mensajeRol = if (rolEsperado == Usuario.ROL_TRABAJADOR) {
                    "Esta cuenta pertenece a un Cliente. Inicia sesión en el portal de Clientes."
                } else {
                    "Esta cuenta pertenece a un Trabajador. Inicia sesión en el portal de Empleados."
                }
                return Result.failure(Exception(mensajeRol))
            }

            Result.success(usuario)
        } catch (e: Exception) {
            Result.failure(Exception(traducirErrorFirebase(e)))
        }
    }

    suspend fun obtenerPerfilUsuario(uid: String): Result<Usuario> {
        return try {
            val snapshot = coleccionUsuarios.document(uid).get().await()
            val usuario = snapshot.toObject(Usuario::class.java)
                ?: return Result.failure(Exception("No se encontró el perfil del usuario en la base de datos."))
            Result.success(usuario)
        } catch (e: Exception) {
            Result.failure(Exception(traducirErrorFirebase(e)))
        }
    }

    suspend fun enviarCorreoRecuperacion(correo: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(correo.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(traducirErrorFirebase(e)))
        }
    }

    private fun traducirErrorFirebase(e: Exception): String {
        return when (e) {
            is FirebaseAuthException -> when (e.errorCode) {
                "ERROR_INVALID_EMAIL" -> "El formato del correo electrónico no es válido."
                "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> "Correo o contraseña incorrectos."
                "ERROR_USER_NOT_FOUND" -> "No existe ninguna cuenta registrada con este correo."
                "ERROR_EMAIL_ALREADY_IN_USE" -> "Este correo electrónico ya está registrado."
                "ERROR_WEAK_PASSWORD" -> "La contraseña debe tener al menos 6 caracteres."
                "ERROR_TOO_MANY_REQUESTS" -> "Demasiados intentos fallidos. Intenta de nuevo más tarde."
                else -> e.localizedMessage ?: "Error de autenticación con Firebase."
            }
            else -> e.message ?: "Ocurrió un error inesperado."
        }
    }
}