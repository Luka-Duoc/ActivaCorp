package com.example.activacorp.ui.screen

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.activacorp.data.local.entity.OportunidadEntity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.activacorp.MainActivity
import com.example.activacorp.MainActivity.Companion.MY_CHANNEL_ID
import com.example.activacorp.viewmodel.OportunidadViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OportunidadScreen(
    navController: NavController,
    viewModel: OportunidadViewModel,
    rol: String,
    hasNotificationPermission: Boolean,
    onRequestPermission: ManagedActivityResultLauncher<String, Boolean>
) {


    val estado by viewModel.estado.collectAsState()

    val puedeGestionar = remember(rol) {
        rol.contains("SUPERVISOR", ignoreCase = true) ||
                rol.contains("EJECUTIVO", ignoreCase = true)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color.White,
                ),
                title = {
                    Text(if (estado.oportunidadIdEnEdicion != null) "Editar Oportunidad" else "Nueva Oportunidad")
                }
            )
        },
        floatingActionButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Redireccion cuenta
                FloatingActionButton(
                    onClick = { navController.navigate("cuenta") }
                ) {
                    Icon(Icons.Default.Replay, contentDescription = "Go back")
                }
                // Redireccion crear oportunidad
                if (puedeGestionar) {
                    FloatingActionButton(
                        onClick = { navController.navigate("CreacionOportunidad") }
                    ) {
                        Icon(
                            Icons.Default.CreateNewFolder,
                            contentDescription = "Crear Oportunidad"
                        )
                    }
                }
            }
        }
    ) {
        innerPadding ->
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(innerPadding)) {

            if (estado.oportunidades.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No Hay oportunidades actualmente",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                estado.oportunidades.forEach { item ->

                    val nombreEvento = estado.eventosDisponibles
                        .find { it.id == item.eventoId }?.nombre ?: "Sin evento asignado"


                    val nombreResponsable = estado.usuariosDisponibles
                        .find { it.id == item.responsable }
                        ?.let { it.nombre } ?: "Sin asignar"

                    OportunidadCard(
                        oportunidad = item,
                        nombreEvento = nombreEvento,
                        nombreResponsable = nombreResponsable,
                        onEditar = {
                            viewModel.prepararEdicion(item)
                            navController.navigate("CreacionOportunidad")
                        },
                        onEliminar = {
                            viewModel.eliminar(item)
                        },
                        puedeGestionar = puedeGestionar,
                        permisoNotificacion = hasNotificationPermission,
                        onRequestPermission = onRequestPermission
                    )
                }
            }
        }
    }


}

@Composable
fun OportunidadCard(
    oportunidad: OportunidadEntity,
    nombreEvento: String,
    nombreResponsable: String,
    puedeGestionar: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    permisoNotificacion: Boolean,
    onRequestPermission: ManagedActivityResultLauncher<String, Boolean>
) {

    val context = LocalContext.current

    var permissionGranted by remember {
        mutableStateOf(permisoNotificacion || context.hasNotificationPermission())
    }

    LaunchedEffect(Unit) {
        createChannel(context)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .padding(bottom = 12.dp)
    ) {
        Card(modifier = Modifier.padding(all = 16.dp)) {
            Row(
                modifier = Modifier
                    .padding(all = 20.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = oportunidad.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = oportunidad.tipo.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (puedeGestionar) {
                    IconButton(onClick = onEditar) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar Oportunidad",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onEliminar) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar Oportunidad",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = {
                    if (context.hasNotificationPermission()) {
                        createNotification(context)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        onRequestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }) {
                    Icon(imageVector = Icons.Default.TrackChanges,
                        contentDescription = "Seguir oportunidad",
                        tint = MaterialTheme.colorScheme.primary)
                }
            }

            HorizontalDivider()
            // Evento
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Evento Asociado",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = nombreEvento,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Descripcion y Fuente de deteccion
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Descripción
                Column {
                    Text(
                        text = "Descripción",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = oportunidad.descripcion.ifBlank { "Sin descripción" },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Fuente de detección
                Column {
                    Text(
                        text = "Fuente de detección",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = oportunidad.fuente.ifBlank { "No especificada" },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Fecha de detección y Responsable
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Fecha detección",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = oportunidad.fechaDeteccion,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Responsable",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = nombreResponsable,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Prioridad y Potencial Comercial
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Prioridad",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = oportunidad.prioridad.toString(),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Potencial Comercial",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = oportunidad.potencial.toString(),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

fun Context.hasNotificationPermission(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

fun createChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            MY_CHANNEL_ID,
            "mySuperChannel",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Canal de prueba" }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}

@SuppressLint("MissingPermission")
fun createNotification(context: Context) {
    if (!context.hasNotificationPermission()) return

    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    val pendingIntent = PendingIntent.getActivity(
        context, 0, intent, PendingIntent.FLAG_IMMUTABLE
    )

    val builder = NotificationCompat.Builder(context, MY_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.sym_call_outgoing)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setContentTitle("ActivaCorp dice que")
        .setContentText("Listo, notificacion!!")
        .setStyle(NotificationCompat.BigTextStyle().bigText("El nacho es wekoo"))
        .addAction(android.R.drawable.ic_menu_view, "Ver oportunidad", null)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

    NotificationManagerCompat.from(context).notify(1, builder.build())
}
