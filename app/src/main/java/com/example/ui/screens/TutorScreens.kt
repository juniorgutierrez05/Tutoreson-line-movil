package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.TutoresViewModel
import com.example.data.TutorsDatabase
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.*

@Composable
fun TutorMainLayout(
    viewModel: TutoresViewModel,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Inicio, 1: Calendario, 2: Sesiones, 3: Ingresos, 4: Perfil

    val currentUser = viewModel.currentUser.collectAsState().value
    val tutorName = currentUser?.name ?: "Tutor"
    val isApproved = currentUser?.isApproved == true

    Scaffold(
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    enabled = isApproved,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Calendario") },
                    label = { Text("Calendario", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    enabled = isApproved,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.VideoCall, contentDescription = "Sesiones") },
                    label = { Text("Sesiones", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    enabled = isApproved,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Payments, contentDescription = "Ingresos") },
                    label = { Text("Ingresos", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil", fontSize = 10.sp) }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isApproved) {
                // If not approved, force screen explaining pending state
                TutorPendingApprovalScreen(name = tutorName, onLogout = onLogout)
            } else {
                when (selectedTab) {
                    0 -> TutorDashboardScreen(viewModel = viewModel, name = tutorName, onLogout = onLogout, onNavigateToSessions = { selectedTab = 2 })
                    1 -> TutorCalendarScreen(viewModel = viewModel)
                    2 -> TutorSessionsScreen(viewModel = viewModel)
                    3 -> TutorEarningsScreen(viewModel = viewModel)
                    4 -> TutorProfileEditScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun TutorPendingApprovalScreen(
    name: String,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.PendingActions,
            contentDescription = null,
            tint = PendingOrange,
            modifier = Modifier.size(80.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Perfil en Verificación",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "¡Hola $name! Tu registro como tutor de TutoresOn-Line ha sido recibido exitosamente.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Un administrador está revisando tus diplomas y certificados de soporte. Una vez verificado, habilitaremos tu calendario y panel para que comiences a dictar asesorías.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.width(200.dp)
        ) {
            Icon(Icons.Default.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cerrar Sesión")
        }
    }
}

@Composable
fun TutorDashboardScreen(
    viewModel: TutoresViewModel,
    name: String,
    onLogout: () -> Unit,
    onNavigateToSessions: () -> Unit
) {
    val tutor = viewModel.currentUser.collectAsState().value ?: return
    val sessions = viewModel.sessions.collectAsState()
    val isDark = viewModel.isDarkMode.collectAsState()

    val mySessions = sessions.value.filter { it.tutorId == tutor.id }
    
    // Stats calculations
    val todayDate = "2026-05-26" // Simulated today's calendar date matching context
    val sessionsToday = mySessions.filter { it.date == todayDate && (it.status == SessionStatus.CONFIRMADA || it.status == SessionStatus.EN_CURSO) }
    val completedSessionsThisMonth = mySessions.filter { it.status == SessionStatus.COMPLETADA }
    val incomeThisMonth = completedSessionsThisMonth.sumOf { it.price } // earnings before commission

    val pendingRequests = mySessions.filter { it.status == SessionStatus.PENDIENTE }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Toolbar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "TutoresOn-Line • Tutor",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "¡Hola, Prof. $name! 📚",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row {
                    IconButton(onClick = { viewModel.toggleDarkMode() }) {
                        Icon(
                            imageVector = if (isDark.value) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Tema"
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Salir")
                    }
                }
            }
        }

        // On-Demand Availability Switch Banner
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (tutor.isAvailableNow) SuccessGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant
                ),
                border = BorderStroke(1.dp, if (tutor.isAvailableNow) SuccessGreen else Color.LightGray),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                (if (tutor.isAvailableNow) SuccessGreen else Color.Gray).copy(alpha = 0.12f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (tutor.isAvailableNow) Icons.Default.CheckCircle else Icons.Default.OfflineBolt,
                            contentDescription = null,
                            tint = if (tutor.isAvailableNow) SuccessGreen else Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (tutor.isAvailableNow) "Disponible Ahora (Bajo Demanda)" else "Desconectado (Bajo Demanda)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (tutor.isAvailableNow) SuccessGreen else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Al activarte, podrás recibir tutorías inmediatas de alumnos buscando ayuda de afán.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Switch(
                        checked = tutor.isAvailableNow,
                        onCheckedChange = { viewModel.toggleAvailability(it) }
                    )
                }
            }
        }

        // Mini KPI cards row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Today count
                Card(
                    modifier = Modifier.weight(1f).shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Clases Hoy", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(sessionsToday.size.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Month earnings
                Card(
                    modifier = Modifier.weight(1.2f).shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Ingresos Brutos", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$${incomeThisMonth} COP", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SuccessGreen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Section header for pending requests
        item {
            Text(
                text = "Solicitudes Pendientes (${pendingRequests.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (pendingRequests.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.5.dp, Color.LightGray)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp).fillMaxWidth()
                    ) {
                        Icon(Icons.Default.BookmarkBorder, contentDescription = null, size = 32.dp, tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No tienes solicitudes de reserva hoy", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            items(pendingRequests) { request ->
                PendingRequestTutorCard(request = request, viewModel = viewModel)
            }
        }

        // Today's active scheduled slots list
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Agenda de Hoy (${sessionsToday.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateToSessions) {
                    Text("Ver todas", fontSize = 12.sp)
                }
            }
        }

        if (sessionsToday.isEmpty()) {
            item {
                Text("No hay clases agendadas para hoy martes.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            items(sessionsToday) { session ->
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.subject, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Estudiante: ${session.studentName}", fontSize = 11.sp, color = Color.Gray)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(session.timeSlot, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("$${session.price} COP", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PendingRequestTutorCard(
    request: TutoringSession,
    viewModel: TutoresViewModel
) {
    // Check remaining timer on tutor's reaction. Math limit: 2 hours (7200000ms)
    val elapsed = System.currentTimeMillis() - request.createdAt
    val remainingMs = 7200000L - elapsed
    val minutesLeft = if (remainingMs > 0) (remainingMs / 60000L) else 0L

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(request.subject, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Estudiante: ${request.studentName}", fontSize = 12.sp, color = Color.Gray)
                }

                // Countdown graphic timer
                Surface(
                    color = ErrorRed.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (minutesLeft > 0) "Expira: ${minutesLeft}m" else "Expirado",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ErrorRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Fecha y Hora", fontSize = 10.sp, color = Color.Gray)
                    Text("${request.date.replace("2026-05-", "Mayo ")} | ${request.timeSlot}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Ingreso bruto", fontSize = 10.sp, color = Color.Gray)
                    Text("$${request.price} COP", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Accept/Reject buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.acceptPendingRequest(request.id, false) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Rechazar")
                }

                Button(
                    onClick = { viewModel.acceptPendingRequest(request.id, true) },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Aceptar")
                }
            }
        }
    }
}

@Composable
fun TutorCalendarScreen(
    viewModel: TutoresViewModel
) {
    var selectedDayIndex by remember { mutableStateOf(26) } // Defaults to 26th (matching mock date Tuesday May 26th)
    var repeatWeekly by remember { mutableStateOf(false) }

    // Slots array for availability
    val hourSlots = remember {
        mutableStateListOf(
            "09:00 - 10:00" to true,
            "11:00 - 12:00" to true,
            "14:00 - 15:00" to false,
            "16:00 - 17:00" to true
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Mi Disponibilidad Horaria",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Configura los bloques horarios en los que estudiantes pueden agendarte tutorías.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Mayo de 2026",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Simple calendar month grid (e.g. days 24 to 30)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (24..30).forEach { day ->
                        val isSelected = selectedDayIndex == day
                        val dayOfWeekLabel = when (day) {
                            24 -> "Dom"
                            25 -> "Lun"
                            26 -> "Mar"
                            27 -> "Mié"
                            28 -> "Jue"
                            29 -> "Vie"
                            else -> "Sáb"
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                        )
                                .clickable { selectedDayIndex = day }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(dayOfWeekLabel, fontSize = 10.sp, color = if (isSelected) Color.White else Color.Gray)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(day.toString(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Bloques Disponibles para el día Mayo $selectedDayIndex",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text("Toca un bloque para activar/desactivar tu disponibilidad:", fontSize = 11.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(8.dp))

        // Slots selections list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(hourSlots.size) { index ->
                val (slot, isChecked) = hourSlots[index]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            hourSlots[index] = slot to !isChecked
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChecked) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule, 
                                contentDescription = null,
                                tint = if (isChecked) MaterialTheme.colorScheme.primary else Color.Gray
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(slot, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = {
                                hourSlots[index] = slot to it
                            }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = repeatWeekly,
                        onCheckedChange = { repeatWeekly = it }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Repetir esta agenda semanalmente de manera automática", fontSize = 12.sp)
                }
            }
        }

        Button(
            onClick = {
                viewModel.editAvailabilityCalendar("2026-05-$selectedDayIndex", hourSlots.filter { it.second }.map { it.first })
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guardar Cambios de Disponibilidad", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TutorSessionsScreen(
    viewModel: TutoresViewModel
) {
    val sessions = viewModel.sessions.collectAsState()
    val tutor = viewModel.currentUser.collectAsState().value ?: return
    val list = sessions.value.filter { it.tutorId == tutor.id }

    val upcoming = list.filter { it.status == SessionStatus.CONFIRMADA || it.status == SessionStatus.PENDIENTE || it.status == SessionStatus.ESPERA_PAGO }
    val active = list.filter { it.status == SessionStatus.EN_CURSO }
    val history = list.filter { it.status == SessionStatus.COMPLETADA || it.status == SessionStatus.CANCELADA || it.status == SessionStatus.REEMBOLSADA }

    var selectedTabState by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Control de Sesiones",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Inicia conferencias virtuales cargando el enlace interactivo de Google Meet.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        TabRow(
            selectedTabIndex = selectedTabState,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(selected = selectedTabState == 0, onClick = { selectedTabState = 0 }) {
                Text("Próximas", modifier = Modifier.padding(12.dp), fontSize = 13.sp)
            }
            Tab(selected = selectedTabState == 1, onClick = { selectedTabState = 1 }) {
                Text("En Curso", modifier = Modifier.padding(12.dp), fontSize = 13.sp)
            }
            Tab(selected = selectedTabState == 2, onClick = { selectedTabState = 2 }) {
                Text("Historial", modifier = Modifier.padding(12.dp), fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val currentList = when (selectedTabState) {
            0 -> upcoming
            1 -> active
            else -> history
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(currentList) { session ->
                TutorSessionRowCard(session = session, viewModel = viewModel)
            }

            if (currentList.isEmpty()) {
                item {
                    Text("No hay tutorías de esta categoría.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
fun TutorSessionRowCard(
    session: TutoringSession,
    viewModel: TutoresViewModel
) {
    val displayDate = session.date.replace("2026-05-", "Mayo ")

    Card(
        modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(session.subject, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Estudiante: ${session.studentName}", fontSize = 11.sp, color = Color.Gray)
                }

                Surface(
                    color = Color.LightGray.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        session.status.name, 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 10.sp, 
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Fecha: $displayDate", fontSize = 11.sp, color = Color.Gray)
                Text("Horario: ${session.timeSlot}", fontSize = 11.sp, color = Color.Gray)
            }

            if (session.status == SessionStatus.CONFIRMADA) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.startVideoSession(session.id) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.VideoCall, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Iniciar Videoconferencia (Meet)")
                }
            } else if (session.status == SessionStatus.EN_CURSO) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { viewModel.triggerToast("Abriendo enlace virtual: ${session.meetUrl}") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Ver Enlace", fontSize = 11.sp)
                    }
                    Button(
                        onClick = { viewModel.completeVideoSession(session.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("Completar Sesión", fontSize = 11.sp)
                    }
                }
            } else if (session.status == SessionStatus.COMPLETADA && session.ratingScore != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Calificación:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            (1..5).forEach { starIndex ->
                                Icon(
                                    imageVector = Icons.Default.Star, 
                                    contentDescription = null, 
                                    tint = if (starIndex <= session.ratingScore!!) RatingGold else Color.LightGray,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                        if (!session.ratingComment.isNullOrBlank()) {
                            Text("\"${session.ratingComment}\"", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TutorEarningsScreen(
    viewModel: TutoresViewModel
) {
    val tutor = viewModel.currentUser.collectAsState().value ?: return
    val sessions = viewModel.sessions.collectAsState()
    val rate = viewModel.commissionRate.collectAsState()

    val myCompleted = sessions.value.filter { it.tutorId == tutor.id && it.status == SessionStatus.COMPLETADA }
    val grossSum = myCompleted.sumOf { it.price }
    val commissionPaid = (grossSum * rate.value) / 100
    val netEarnings = grossSum - commissionPaid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Libro de Ingresos",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Control total de ganancias acumuladas y comisiones cobradas por la plataforma.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth().shadow(3.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("SALDO DISPONIBLE (NETO)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                Text("$${netEarnings} COP", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Bruto Total", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                        Text("$${grossSum} COP", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Comisión (${rate.value}%)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                        Text("-$${commissionPaid} COP", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ErrorRed)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Historial de Retiros e Ingresos por sesión", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(myCompleted) { session ->
                val classCommission = (session.price * rate.value) / 100
                val classNet = session.price - classCommission

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).background(SuccessGreen.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AddCircle, contentDescription = null, tint = SuccessGreen)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.subject, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Estudiante: ${session.studentName}", fontSize = 11.sp, color = Color.Gray)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("+$${classNet} COP", fontWeight = FontWeight.ExtraBold, color = SuccessGreen, fontSize = 13.sp)
                            Text("Bruto: $${session.price} | Fee: $${classCommission}", fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                }
            }

            if (myCompleted.isEmpty()) {
                item {
                    Text("Aún no tienes sesiones completadas abonadas.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TutorProfileEditScreen(
    viewModel: TutoresViewModel
) {
    val tutor = viewModel.currentUser.collectAsState().value ?: return
    
    var selectedModality by remember { mutableStateOf(tutor.modality) }
    var priceStr by remember { mutableStateOf(tutor.pricePerHourCop.toString()) }
    var bioText by remember { mutableStateOf(tutor.bio) }

    val selectedSubjects = remember { mutableStateListOf<String>().apply { addAll(tutor.subjects) } }
    val allSubjects = TutorsDatabase.availableSubjects

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Gestionar mi Perfil de Tutor",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Edita los detalles que ven de ti en las búsquedas.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Detalles de Tarifas y Bio", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Valor por hora (COP)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = bioText,
                    onValueChange = { bioText = it },
                    label = { Text("Descripción personal / biografía") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    maxLines = 4
                )
            }

            item {
                Text("Modalidad de Clases", fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Modality.values().forEach { m ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { selectedModality = m }
                                .padding(6.dp)
                        ) {
                            RadioButton(
                                selected = selectedModality == m,
                                onClick = { selectedModality = m }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(m.name, fontSize = 12.sp)
                        }
                    }
                }
            }

            item {
                Text("Mis Materias Seleccionadas", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    allSubjects.forEach { math ->
                        val active = selectedSubjects.contains(math)
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active) {
                                    selectedSubjects.remove(math)
                                } else {
                                    selectedSubjects.add(math)
                                }
                            },
                            label = { Text(math, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val pVal = priceStr.toIntOrNull() ?: 0
                if (pVal <= 0 || bioText.isBlank() || selectedSubjects.isEmpty()) {
                    viewModel.triggerToast("Por favor ingresa valores válidos y selecciona materias.")
                } else {
                    viewModel.updateTutorProfile(selectedModality, pVal, bioText, selectedSubjects.toList())
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guardar Perfil", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    size: androidx.compose.ui.unit.Dp,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.size(size),
        tint = tint
    )
}
