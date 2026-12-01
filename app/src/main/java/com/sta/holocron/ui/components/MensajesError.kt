package com.sta.holocron.ui.components

import java.io.IOException
import retrofit2.HttpException

fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException -> when (code()) {
        404 -> "No encontramos ese registro en el Holocrón."
        in 500..599 -> "El servidor tuvo un problema. Inténtalo más tarde."
        else -> "No pudimos completar la solicitud (${code()})."
    }
    else -> "Ocurrió un error inesperado. Inténtalo de nuevo."
}
