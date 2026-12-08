package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

private const val CANAL = "estatus_reportes"

private fun tienePermiso(context: Context): Boolean =
    Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

private fun crearCanal(context: Context) {
    if (Build.VERSION.SDK_INT >= 26) {
        val canal = NotificationChannel(CANAL, "Estatus de reportes", NotificationManager.IMPORTANCE_DEFAULT)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }
}

@SuppressLint("MissingPermission") // se comprueba antes con tienePermiso()
@Composable
actual fun rememberNotificador(): Notificador {
    val contexto = LocalContext.current
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    return remember(contexto) {
        // El contexto de aplicación no se invalida si la actividad se recrea
        val app = contexto.applicationContext
        crearCanal(app)
        Notificador(
            mostrar = { id, titulo, texto ->
                if (tienePermiso(app)) {
                    val abrirApp = PendingIntent.getActivity(
                        app, 0,
                        app.packageManager.getLaunchIntentForPackage(app.packageName),
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                    val notificacion = NotificationCompat.Builder(app, CANAL)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle(titulo)
                        .setContentText(texto)
                        .setContentIntent(abrirApp)
                        .setAutoCancel(true)
                        .build()
                    NotificationManagerCompat.from(app).notify(id, notificacion)
                }
            },
            pedirPermiso = {
                if (!tienePermiso(contexto)) permiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        )
    }
}