package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import androidx.compose.foundation.BorderStroke
import com.example.viewmodel.TutoresViewModel

@Composable
fun AdminMainLayout(
    viewModel: TutoresViewModel,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Inicio, 1: Aprobaciones, 2: Moderación, 3: Controles, 4: Reportes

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
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Inicio") },
                    label = { Text("Métricas", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.VerifiedUser, contentDescription = "Aprobaciones") },
                    label = { Text("Aprobar", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Gavel, contentDescription = "Moderación") },
                    label = { Text("Moderar", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Controles") },
                    label = { Text("Comisión", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = "Reportes") },
                    label = { Text("Reportes", fontSize = 10.sp) }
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
            when (selectedTab) {
                0 -> AdminDashboardScreen(viewModel = viewModel, onLogout = onLogout, onNavigateToApprovals = { selectedTab = 1 })
                1 -> AdminTutorApprovalsScreen(viewModel = viewModel)
                2 -> AdminCommentModerationScreen(viewModel = viewModel)
                3 -> AdminCommissionSettingsScreen(viewModel = viewModel)
                4 -> AdminGraphicalReportsScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    viewModel: TutoresViewModel,
    onLogout: () -> Unit,
    onNavigateToApprovals: () -> Unit
) {
    val tutors = viewModel.tutors.collectAsState()
    val sessions = viewModel.sessions.collectAsState()
    val reviews = viewModel.reviews.collectAsState()
    val isDark = viewModel.isDarkMode.collectAsState()

    // Calculations
    val totalTutoriasCount = sessions.value.size
    val totalPlatformEarnings = sessions.value.filter { it.status == SessionStatus.COMPLETADA }.sumOf { it.commission }
    val activeTutorsApproved = tutors.value.filter { it.isApproved }.size
    val pendingApprovalsCount = tutors.value.filter { !it.isApproved }.size
    val flaggedCount = reviews.value.filter { it.isFlaged }.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App header toolbar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "TutoresOn-Line • Administrador",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Panel de Control KPI 📊",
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

        // Metrics Grid Simulation using simple Columns / Rows
        item {
            Text("Métricas Clave del Mes", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiPanelCard(
                        title = "Asesorías Totales",
                        value = totalTutoriasCount.toString(),
                        subtitle = "Solicitadas en la app",
                        icon = Icons.Default.School,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )

                    KpiPanelCard(
                        title = "Comisión Recaudada",
                        value = "$${totalPlatformEarnings} COP",
                        subtitle = "Ingreso neto plataforma",
                        icon = Icons.Default.MonetizationOn,
                        color = SuccessGreen,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiPanelCard(
                        title = "Tutores Activos",
                        value = activeTutorsApproved.toString(),
                        subtitle = "Perfiles dictando clases",
                        icon = Icons.Default.People,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )

                    KpiPanelCard(
                        title = "Tutores Pendientes",
                        value = pendingApprovalsCount.toString(),
                        subtitle = "Aprobamiento por revisar",
                        icon = Icons.Default.PendingActions,
                        color = PendingOrange,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Special Alert Area
        if (pendingApprovalsCount > 0 || flaggedCount > 0) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorRed)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Acciones Administrativas Requeridas", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))

                        if (pendingApprovalsCount > 0) {
                            Text("• Hay $pendingApprovalsCount tutor(es) esperando validación de hojas de vida.", fontSize = 12.sp)
                        }
                        if (flaggedCount > 0) {
                            Text("• Hay $flaggedCount comentario(s) reportado(s) por moderación académica.", fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onNavigateToApprovals,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Resolver Incidentes", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Quick platform helper tips
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.5.dp, Color.LightGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Guía del Administrador", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("1. Los tutores registrados inician en estado desaprobado y no pueden recibir reservas.", fontSize = 11.sp, color = Color.Gray)
                    Text("2. Haz clic en el panel 'Aprobar' para inspeccionar diplomas Universitarios.", fontSize = 11.sp, color = Color.Gray)
                    Text("3. Ajusta el porcentaje de comisión cobrado a los tutores en el panel de Comisión.", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun KpiPanelCard(
    title: String,
    value: String,
    subtitle: String,
    icon: Any, // ImageVector
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(color.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (icon is androidx.compose.ui.graphics.vector.ImageVector) {
                        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

@Composable
fun AdminTutorApprovalsScreen(
    viewModel: TutoresViewModel
) {
    val tutors = viewModel.tutors.collectAsState()
    val pendingTutors = tutors.value.filter { !it.isApproved }

    var selectedTutorIdDocView by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Aprobación de Tutores",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Inspecciona credenciales académicas cargadas por aspirantes y habilita sus perfiles.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(pendingTutors) { tutor ->
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(tutor.name.take(2).uppercase(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tutor.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(tutor.email, fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Text("Título: ${tutor.educationLevel}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Materias: ${tutor.subjects.joinToString(", ")}", fontSize = 12.sp)
                        Text("Tarifa propuesta: $${tutor.pricePerHourCop}/h COP", fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Document inspector link
                            Row(
                                modifier = Modifier
                                    .clickable { selectedTutorIdDocView = tutor.id }
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AttachFile, contentDescription = null, size = 16.dp, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ver Documentos (${tutor.documents.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.approveTutor(tutor.id, false) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                                    border = BorderStroke(1.dp, ErrorRed)
                                ) {
                                    Text("Rechazar", fontSize = 11.sp)
                                }

                                Button(
                                    onClick = { viewModel.approveTutor(tutor.id, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                ) {
                                    Text("Aprobar", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (pendingTutors.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(40.dp)
                    ) {
                        Icon(Icons.Default.CheckCircleOutline, contentDescription = null, size = 48.dp, tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Todos los perfiles de tutor están al día.", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }
        }
    }

    // Modal PDF support Inspector
    if (selectedTutorIdDocView != null) {
        val selectedTutor = tutors.value.find { it.id == selectedTutorIdDocView }
        if (selectedTutor != null) {
            AlertDialog(
                onDismissRequest = { selectedTutorIdDocView = null },
                title = { Text("Documentos: ${selectedTutor.name}") },
                text = {
                    Column {
                        Text("Aspirante adjuntó los siguientes soportes para revisión reglamentaria:")
                        Spacer(modifier = Modifier.height(12.dp))
                        selectedTutor.documents.forEach { doc ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = ErrorRed)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(doc, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { selectedTutorIdDocView = null }) {
                        Text("Cerrar")
                    }
                }
            )
        }
    }
}

@Composable
fun AdminCommentModerationScreen(
    viewModel: TutoresViewModel
) {
    val reviews = viewModel.reviews.collectAsState()
    
    // Simple mock of comments flagged or general moderation desk
    val listToModerate = reviews.value // To make it active, list all and allow simple purging of complaints

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Moderación de Comentarios",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Vigila el vocabulario y comentarios hechos por alumnos a los tutores.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(listToModerate) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "De: ${item.studentName}", 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 13.sp
                            )

                            Row {
                                (1..5).forEach { checkIndex ->
                                    Icon(
                                        imageVector = Icons.Default.Star, 
                                        contentDescription = null, 
                                        tint = if (checkIndex <= item.stars) RatingGold else Color.LightGray,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        
                        Text(
                            text = "Comentario: \"${item.comment}\"", 
                            fontSize = 12.sp, 
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { viewModel.moderateComment(item.id, "DELETE") },
                                colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, size = 14.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Eliminar", fontSize = 11.sp)
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            TextButton(
                                onClick = { viewModel.moderateComment(item.id, "APPROVE") },
                                colors = ButtonDefaults.textButtonColors(contentColor = SuccessGreen)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, size = 14.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aprobar / Ignorar", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            if (listToModerate.isEmpty()) {
                item {
                    Text("No hay reseñas registradas.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
fun AdminCommissionSettingsScreen(
    viewModel: TutoresViewModel
) {
    val currentRate = viewModel.commissionRate.collectAsState()
    var inputRate by remember { mutableStateOf(currentRate.value.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Configurar Comisión",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Modifica el porcentaje extra cobrado al estudiante por cada reserva agendada.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Porcentaje Actual Ley de Comisión", fontSize = 11.sp, color = Color.Gray)
                Text("${currentRate.value}% COP", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                
                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(modifier = Modifier.height(18.dp))

                Text("Ingresa Nuevo Porcentaje (%)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = inputRate,
                    onValueChange = { inputRate = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("Ej. 10") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val parsed = inputRate.toIntOrNull()
                        if (parsed != null && parsed >= 0 && parsed <= 50) {
                            viewModel.saveAdminConfig(parsed)
                        } else {
                            viewModel.triggerToast("Comisión errónea. Debe estar entre 0% y 50%.")
                        }
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar Cambios")
                }
            }
        }
    }
}

@Composable
fun AdminGraphicalReportsScreen(
    viewModel: TutoresViewModel
) {
    // Generate native clean graphics using pure Box layouts of proportional width / heights!
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Reportes Gráficos",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Análisis mensual de comisiones y materias universitarias más demandadas en TutoresOn-Line.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Report 1: bar charts of monthly bookings
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Tutorías por Mes", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Histórico trimestral acumulado", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom Horizontal Bar Chart
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HorizontalProgressBarReport(month = "Marzo", value = 14, percent = 0.45f, color = Color(0xFF1E88E5))
                            HorizontalProgressBarReport(month = "Abril", value = 22, percent = 0.70f, color = Color(0xFF3949AB))
                            HorizontalProgressBarReport(month = "Mayo", value = 31, percent = 1.0f, color = Color(0xFF1565C0))
                        }
                    }
                }
            }

            // Report 2: Income generated
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Ingresos Brutos de Tutores", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        Text("Ganancias generadas en total COP", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HorizontalProgressBarReport(month = "Marzo", value = 490000, label = "$490K COP", percent = 0.40f, color = Color(0xFF43A047))
                            HorizontalProgressBarReport(month = "Abril", value = 820000, label = "$820K COP", percent = 0.68f, color = Color(0xFF2E7D32))
                            HorizontalProgressBarReport(month = "Mayo", value = 1200000, label = "$1.2M COP", percent = 1.0f, color = Color(0xFF1B5E20))
                        }
                    }
                }
            }

            // Report 3: popular categories
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Materias más solicitadas", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Distribución de reservas por materias principales", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PopularSubjectRow(subjectName = "Cálculo / Matemáticas", count = 48, percentage = "48%")
                            PopularSubjectRow(subjectName = "Programación", count = 32, percentage = "32%")
                            PopularSubjectRow(subjectName = "Física / Electrónica", count = 20, percentage = "20%")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HorizontalProgressBarReport(
    month: String,
    value: Int,
    label: String = value.toString(),
    percent: Float,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(month, fontSize = 12.sp, modifier = Modifier.width(60.dp), fontWeight = FontWeight.SemiBold)
        
        Spacer(modifier = Modifier.width(8.dp))

        // Progress bar background with active weight
        Box(
            modifier = Modifier
                .weight(1f)
                .height(20.dp)
                .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
        ) {
            // Active fills bar
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(percent)
                    .background(color, RoundedCornerShape(4.dp))
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
    }
}

@Composable
fun PopularSubjectRow(
    subjectName: String,
    count: Int,
    percentage: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(subjectName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text("$count reservas ($percentage)", fontSize = 11.sp, color = Color.Gray)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { count / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun Icon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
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
