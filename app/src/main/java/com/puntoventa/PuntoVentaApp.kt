package com.puntoventa

import android.app.Application
import com.puntoventa.data.local.PuntoVentaDatabase
import com.puntoventa.data.remote.FirebaseService
import com.puntoventa.data.repository.PosRepository

class PuntoVentaApp : Application() {
    val database by lazy { PuntoVentaDatabase.getInstance(this) }
    val firebase by lazy { FirebaseService() }
    val repository by lazy {
        PosRepository(database.posDao(), firebase)
    }
}
