package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.TutoresViewModel
import com.example.data.TutorsDatabase
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import java.util.*

@Composable
fun StudentMainLayout(
    viewModel: TutoresViewModel,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Inicio, 1: Buscar, 2: Mis Tutorias, 3: Notificaciones

    val currentUserState = viewModel.currentUser.collectAsState()
    val studentName = currentUserState.value?.name ?: "Estudiante"
    
    val notifications = viewModel.notifications.collectAsState()
    val unreadNotifCount = notifications.value.filter { !it.isRead }.size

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
                    label = { Text("Inicio", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    label = { Text("Buscar", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Mis Tutorias") },
                    label = { Text("Tutorías", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { 
                        BadgedBox(
                            badge = {
                                if (unreadNotifCount > 0) {
                                    Badge { Text(unreadNotifCount.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notificaciones")
                        }
                    },
                    label = { Text("Notificaciones", fontSize = 11.sp) }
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
                0 -> StudentDashboardScreen(
                    viewModel = viewModel,
                    studentName = studentName,
                    onNavigateToSearch = { selectedTab = 1 },
                    onNavigateToSessions = { selectedTab = 2 },
                    onLogout = onLogout
                )
                1 -> TutorSearchAndBookingLayout(viewModel = viewModel)
                2 -> StudentMySessionsScreen(viewModel = viewModel)
                3 -> StudentNotificationsScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun StudentDashboardScreen(
    viewModel: TutoresViewModel,
    studentName: String,
    onNavigateToSearch: () -> Unit,
    onNavigateToSessions: () -> Unit,
    onLogout: () -> Unit
) {
    val tutors = viewModel.tutors.collectAsState()
    val sessions = viewModel.sessions.collectAsState()
    val isDark = viewModel.isDarkMode.collectAsState()
    
    val activeStudentSessions = sessions.value.filter { 
        it.studentId == viewModel.currentUser.value?.id && 
        (it.status == SessionStatus.CONFIRMADA || it.status == SessionStatus.EN_CURSO || it.status == SessionStatus.PENDIENTE)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "TutoresOn-Line",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "¡Hola, $studentName! 👋",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Row {
                    IconButton(onClick = { viewModel.toggleDarkMode() }) {
                        Icon(
                            imageVector = if (isDark.value) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Cambio de Tema"
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Cerrar Sesión")
                    }
                }
            }
        }

        // Welcome Card banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "¿Necesitas ayuda académica?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Encuentra tutores calificados universitarios para resolver tus talleres u orientar tus parciales.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onNavigateToSearch,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Buscar Tutor", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Under Demand booking shortcut card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = PendingOrange)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tutoría Inmediata",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Solicita bajo demanda y te asignamos un tutor disponible en 5 segundos.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                    Button(
                        onClick = onNavigateToSearch,
                        colors = ButtonDefaults.buttonColors(containerColor = PendingOrange),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Pedir ya", fontSize = 12.sp)
                    }
                }
            }
        }

        // Active Tutoring Panel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Próximas Tutorías (${activeStudentSessions.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateToSessions) {
                    Text("Ver todas", fontSize = 13.sp)
                }
            }
        }

        if (activeStudentSessions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = ButtonDefaults.outlinedButtonBorder
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp).fillMaxWidth()
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No tienes tutorías pendientes",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "Reserva una tutoría programada revisando la disponibilidad de los tutores en Buscar.",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            items(activeStudentSessions) { session ->
                SessionItemCompactCard(session = session, viewModel = viewModel, isAdmin = false)
            }
        }

        // Recent experienced tutors
        item {
            Text(
                text = "Tutores Destacados",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        val approvedTutors = tutors.value.filter { it.isApproved }
        if (approvedTutors.isEmpty()) {
            item {
                Text("No hay tutores activos cargados.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            items(approvedTutors.take(2)) { tutor ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToSearch() }
                        .shadow(1.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tutor.name.take(2).uppercase(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tutor.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(tutor.subjects.joinToString(", "), fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(tutor.ratingAverage.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("$${tutor.pricePerHourCop}/h", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TutorSearchAndBookingLayout(
    viewModel: TutoresViewModel
) {
    val currentStep = viewModel.bookingStep.collectAsState()
    val activeTutor = viewModel.activeBookingTutor.collectAsState()

    AnimatedContent(
        targetState = currentStep.value,
        transitionSpec = {
            slideInHorizontally { width -> width } + fadeIn() togetherWith
                    slideOutHorizontally { width -> -width } + fadeOut()
        }
    ) { step ->
        when {
            // No tutor selected, or step is 0 but tutor is null -> Show search
            activeTutor.value == null -> {
                TutorSearchScreen(viewModel = viewModel)
            }
            step == 0 -> {
                TutorProfileScreen(tutor = activeTutor.value!!, viewModel = viewModel)
            }
            step == 1 -> {
                BookingReviewScreen(viewModel = viewModel)
            }
            step == 2 -> {
                PaymentGatewayScreen(viewModel = viewModel)
            }
            step == 3 -> {
                BookingSuccessScreen(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TutorSearchScreen(
    viewModel: TutoresViewModel
) {
    val tutors = viewModel.tutors.collectAsState()
    val search = viewModel.searchSubject.collectAsState()
    val modality = viewModel.filterModality.collectAsState()
    val minPrice = viewModel.filterMinPrice.collectAsState()
    val maxPrice = viewModel.filterMaxPrice.collectAsState()
    val minStars = viewModel.filterMinStars.collectAsState()
    val isSearchingDemand = viewModel.onDemandSearching.collectAsState()

    var showFilters by remember { mutableStateOf(false) }

    // Filter logic
    val filteredList = tutors.value.filter { tutor ->
        // Must be approved
        if (!tutor.isApproved) return@filter false
        
        // Subject query matching
        val matchesSearch = queryMatches(tutor, search.value)
        
        // Modality matching
        val matchesModality = modality.value == null || tutor.modality == Modality.AMBAS || tutor.modality == modality.value
        
        // Price matching
        val price = tutor.pricePerHourCop
        val minPValue = minPrice.value.toIntOrNull() ?: 0
        val maxPValue = maxPrice.value.toIntOrNull() ?: Int.MAX_VALUE
        val matchesPrice = price >= minPValue && price <= maxPValue

        // Rating matching
        val matchesStars = tutor.ratingAverage >= minStars.value
        
        matchesSearch && matchesModality && matchesPrice && matchesStars
    }

    if (isSearchingDemand.value) {
        OnDemandWaitScreen(viewModel = viewModel)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Buscar Tutor Académico",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Ingresa la materia que necesitas o filtra para encontrar horarios convenientes.",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Search input card
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = search.value,
                    onValueChange = { viewModel.searchSubject.value = it },
                    placeholder = { Text("Buscar materia o tutor...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilledIconButton(
                    onClick = { showFilters = !showFilters },
                    shape = RoundedCornerShape(12.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (showFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = "Filtros")
                }
            }

            AnimatedVisibility(visible = showFilters) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .shadow(2.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Filtros Avanzados", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Modality row chips
                        Text("Modalidad", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = modality.value == null,
                                onClick = { viewModel.filterModality.value = null },
                                label = { Text("Ambas") }
                            )
                            FilterChip(
                                selected = modality.value == Modality.VIRTUAL,
                                onClick = { viewModel.filterModality.value = Modality.VIRTUAL },
                                label = { Text("Virtual") }
                            )
                            FilterChip(
                                selected = modality.value == Modality.PRESENCIAL,
                                onClick = { viewModel.filterModality.value = Modality.PRESENCIAL },
                                label = { Text("Presencial") }
                            )
                        }

                        // Price inputs
                        Text("Rango de Precio por hora (COP)", fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = minPrice.value,
                                onValueChange = { viewModel.filterMinPrice.value = it },
                                placeholder = { Text("Min COP") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Text("-", fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = maxPrice.value,
                                onValueChange = { viewModel.filterMaxPrice.value = it },
                                placeholder = { Text("Max COP") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        // Star selector row
                        Text("Calificación Mínima", fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0f, 3f, 4f, 4.5f).forEach { stars ->
                                FilterChip(
                                    selected = minStars.value == stars,
                                    onClick = { viewModel.filterMinStars.value = stars },
                                    label = { Text(if (stars == 0f) "Cualquiera" else "⭐ $stars+") }
                                )
                            }
                        }

                        // Reset Button
                        TextButton(
                            onClick = {
                                viewModel.searchSubject.value = ""
                                viewModel.filterModality.value = null
                                viewModel.filterMinPrice.value = ""
                                viewModel.filterMaxPrice.value = ""
                                viewModel.filterMinStars.value = 0f
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limpiar Filtros", fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bajo Demanda Fast request area (if searching for a particular subject)
            val currentSearch = search.value
            if (currentSearch.isNotEmpty()) {
                Surface(
                    color = PendingOrange.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, PendingOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = PendingOrange)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tutoría Inmediata para '$currentSearch'", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PendingOrange)
                            Text("¿No quieres agendar? El primer tutor disponible te atenderá en minutos.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        }
                        Button(
                            onClick = { viewModel.startOnDemandRequest(currentSearch) },
                            colors = ButtonDefaults.buttonColors(containerColor = PendingOrange)
                        ) {
                            Text("Pedir Ya", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Results count
            Text(
                text = "${filteredList.size} tutores encontrados",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Results List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredList) { tutor ->
                    TutorItemCard(tutor = tutor, onSelect = { viewModel.startBooking(tutor) })
                }
                
                if (filteredList.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.SentimentDissatisfied, contentDescription = null, size = 48.dp, tint = Color.LightGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Ningún tutor coincide con la búsqueda", fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

private fun queryMatches(tutor: User, query: String): Boolean {
    if (query.isBlank()) return true
    val lQuery = query.lowercase().trim()
    val nameMatches = tutor.name.lowercase().contains(lQuery)
    val subjectMatches = tutor.subjects.any { it.lowercase().contains(lQuery) }
    return nameMatches || subjectMatches
}

@Composable
fun TutorItemCard(
    tutor: User,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Avatar
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(tutor.name.take(2).uppercase(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(tutor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = tutor.educationLevel,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                // Chip modality
                val modeLabel = tutor.modality.name.lowercase().replaceFirstChar { it.uppercase() }
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(modeLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            
            // Subjects list
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tutor.subjects.forEach { s ->
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(s, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Precio por hora", fontSize = 11.sp, color = Color.Gray)
                    Text("$${tutor.pricePerHourCop} COP", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tutor.ratingAverage.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Button(
                    onClick = onSelect,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Ver Perfil", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TutorProfileScreen(
    tutor: User,
    viewModel: TutoresViewModel
) {
    val reviews = viewModel.reviews.collectAsState()
    val tutorReviews = reviews.value.filter { it.tutorId == tutor.id && !it.isFlaged }

    // Booking interactive variables (local state)
    var selectedDate by remember { mutableStateOf("") }
    var selectedHour by remember { mutableStateOf("") }

    // Simulated slots
    val daysList = listOf("2026-05-26", "2026-05-27", "2026-05-28", "2026-05-29")
    val timesList = listOf("09:00 - 10:00", "11:00 - 12:00", "14:00 - 15:00", "16:00 - 17:00")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.logout(); viewModel.refreshData() }) { // Abandons selected booking state by routing back
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Perfil de Tutor", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tutor header info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tutor.name.take(2).uppercase(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(tutor.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(tutor.educationLevel, fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tutor.ratingAverage.toString(), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("(${tutorReviews.size} reseñas)", fontSize = 12.sp, color = Color.Gray)
                        }

                        Row(
                            modifier = Modifier.padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tutor.subjects.forEach { s ->
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(s, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            // Description / Bio
            item {
                Column {
                    Text("Descripción Personal", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = tutor.bio,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Interactive reservation calendar
            item {
                Column {
                    Text("Reserva Sesión Programada", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Selecciona una fecha y hora disponibles por el tutor:", fontSize = 12.sp, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("1. Selecciona Fecha", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        daysList.forEach { date ->
                            // Show format e.g. "May 27"
                            val label = date.replace("2026-05-", "Mayo ")
                            val isSelected = selectedDate == date
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedDate = date }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label, 
                                    fontSize = 12.sp, 
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("2. Selecciona Bloque Horario", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        timesList.chunked(2).forEach { chunk ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                chunk.forEach { time ->
                                    val isSelected = selectedHour == time
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedHour = time }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = time, 
                                            fontSize = 11.sp, 
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reviews list
            item {
                Text("Comentarios y Reseñas (${tutorReviews.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            if (tutorReviews.isEmpty()) {
                item {
                    Text("Aún no hay opiniones de estudiantes para este tutor.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 4.dp))
                }
            } else {
                items(tutorReviews) { review ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(review.studentName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row {
                                    (1..5).forEach { starIndex ->
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (starIndex <= review.stars) RatingGold else Color.LightGray,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            Text(review.date, fontSize = 9.sp, color = Color.Gray)
                            Text(review.comment, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp), lineHeight = 16.sp)
                        }
                    }
                }
            }
        }

        // Action block buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    // Instantly trigger low demand request
                    viewModel.startOnDemandRequest(tutor.subjects.firstOrNull() ?: "General")
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.FlashOn, contentDescription = null, tint = PendingOrange, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tutoría Inmediata", fontSize = 13.sp)
            }

            Button(
                onClick = {
                    if (selectedDate.isEmpty() || selectedHour.isEmpty()) {
                        viewModel.triggerToast("¡Por favor selecciona fecha y hora primero!")
                    } else {
                        viewModel.setBookingSchedule(selectedDate, selectedHour)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reservar Sesión", fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun BookingReviewScreen(
    viewModel: TutoresViewModel
) {
    val tutor = viewModel.activeBookingTutor.collectAsState().value ?: return
    val date = viewModel.selectedBookingDate.collectAsState().value
    val time = viewModel.selectedBookingTime.collectAsState().value
    val commissionState = viewModel.commissionRate.collectAsState()

    val subTotalPlan = tutor.pricePerHourCop
    val commissionFeeValue = (subTotalPlan * commissionState.value) / 100
    val grandTotalPlan = subTotalPlan + commissionFeeValue

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.startBooking(tutor) }) { // back to details
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Resumen de Reserva", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Detalles de la sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Tutor", fontSize = 11.sp, color = Color.Gray)
                        Text(tutor.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Materia", fontSize = 11.sp, color = Color.Gray)
                        Text(tutor.subjects.firstOrNull() ?: "General", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Fecha", fontSize = 11.sp, color = Color.Gray)
                        Text(date.replace("2026-05-", "Mayo "), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Hora", fontSize = 11.sp, color = Color.Gray)
                        Text(time, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))

                Text("Liquidación (COP)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Valor Asesoría (${tutor.educationLevel})", fontSize = 13.sp)
                    Text("$${subTotalPlan} COP", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Comisión de Plataforma (${commissionState.value}%)", fontSize = 13.sp)
                    Text("$${commissionFeeValue} COP", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total a pagar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("$${grandTotalPlan} COP", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val createdSession = viewModel.createProgrammedSession()
                if (createdSession != null) {
                    viewModel.confirmAndProceedToPayment(createdSession.id)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Confirmar y Pagar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun OnDemandWaitScreen(
    viewModel: TutoresViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1565C0),
                        Color(0xFF0D47A1)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                color = Color.White,
                strokeWidth = 6.dp
            )
            
            Spacer(modifier = Modifier.height(30.dp))
            
            Text(
                text = "Asignando Tutor Académico",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Estamos confirmando la disponibilidad en tiempo real. Por favor, no cierres este panel...",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun PaymentGatewayScreen(
    viewModel: TutoresViewModel
) {
    var cardNumber by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf("") }

    val sessions = viewModel.sessions.collectAsState()
    val payId = viewModel.paymentSessionId.collectAsState().value
    val session = sessions.value.find { it.id == payId } ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Toolbar
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.logout(); viewModel.refreshData() }) { // Route home
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Pasarela de Pago Segura", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Asesoría de ${session.subject}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("$${session.total} COP", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text("Tutor: ${session.tutorName}", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            item {
                Text("Formulario de Pago", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Esta pasarela simula una transacción encriptada con enrutamiento seguro de banco.", fontSize = 11.sp, color = Color.Gray)
            }

            if (validationError.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { if (it.length <= 16) { cardNumber = it; validationError = "" } },
                    label = { Text("Número de Tarjeta (16 dígitos)") },
                    leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("card_number_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = expiry,
                        onValueChange = { if (it.length <= 4) { expiry = it; validationError = "" } },
                        label = { Text("Vencimiento (MMYY)") },
                        placeholder = { Text("0529") },
                        modifier = Modifier.weight(1f).testTag("card_expiry_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = cvv,
                        onValueChange = { if (it.length <= 3) { cvv = it; validationError = "" } },
                        label = { Text("CVV") },
                        placeholder = { Text("123") },
                        modifier = Modifier.weight(1f).testTag("card_cvv_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (cardNumber.isBlank() || expiry.isBlank() || cvv.isBlank()) {
                            validationError = "Todos los campos de la tarjeta son obligatorios"
                        } else if (cardNumber.length < 15) {
                            validationError = "El número de tarjeta es muy corto"
                        } else if (expiry.length < 4) {
                            validationError = "Digita fecha válida (mínimo 4 números)"
                        } else if (cvv.length < 3) {
                            validationError = "CVV debe tener 3 dígitos"
                        } else {
                            val successPayment = viewModel.simulateOnlinePayment(cardNumber, expiry, cvv)
                            if (!successPayment) {
                                validationError = "Revisa los campos digitados"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pay_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pagar Ahora de Forma Segura", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BookingSuccessScreen(
    viewModel: TutoresViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = SuccessGreen,
                modifier = Modifier.size(80.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "¡Pago Exitoso!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Tu tutoría académica ha sido pagada y confirmada debidamente. Revisa los detalles en tu listado de Tutorías.",
                fontSize = 13.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp),
                lineHeight = 18.sp
            )

            Button(
                onClick = {
                    viewModel.logout() // resets booking flow
                    viewModel.refreshData()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Entendido / Volver al Inicio", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StudentMySessionsScreen(
    viewModel: TutoresViewModel
) {
    var selectedTabState by remember { mutableStateOf(0) } // 0: Próximas, 1: En Curso, 2: Historial
    val sessions = viewModel.sessions.collectAsState()
    val mine = sessions.value.filter { it.studentId == viewModel.currentUser.value?.id }

    val upcoming = mine.filter { it.status == SessionStatus.CONFIRMADA || it.status == SessionStatus.PENDIENTE || it.status == SessionStatus.ESPERA_PAGO }
    val active = mine.filter { it.status == SessionStatus.EN_CURSO }
    val history = mine.filter { it.status == SessionStatus.COMPLETADA || it.status == SessionStatus.CANCELADA || it.status == SessionStatus.REEMBOLSADA }

    var ratingSessionId by remember { mutableStateOf<String?>(null) }

    if (ratingSessionId != null) {
        RatingDialogLayout(
            sessionId = ratingSessionId!!,
            viewModel = viewModel,
            onDismiss = { ratingSessionId = null }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Mis Tutorías Académicas",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Gestión local de sesiones. Conectándote con tus tutores.",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            TabRow(
                selectedTabIndex = selectedTabState,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(selected = selectedTabState == 0, onClick = { selectedTabState = 0 }) {
                    Text("Próximas", modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Tab(selected = selectedTabState == 1, onClick = { selectedTabState = 1 }) {
                    Text("En Curso", modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Tab(selected = selectedTabState == 2, onClick = { selectedTabState = 2 }) {
                    Text("Historial", modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val currentList = when (selectedTabState) {
                0 -> upcoming
                1 -> active
                else -> history
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(currentList) { session ->
                    SessionItemCompactCard(
                        session = session, 
                        viewModel = viewModel, 
                        isAdmin = false,
                        onOpenRating = { ratingSessionId = session.id }
                    )
                }

                if (currentList.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.HourglassEmpty, contentDescription = null, size = 40.dp, tint = Color.LightGray)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No hay tutorías en esta categoría.", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

// Compact helper item for listing a scheduled class
@Composable
fun SessionItemCompactCard(
    session: TutoringSession,
    viewModel: TutoresViewModel,
    isAdmin: Boolean,
    onOpenRating: (() -> Unit)? = null
) {
    // Determine status badge color
    val badgeColor = when (session.status) {
        SessionStatus.CONFIRMADA -> InCourseBlue
        SessionStatus.PENDIENTE -> PendingOrange
        SessionStatus.ESPERA_PAGO -> PendingOrange
        SessionStatus.EN_CURSO -> OrangeIcon
        SessionStatus.COMPLETADA -> CompletedGreen
        SessionStatus.CANCELADA -> CanceledGray
        SessionStatus.REEMBOLSADA -> Color.Blue
    }

    val displayDate = session.date.replace("2026-05-", "Mayo ")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = session.subject,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tutor: ${session.tutorName}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                // Color Status Badge
                Surface(
                    color = badgeColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, badgeColor),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = session.status.name.replace("_", " "),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, size = 14.dp, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(displayDate, fontSize = 11.sp, color = Color.Gray)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, size = 14.dp, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(session.timeSlot, fontSize = 11.sp, color = Color.Gray)
                }

                Text("$${session.total} COP", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // Countdown timer notice for 2-hour buffer if pending
            if (session.status == SessionStatus.PENDIENTE) {
                val elapsed = System.currentTimeMillis() - session.createdAt
                val remainingMs = 7200000L - elapsed // 2 hours
                val remainingMinutes = if (remainingMs > 0) (remainingMs / 60000L) else 0L
                val timeString = if (remainingMinutes > 0) "Plazo tutor: ${remainingMinutes} min restante" else "Plazo vencido"
                
                Surface(
                    color = ErrorRed.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                ) {
                    Row(modifier = Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(timeString, fontSize = 10.sp, color = ErrorRed, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ACTIONS row depending on status and role
            val currentUserRole = viewModel.currentUser.collectAsState().value?.role
            if (currentUserRole == UserRole.ESTUDIANTE && !isAdmin) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (session.status == SessionStatus.ESPERA_PAGO) {
                        Button(
                            onClick = {
                                viewModel.confirmAndProceedToPayment(session.id)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                        ) {
                            Text("Pagar Ahora", fontSize = 11.sp)
                        }
                    } else if (session.status == SessionStatus.CONFIRMADA) {
                        OutlinedButton(
                            onClick = { viewModel.cancelSession(session.id) }
                        ) {
                            Text("Cancelar (Reembolso)", fontSize = 11.sp)
                        }
                    } else if (session.status == SessionStatus.COMPLETADA) {
                        val hasReviewed = session.ratingScore != null
                        val reviewReadyToEdit = viewModel.canModifyReview(session)
                        val reviewEligible = viewModel.canReviewSession(session)

                        if (!hasReviewed && reviewEligible) {
                            Button(onClick = { onOpenRating?.invoke() }) {
                                Text("Calificar Tutor", fontSize = 11.sp)
                            }
                        } else if (hasReviewed && reviewReadyToEdit) {
                            OutlinedButton(onClick = { onOpenRating?.invoke() }) {
                                Text("Modificar Calificación", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

val OrangeIcon = Color(0xFFFF9100)

@Composable
fun RatingDialogLayout(
    sessionId: String,
    viewModel: TutoresViewModel,
    onDismiss: () -> Unit
) {
    val session = viewModel.sessions.collectAsState().value.find { it.id == sessionId } ?: return
    var starCount by remember { mutableStateOf(session.ratingScore ?: 5) }
    var ratingText by remember { mutableStateOf(session.ratingComment ?: "") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.HistoryEdu, contentDescription = null, size = 48.dp, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(10.dp))
            Text("Califica a tu Tutor", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "¿Cómo fue tu experiencia de clase de ${session.subject} con ${session.tutorName}?",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Stars bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                (1..5).forEach { i ->
                    val isSelected = i <= starCount
                    Icon(
                        imageVector = if (isSelected) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Star $i",
                        tint = if (isSelected) RatingGold else Color.Gray,
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { starCount = i }
                            .scale(if (isSelected) 1.2f else 1.0f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = ratingText,
                onValueChange = { ratingText = it },
                label = { Text("Comentario opcional") },
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = {
                        val sent = viewModel.submitRating(sessionId, starCount, ratingText)
                        if (sent) onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Enviar")
                }
            }
        }
    }
}

@Composable
fun StudentNotificationsScreen(
    viewModel: TutoresViewModel
) {
    val list = viewModel.notifications.collectAsState()
    
    // Clear read when entering
    LaunchedEffect(true) {
        TutorsDatabase.markNotificationsAsRead(viewModel.getApplication())
        viewModel.refreshData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Bandeja de Notificaciones",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Alertas transaccionales y confirmaciones de tutoría.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(list.value) { item ->
                val icon = when (item.iconType) {
                    "CONFIRM" -> Icons.Default.CheckCircle
                    "CANCEL" -> Icons.Default.Cancel
                    "REMIND" -> Icons.Default.Timer
                    "PAYMENT" -> Icons.Default.Payment
                    else -> Icons.Default.Notifications
                }

                val color = when (item.iconType) {
                    "CONFIRM" -> SuccessGreen
                    "CANCEL" -> ErrorRed
                    "REMIND" -> PendingOrange
                    "PAYMENT" -> MaterialTheme.colorScheme.primary
                    else -> Color.Gray
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(color.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(item.description, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
                        }

                        Text(item.timestamp, fontSize = 9.sp, color = Color.LightGray)
                    }
                }
            }

            if (list.value.isEmpty()) {
                item {
                    Text("No tienes notificaciones hoy.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(16.dp))
                }
            }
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
