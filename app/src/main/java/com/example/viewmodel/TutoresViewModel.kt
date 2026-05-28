package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import com.example.data.TutorsDatabase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TutoresViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext

    // Theme state
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode = _isDarkMode.asStateFlow()

    // Auth State
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    // Database dynamic flows
    private val _tutors = MutableStateFlow<List<User>>(emptyList())
    val tutors = _tutors.asStateFlow()

    private val _sessions = MutableStateFlow<List<TutoringSession>>(emptyList())
    val sessions = _sessions.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications = _notifications.asStateFlow()

    private val _reviews = MutableStateFlow<List<TutorReview>>(emptyList())
    val reviews = _reviews.asStateFlow()

    private val _commissionRate = MutableStateFlow(10)
    val commissionRate = _commissionRate.asStateFlow()

    // Search and filtering state
    val searchSubject = MutableStateFlow("")
    val filterModality = MutableStateFlow<Modality?>(null)
    val filterMinPrice = MutableStateFlow("")
    val filterMaxPrice = MutableStateFlow("")
    val filterMinStars = MutableStateFlow(0f)

    // Booking active flows
    private val _activeBookingTutor = MutableStateFlow<User?>(null)
    val activeBookingTutor = _activeBookingTutor.asStateFlow()

    private val _bookingStep = MutableStateFlow(0) // 0: Details, 1: Schedule, 2: Payment, 3: Success
    val bookingStep = _bookingStep.asStateFlow()

    private val _selectedBookingDate = MutableStateFlow("")
    val selectedBookingDate = _selectedBookingDate.asStateFlow()

    private val _selectedBookingTime = MutableStateFlow("")
    val selectedBookingTime = _selectedBookingTime.asStateFlow()

    private val _onDemandSearching = MutableStateFlow(false)
    val onDemandSearching = _onDemandSearching.asStateFlow()

    private val _paymentSessionId = MutableStateFlow<String?>(null)
    val paymentSessionId = _paymentSessionId.asStateFlow()

    // Trigger toast simulator in state
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    init {
        // Init local db
        TutorsDatabase.initialize(context)
        refreshData()
        
        // Listen dark theme state (can store in sharedprefs or config later if desired)
        val prefs = context.getSharedPreferences("tutores_online_prefs", Context.MODE_PRIVATE)
        _isDarkMode.value = prefs.getBoolean("app_dark_mode", false)
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
        val prefs = context.getSharedPreferences("tutores_online_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("app_dark_mode", _isDarkMode.value).apply()
    }

    fun refreshData() {
        _tutors.value = TutorsDatabase.getUsers().filter { it.role == UserRole.TUTOR }
        _sessions.value = TutorsDatabase.getSessions()
        _notifications.value = TutorsDatabase.getNotifications()
        _reviews.value = TutorsDatabase.getReviews()
        _commissionRate.value = TutorsDatabase.commissionRate
    }

    fun triggerToast(message: String) {
        viewModelScope.launch {
            _toastMessage.emit(message)
        }
    }

    // AUTH ACTIONS
    fun login(email: String, passwordHash: String): Boolean {
        val user = TutorsDatabase.getUsers().find { 
            it.email.lowercase() == email.trim().lowercase() && it.passwordHash == passwordHash 
        }
        if (user != null) {
            _currentUser.value = user
            addSystemNotification(
                "¡Bienvenido de nuevo!",
                "Has iniciado sesión como ${user.name} (${user.role.name}).",
                "CONFIRM"
            )
            return true
        }
        return false
    }

    fun loginGoogle(role: UserRole) {
        // Mock Google login
        val id = "google_${System.currentTimeMillis()}"
        val name = when (role) {
            UserRole.ESTUDIANTE -> "Estudiante Google"
            UserRole.TUTOR -> "Laura Jiménez (Tutor de prueba)"
            UserRole.ADMINISTRADOR -> "Administrador Google"
        }
        val email = when (role) {
            UserRole.ESTUDIANTE -> "alejandro@cul.edu.co"
            UserRole.TUTOR -> "laura.tutor@gmail.com"
            UserRole.ADMINISTRADOR -> "admin@tutoresonline.com"
        }
        
        val matchedUser = TutorsDatabase.getUsers().find { it.email.lowercase() == email.lowercase() }
        if (matchedUser != null) {
            _currentUser.value = matchedUser
        } else {
            val newUser = User(
                id = id,
                name = name,
                email = email,
                passwordHash = "GoogleAuth123",
                role = role,
                isApproved = role != UserRole.TUTOR // Admin and students approved automatically
            )
            TutorsDatabase.saveUser(context, newUser)
            _currentUser.value = newUser
        }
        refreshData()
        triggerToast("Sesión iniciada con Google exitosamente")
    }

    fun registerStudent(name: String, email: String, pass: String, inst: String): String? {
        val emailsRaw = TutorsDatabase.getUsers().map { it.email.lowercase() }
        if (emailsRaw.contains(email.trim().lowercase())) {
            return "El correo ya ha sido registrado"
        }
        
        val id = "std_${System.currentTimeMillis()}"
        val newUser = User(
            id = id,
            name = name,
            email = email.trim(),
            passwordHash = pass,
            role = UserRole.ESTUDIANTE,
            institution = inst
        )
        TutorsDatabase.saveUser(context, newUser)
        _currentUser.value = newUser
        addSystemNotification(
            "Verificación de Correo",
            "Hemos enviado un enlace de confirmación a $email.",
            "REMIND"
        )
        refreshData()
        return null
    }

    fun registerTutor(
        name: String,
        email: String,
        pass: String,
        subjects: List<String>,
        edLevel: String,
        modality: Modality,
        price: Int,
        bio: String,
        docs: List<String>
    ): String? {
        val emailsRaw = TutorsDatabase.getUsers().map { it.email.lowercase() }
        if (emailsRaw.contains(email.trim().lowercase())) {
            return "El correo ya ha sido registrado"
        }

        if (subjects.isEmpty()) {
            return "Debes seleccionar al menos una materia que enseñas"
        }

        val id = "tut_${System.currentTimeMillis()}"
        val newUser = User(
            id = id,
            name = name,
            email = email.trim(),
            passwordHash = pass,
            role = UserRole.TUTOR,
            subjects = subjects,
            educationLevel = edLevel,
            modality = modality,
            pricePerHourCop = price,
            bio = bio,
            documents = docs,
            isApproved = false, // Admin needs to approve
            ratingAverage = 0.0f
        )
        TutorsDatabase.saveUser(context, newUser)
        // Set context user to this registered tutor so they can see pending dashboard
        _currentUser.value = newUser
        
        addSystemNotification(
            "Registro de Tutor en Proceso",
            "Tu perfil ha sido enviado y está en revisión por un administrador. Recibirás un correo pronto.",
            "CONFIRM"
        )
        refreshData()
        return null
    }

    fun logout() {
        _currentUser.value = null
        _bookingStep.value = 0
        _activeBookingTutor.value = null
    }

    fun addSystemNotification(title: String, desc: String, iconType: String) {
        val SimpleDateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeString = SimpleDateFormat.format(Date())
        val notif = AppNotification(
            id = "not_${System.currentTimeMillis()}",
            title = title,
            description = desc,
            iconType = iconType,
            timestamp = "Hoy a las $timeString"
        )
        TutorsDatabase.saveNotification(context, notif)
        refreshData()
    }

    // STUDENT: BOOKING PROGRAMMED FLOWS
    fun startBooking(tutor: User) {
        _activeBookingTutor.value = tutor
        _bookingStep.value = 0
        _selectedBookingDate.value = ""
        _selectedBookingTime.value = ""
    }

    fun setBookingSchedule(date: String, time: String) {
        _selectedBookingDate.value = date
        _selectedBookingTime.value = time
        _bookingStep.value = 1 // Proceed to Pay summary
    }

    fun confirmAndProceedToPayment(sessionId: String?) {
        _paymentSessionId.value = sessionId
        _bookingStep.value = 2 // Proceed to form
    }

    fun createProgrammedSession(): TutoringSession? {
        val tutor = _activeBookingTutor.value ?: return null
        val student = _currentUser.value ?: return null
        
        val price = tutor.pricePerHourCop
        val commission = (price * _commissionRate.value) / 100
        val total = price + commission

        val sessionId = "sess_${System.currentTimeMillis()}"
        val newSession = TutoringSession(
            id = sessionId,
            tutorId = tutor.id,
            studentId = student.id,
            tutorName = tutor.name,
            studentName = student.name,
            subject = tutor.subjects.firstOrNull() ?: "General",
            date = _selectedBookingDate.value,
            timeSlot = _selectedBookingTime.value,
            price = price,
            commission = commission,
            total = total,
            status = SessionStatus.PENDIENTE,
            requestType = RequestType.PROGRAMADA
        )
        TutorsDatabase.saveSession(context, newSession)
        
        addSystemNotification(
            "Tutoría Reservada",
            "Espera de confirmación de ${tutor.name}. El tutor tiene 2h para responder.",
            "REMIND"
        )
        refreshData()
        return newSession
    }

    fun simulateOnlinePayment(cardNumber: String, expiry: String, cvv: String): Boolean {
        // Simple validations
        if (cardNumber.length < 15 || expiry.length < 4 || cvv.length < 3) {
            triggerToast("Formulario de tarjeta inválido")
            return false
        }
        
        val sessId = _paymentSessionId.value
        if (sessId != null) {
            val session = _sessions.value.find { it.id == sessId }
            if (session != null) {
                // Settle payment
                session.status = SessionStatus.CONFIRMADA
                TutorsDatabase.saveSession(context, session)
                
                addSystemNotification(
                    "Pago Confirmado Exitosamente",
                    "Tu pago de $${session.total} COP por la tutoría con ${session.tutorName} ha sido procesado de forma segura.",
                    "PAYMENT"
                )
                refreshData()
                _bookingStep.value = 3 // Success page or complete
                return true
            }
        }
        return false
    }

    // STUDENT: BOOKING ON-DEMAND (BAJO DEMANDA)
    fun startOnDemandRequest(subject: String) {
        val student = _currentUser.value ?: return
        
        _onDemandSearching.value = true
        
        viewModelScope.launch {
            // Simulated spinning for match
            val availableTutorsForSubject = _tutors.value.filter { 
                it.isApproved && it.isAvailableNow && it.subjects.contains(subject) 
            }
            
            delay(3500) // spin countdown
            
            if (availableTutorsForSubject.isNotEmpty()) {
                // Assign first available tutor
                val matchedTutor = availableTutorsForSubject.first()
                
                val price = matchedTutor.pricePerHourCop
                val commission = (price * _commissionRate.value) / 100
                val total = price + commission
                
                val sessionId = "sess_${System.currentTimeMillis()}"
                val newSession = TutoringSession(
                    id = sessionId,
                    tutorId = matchedTutor.id,
                    studentId = student.id,
                    tutorName = matchedTutor.name,
                    studentName = student.name,
                    subject = subject,
                    date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                    timeSlot = "Ahora (" + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) + " - " + 
                               SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(System.currentTimeMillis() + 3600000)) + ")",
                    price = price,
                    commission = commission,
                    total = total,
                    status = SessionStatus.ESPERA_PAGO, // Ready to pay immediately
                    requestType = RequestType.BAJO_DEMANDA
                )
                
                TutorsDatabase.saveSession(context, newSession)
                addSystemNotification(
                    "Tutor Asignado (Bajo Demanda)",
                    "¡Encontramos a ${matchedTutor.name} disponible ahora para $subject! Procede al pago.",
                    "CONFIRM"
                )
                
                // Let other tutors teaching the same subject get a cancelation/disposed demo notice
                availableTutorsForSubject.drop(1).forEach { canceledTutor ->
                    // Just simulated logs or background notifications
                }
                
                _paymentSessionId.value = sessionId
                _activeBookingTutor.value = matchedTutor
                _bookingStep.value = 1 // Go-to details / pay summary immediately
                _onDemandSearching.value = false
            } else {
                _onDemandSearching.value = false
                triggerToast("No hay tutores disponibles en este momento para de $subject")
            }
            refreshData()
        }
    }

    // CANCEL/REFUND FLOWS
    fun cancelSession(sessionId: String) {
        val session = _sessions.value.find { it.id == sessionId }
        if (session != null) {
            val statusBefore = session.status
            session.status = SessionStatus.CANCELADA
            
            // Refund check
            if (statusBefore == SessionStatus.CONFIRMADA) {
                session.status = SessionStatus.REEMBOLSADA
                // Notify refund
                addSystemNotification(
                    "Reembolso Iniciado",
                    "Se ha aprobado la política de reembolso de $${session.total} COP por tu clase de ${session.subject}.",
                    "PAYMENT"
                )
                triggerToast("Tutoría cancelada. Reembolso activado.")
            } else {
                triggerToast("Tutoría cancelada correctamente.")
            }
            
            TutorsDatabase.saveSession(context, session)
            
            // Alert other party
            val studentAlert = _currentUser.value?.role == UserRole.TUTOR
            val oppositeParty = if (studentAlert) session.studentName else session.tutorName
            addSystemNotification(
                "Tuturía Cancelada",
                "La sesión de ${session.subject} ha sido cancelada por el ${if (studentAlert) "Tutor" else "Estudiante"}.",
                "CANCEL"
            )
            refreshData()
        }
    }

    // TUTOR ACTIONS
    fun acceptPendingRequest(sessionId: String, accept: Boolean) {
        val session = _sessions.value.find { it.id == sessionId }
        if (session != null) {
            if (accept) {
                // Aceptada -> Espera pago
                session.status = SessionStatus.ESPERA_PAGO
                addSystemNotification(
                    "Tutor Aceptó Tutoría",
                    "${session.tutorName} aceptó tu solicitud de ${session.subject}. Procede a realizar el pago.",
                    "CONFIRM"
                )
                triggerToast("Solicitud aceptada. Esperando pago del estudiante.")
            } else {
                session.status = SessionStatus.CANCELADA
                addSystemNotification(
                    "Tutor Rechazó Solicitud",
                    "Lamentablemente ${session.tutorName} no puede realizar la tutoría en esta ocasión.",
                    "CANCEL"
                )
                triggerToast("Solicitud rechazada exitosamente.")
            }
            TutorsDatabase.saveSession(context, session)
            refreshData()
        }
    }

    fun toggleAvailability(available: Boolean) {
        val current = _currentUser.value
        if (current != null && current.role == UserRole.TUTOR) {
            val updated = current.copy(isAvailableNow = available)
            TutorsDatabase.saveUser(context, updated)
            _currentUser.value = updated
            refreshData()
            triggerToast(if (available) "Ahora estás en línea para Tutorías Inmediatas" else "Modo de tutoría inmediata apagado")
        }
    }

    fun updateTutorProfile(modality: Modality, price: Int, bio: String, subjects: List<String>) {
        val current = _currentUser.value
        if (current != null && current.role == UserRole.TUTOR) {
            val updated = current.copy(
                modality = modality,
                pricePerHourCop = price,
                bio = bio,
                subjects = subjects
            )
            TutorsDatabase.saveUser(context, updated)
            _currentUser.value = updated
            refreshData()
            triggerToast("Perfil actualizado correctamente")
        }
    }

    fun editAvailabilityCalendar(selectedDate: String, activeSlots: List<String>) {
        // Simulates configuring days
        triggerToast("Calendario guardado para el día $selectedDate")
    }

    fun startVideoSession(sessionId: String) {
        // Tutor initiates lesson -> EN_CURSO
        val session = _sessions.value.find { it.id == sessionId }
        if (session != null) {
            session.status = SessionStatus.EN_CURSO
            TutorsDatabase.saveSession(context, session)
            addSystemNotification(
                "Tutoría en Curso",
                "Tu tutoría de ${session.subject} ha comenzado. Únete haciendo clic en el enlace.",
                "CONFIRM"
            )
            refreshData()
            triggerToast("Sesión iniciada. Abriendo enlace virtual.")
        }
    }

    fun completeVideoSession(sessionId: String) {
        // Session transitions to COMPLETADA
        val session = _sessions.value.find { it.id == sessionId }
        if (session != null) {
            session.status = SessionStatus.COMPLETADA
            TutorsDatabase.saveSession(context, session)
            addSystemNotification(
                "Tutoría Completada",
                "Tu sesión ha terminado. ¡No olvides calificar a tu tutor!",
                "CONFIRM"
            )
            refreshData()
            triggerToast("Sesión completada exitosamente.")
        }
    }

    // RATING & FEEDBACK VALIDATIONS
    fun canReviewSession(session: TutoringSession): Boolean {
        if (session.status != SessionStatus.COMPLETADA) return false
        // Eligible for 72 hours from completion/booking. For simulation, check system time difference
        val limitMs = 72 * 3600000L // 72 hours
        return (System.currentTimeMillis() - session.createdAt) < limitMs
    }

    fun canModifyReview(session: TutoringSession): Boolean {
        // Can edit once within 24h of submitting
        if (session.ratingScore == null) return false
        if (session.ratingModifiedCount >= 1) return false
        val ratingDate = session.ratingDate ?: return false
        
        val limitMs = 24 * 3600000L // 24 hours
        return (System.currentTimeMillis() - ratingDate) < limitMs
    }

    fun submitRating(sessionId: String, score: Int, comment: String): Boolean {
        val session = _sessions.value.find { it.id == sessionId } ?: return false
        
        val isFirst = session.ratingScore == null
        if (!isFirst && !canModifyReview(session)) {
            triggerToast("Ya venció el plazo de modificación o ya lo editaste")
            return false
        }

        if (isFirst) {
            session.ratingScore = score
            session.ratingComment = comment
            session.ratingDate = System.currentTimeMillis()
        } else {
            session.ratingScore = score
            session.ratingComment = comment
            session.ratingModifiedCount += 1
        }
        
        TutorsDatabase.saveSession(context, session)
        
        // Add reviews history item
        val reviewId = "rev_${session.id}"
        val newReview = TutorReview(
            id = reviewId,
            tutorId = session.tutorId,
            studentName = session.studentName,
            stars = score,
            comment = comment,
            date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )
        TutorsDatabase.saveReview(context, newReview)
        
        // Recalculate tutor's rating average
        val tutorId = session.tutorId
        val tutorSessions = _sessions.value.filter { it.tutorId == tutorId && it.ratingScore != null }
        val sum = tutorSessions.sumOf { it.ratingScore!! }
        val avg = if (tutorSessions.isNotEmpty()) sum.toFloat() / tutorSessions.size else 0f
        
        // Save to tutor profile
        TutorsDatabase.getUsers().find { it.id == tutorId }?.let { tutorUser ->
            val updatedTutor = tutorUser.copy(ratingAverage = Math.round(avg * 10f) / 10f)
            TutorsDatabase.saveUser(context, updatedTutor)
        }

        refreshData()
        triggerToast("Calificación enviada con éxito")
        return true
    }

    // ADMIN ACTIONS
    fun approveTutor(tutorId: String, approve: Boolean) {
        val tutor = TutorsDatabase.getUsers().find { it.id == tutorId }
        if (tutor != null) {
            if (approve) {
                val updated = tutor.copy(isApproved = true)
                TutorsDatabase.saveUser(context, updated)
                triggerToast("${tutor.name} aprobado para dictar clases")
            } else {
                // Deny/delete
                // We'll remove profile or keep unapproved
                val updated = tutor.copy(isApproved = false)
                TutorsDatabase.saveUser(context, updated)
                triggerToast("${tutor.name} fue rechazado")
            }
            refreshData()
        }
    }

    fun moderateComment(reviewId: String, action: String) {
        // action: "APPROVE", "DELETE"
        if (action == "DELETE") {
            TutorsDatabase.deleteReview(context, reviewId)
            triggerToast("Comentario eliminado del historial.")
        } else {
            TutorsDatabase.setReviewFlag(context, reviewId, false)
            triggerToast("Comentario aprobado.")
        }
        refreshData()
    }

    fun saveAdminConfig(rate: Int) {
        TutorsDatabase.updateCommission(context, rate)
        _commissionRate.value = rate
        triggerToast("Comisión de la plataforma guardada en $rate%")
    }
}
