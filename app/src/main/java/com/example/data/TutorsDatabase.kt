package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.*
import com.example.ui.theme.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object TutorsDatabase {
    private const val PREFS_NAME = "tutores_online_prefs"
    private const val KEY_USERS = "users_list"
    private const val KEY_SESSIONS = "sessions_list"
    private const val KEY_NOTIFICATIONS = "notifications_list"
    private const val KEY_REVIEWS = "reviews_list"
    private const val KEY_COMMISSION = "commission_rate"
    
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    
    // In-memory active structures
    private val _users = mutableListOf<User>()
    private val _sessions = mutableListOf<TutoringSession>()
    private val _notifications = mutableListOf<AppNotification>()
    private val _reviews = mutableListOf<TutorReview>()
    var commissionRate: Int = 10 // defaults to 10%

    val availableSubjects = listOf(
        "Matemáticas", "Cálculo", "Álgebra", "Física", "Química", 
        "Programación", "Python", "Java", "Inglés", "Redacción", 
        "Estadística", "Economía", "Contabilidad", "Redes", "Bases de Datos"
    )

    fun initialize(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        
        commissionRate = prefs.getInt(KEY_COMMISSION, 10)
        
        // Try parsing users
        val usersJson = prefs.getString(KEY_USERS, null)
        if (usersJson != null) {
            try {
                val type = Types.newParameterizedType(List::class.java, User::class.java)
                val adapter = moshi.adapter<List<User>>(type)
                val loaded = adapter.fromJson(usersJson)
                if (loaded != null && loaded.isNotEmpty()) {
                    _users.clear()
                    _users.addAll(loaded)
                } else {
                    prepopulateUsers()
                }
            } catch (e: Exception) {
                prepopulateUsers()
            }
        } else {
            prepopulateUsers()
        }

        // Try parsing sessions
        val sessionsJson = prefs.getString(KEY_SESSIONS, null)
        if (sessionsJson != null) {
            try {
                val type = Types.newParameterizedType(List::class.java, TutoringSession::class.java)
                val adapter = moshi.adapter<List<TutoringSession>>(type)
                val loaded = adapter.fromJson(sessionsJson)
                if (loaded != null) {
                    _sessions.clear()
                    _sessions.addAll(loaded)
                } else {
                    prepopulateSessions()
                }
            } catch (e: Exception) {
                prepopulateSessions()
            }
        } else {
            prepopulateSessions()
        }

        // Try parsing notifications
        val notifJson = prefs.getString(KEY_NOTIFICATIONS, null)
        if (notifJson != null) {
            try {
                val type = Types.newParameterizedType(List::class.java, AppNotification::class.java)
                val adapter = moshi.adapter<List<AppNotification>>(type)
                val loaded = adapter.fromJson(notifJson)
                if (loaded != null) {
                    _notifications.clear()
                    _notifications.addAll(loaded)
                } else {
                    prepopulateNotifications()
                }
            } catch (e: Exception) {
                prepopulateNotifications()
            }
        } else {
            prepopulateNotifications()
        }

        // Try parsing reviews
        val reviewsJson = prefs.getString(KEY_REVIEWS, null)
        if (reviewsJson != null) {
            try {
                val type = Types.newParameterizedType(List::class.java, TutorReview::class.java)
                val adapter = moshi.adapter<List<TutorReview>>(type)
                val loaded = adapter.fromJson(reviewsJson)
                if (loaded != null) {
                    _reviews.clear()
                    _reviews.addAll(loaded)
                } else {
                    prepopulateReviews()
                }
            } catch (e: Exception) {
                prepopulateReviews()
            }
        } else {
            prepopulateReviews()
        }
        
        saveAll(prefs)
    }

    private fun prepopulateUsers() {
        _users.clear()
        
        // Student Alejandro
        _users.add(
            User(
                id = "std_alejandro",
                name = "Alejandro Gutiérrez",
                email = "alejandro@cul.edu.co",
                passwordHash = "Test1234", // Simple hash
                role = UserRole.ESTUDIANTE,
                institution = "Universidad de la Costa"
            )
        )
        
        // Tutors
        _users.add(
            User(
                id = "tut_carlos",
                name = "Carlos Mendoza",
                email = "carlos.tutor@gmail.com",
                passwordHash = "Test1234",
                role = UserRole.TUTOR,
                subjects = listOf("Matemáticas", "Cálculo", "Álgebra"),
                educationLevel = "Licenciado en Matemáticas",
                modality = Modality.AMBAS,
                pricePerHourCop = 35000,
                bio = "Apasionado por la enseñanza del cálculo diferencial e integral. Más de 10 años de experiencia simplificando conceptos difíciles.",
                ratingAverage = 4.8f,
                isApproved = true,
                isAvailableNow = true
            )
        )
        
        _users.add(
            User(
                id = "tut_laura",
                name = "Laura Jiménez",
                email = "laura.tutor@gmail.com",
                passwordHash = "Test1234",
                role = UserRole.TUTOR,
                subjects = listOf("Programación", "Python", "Java", "Bases de Datos"),
                educationLevel = "Ingeniera de Sistemas",
                modality = Modality.VIRTUAL,
                pricePerHourCop = 40000,
                bio = "Desarrolladora senior de software con amor por guiar a estudiantes a descubrir el fascinante mundo del código y del álgebra.",
                ratingAverage = 4.9f,
                isApproved = true,
                isAvailableNow = true
            )
        )
        
        _users.add(
            User(
                id = "tut_diego",
                name = "Diego Torres",
                email = "diego.tutor@gmail.com",
                passwordHash = "Test1234",
                role = UserRole.TUTOR,
                subjects = listOf("Física", "Electrónica"),
                educationLevel = "Magíster en Física Aplicada",
                modality = Modality.PRESENCIAL,
                pricePerHourCop = 30000,
                bio = "Enfoque práctico en física mecánica y cuántica. Te ayudo a aprobar tus laboratorios y entender el porqué de las fórmulas.",
                ratingAverage = 4.5f,
                isApproved = true,
                isAvailableNow = false
            )
        )

        _users.add(
            User(
                id = "tut_ana",
                name = "Ana Ruiz",
                email = "ana.tutor@gmail.com",
                passwordHash = "Test1234",
                role = UserRole.TUTOR,
                subjects = listOf("Inglés", "Redacción"),
                educationLevel = "Traductora Profesional",
                modality = Modality.AMBAS,
                pricePerHourCop = 25000,
                bio = "Clases conversacionales y corrección de estilo para ensayos universitarios. TOEFL prep y redacción académica.",
                ratingAverage = 4.7f,
                isApproved = true,
                isAvailableNow = true
            )
        )

        // Pending Tutor (for admin checklist demo)
        _users.add(
            User(
                id = "tut_fernando",
                name = "Fernando Ramos",
                email = "fernando.tutor@gmail.com",
                passwordHash = "Test1234",
                role = UserRole.TUTOR,
                subjects = listOf("Química", "Bioquímica"),
                educationLevel = "Químico Puro",
                modality = Modality.VIRTUAL,
                pricePerHourCop = 32000,
                bio = "Especialista en balanceo de ecuaciones y química orgánica para medicina e ingeniería.",
                ratingAverage = 0.0f,
                isApproved = false,
                isAvailableNow = false,
                documents = listOf("titulo_universitario_fernando.pdf", "hv_fernando.pdf")
            )
        )

        // Administrator
        _users.add(
            User(
                id = "admin_jose",
                name = "Administrador Sistema",
                email = "admin@tutoresonline.com",
                passwordHash = "Admin1234",
                role = UserRole.ADMINISTRADOR
            )
        )
    }

    private fun prepopulateSessions() {
        _sessions.clear()
        
        // Preload some past completed tutoring sessions for dashboards and reports
        _sessions.add(
            TutoringSession(
                id = "sess_001",
                tutorId = "tut_laura",
                studentId = "std_alejandro",
                tutorName = "Laura Jiménez",
                studentName = "Alejandro Gutiérrez",
                subject = "Programación",
                date = "2026-05-23",
                timeSlot = "14:00 - 15:00",
                price = 40000,
                commission = 4000,
                total = 44000,
                status = SessionStatus.COMPLETADA,
                requestType = RequestType.PROGRAMADA,
                ratingScore = 5,
                ratingComment = "Excelente clase de bases de datos y Python. La tutora explica con mucha paciencia.",
                ratingDate = System.currentTimeMillis() - 86400000 * 2 // 2 days ago
            )
        )

        _sessions.add(
            TutoringSession(
                id = "sess_002",
                tutorId = "tut_carlos",
                studentId = "std_alejandro",
                tutorName = "Carlos Mendoza",
                studentName = "Alejandro Gutiérrez",
                subject = "Cálculo",
                date = "2026-05-24",
                timeSlot = "09:00 - 10:00",
                price = 35000,
                commission = 3500,
                total = 38500,
                status = SessionStatus.COMPLETADA,
                requestType = RequestType.BAJO_DEMANDA,
                ratingScore = 4,
                ratingComment = "Muy puntual. Entendí límites finalmente.",
                ratingDate = System.currentTimeMillis() - 86400000 // 1 day ago
            )
        )

        _sessions.add(
            TutoringSession(
                id = "sess_003",
                tutorId = "tut_diego",
                studentId = "std_alejandro",
                tutorName = "Diego Torres",
                studentName = "Alejandro Gutiérrez",
                subject = "Física",
                date = "2026-05-26", // Today
                timeSlot = "16:00 - 17:00",
                price = 30000,
                commission = 3000,
                total = 33000,
                status = SessionStatus.CONFIRMADA,
                requestType = RequestType.PROGRAMADA
            )
        )
        
        // A pending reservation request to show countdown & green/red actions
        _sessions.add(
            TutoringSession(
                id = "sess_004",
                tutorId = "tut_laura",
                studentId = "std_alejandro",
                tutorName = "Laura Jiménez",
                studentName = "Alejandro Gutiérrez",
                subject = "Java",
                date = "2026-05-27", // Tomorrow
                timeSlot = "11:00 - 12:00",
                price = 40000,
                commission = 4000,
                total = 44000,
                status = SessionStatus.PENDIENTE,
                requestType = RequestType.PROGRAMADA,
                createdAt = System.currentTimeMillis() - 600000 // Created 10 min ago, has 2 hours max
            )
        )
    }

    private fun prepopulateNotifications() {
        _notifications.clear()
        _notifications.add(
            AppNotification(
                id = "not_1",
                title = "Tutoría Reservada Exitosamente",
                description = "Tu tutoría con Laura Jiménez de Programación ha sido guardada. Esperando aceptación.",
                iconType = "REMIND",
                timestamp = "Hace 10 min"
            )
        )
        _notifications.add(
            AppNotification(
                id = "not_2",
                title = "Pago Confirmado",
                description = "El pago de la tutoría de Cálculo con Carlos Mendoza por valor de $38.500 COP fue exitoso.",
                iconType = "PAYMENT",
                timestamp = "Ayer"
            )
        )
        _notifications.add(
            AppNotification(
                id = "not_3",
                title = "Clase Completada",
                description = "Tu sesión de Cálculo ha terminado. Califica el desempeño de tu tutor ahora.",
                iconType = "CONFIRM",
                timestamp = "Ayer"
            )
        )
    }

    private fun prepopulateReviews() {
        _reviews.clear()
        _reviews.add(
            TutorReview(
                id = "rev_1",
                tutorId = "tut_laura",
                studentName = "Alejandro Gutiérrez",
                stars = 5,
                comment = "Excelente clase de bases de datos y Python. La tutora explica con mucha paciencia.",
                date = "2026-05-23"
            )
        )
        _reviews.add(
            TutorReview(
                id = "rev_2",
                tutorId = "tut_carlos",
                studentName = "Alejandro Gutiérrez",
                stars = 4,
                comment = "Muy puntual. Entendí límites finalmente.",
                date = "2026-05-24"
            )
        )
        _reviews.add(
            TutorReview(
                id = "rev_3",
                tutorId = "tut_laura",
                studentName = "Sofía Martínez",
                stars = 5,
                comment = "¡La mejor programadora! Sabe muchísimo y tiene talleres fantásticos.",
                date = "2026-05-20"
            )
        )
    }

    // Database Actions
    fun getUsers(): List<User> = _users.toList()
    fun getSessions(): List<TutoringSession> = _sessions.toList()
    fun getNotifications(): List<AppNotification> = _notifications.toList()
    fun getReviews(): List<TutorReview> = _reviews.toList()

    fun saveUser(context: Context, user: User) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _users.removeAll { it.id == user.id || it.email.lowercase() == user.email.lowercase() }
        _users.add(user)
        saveAll(prefs)
    }

    fun saveSession(context: Context, session: TutoringSession) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _sessions.removeAll { it.id == session.id }
        _sessions.add(session)
        saveAll(prefs)
    }

    fun removeSession(context: Context, sessionId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _sessions.removeAll { it.id == sessionId }
        saveAll(prefs)
    }

    fun saveNotification(context: Context, notif: AppNotification) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _notifications.add(0, notif) // Always at the top
        saveAll(prefs)
    }

    fun saveReview(context: Context, review: TutorReview) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _reviews.removeAll { it.id == review.id }
        _reviews.add(review)
        saveAll(prefs)
    }

    fun updateCommission(context: Context, rate: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        commissionRate = rate
        prefs.edit().putInt(KEY_COMMISSION, rate).apply()
    }

    // Marks a review / comment as flagged or moderates it
    fun deleteReview(context: Context, reviewId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _reviews.removeAll { it.id == reviewId }
        saveAll(prefs)
    }

    fun setReviewFlag(context: Context, reviewId: String, flagged: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _reviews.find { it.id == reviewId }?.isFlaged = flagged
        saveAll(prefs)
    }

    fun markNotificationsAsRead(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _notifications.forEach { it.isRead = true }
        saveAll(prefs)
    }

    private fun saveAll(prefs: SharedPreferences) {
        val editor = prefs.edit()
        
        // Serialize users
        val usersType = Types.newParameterizedType(List::class.java, User::class.java)
        val usersAdapter = moshi.adapter<List<User>>(usersType)
        editor.putString(KEY_USERS, usersAdapter.toJson(_users))
        
        // Serialize sessions
        val sessionsType = Types.newParameterizedType(List::class.java, TutoringSession::class.java)
        val sessionsAdapter = moshi.adapter<List<TutoringSession>>(sessionsType)
        editor.putString(KEY_SESSIONS, sessionsAdapter.toJson(_sessions))

        // Serialize notifications
        val notifType = Types.newParameterizedType(List::class.java, AppNotification::class.java)
        val notifAdapter = moshi.adapter<List<AppNotification>>(notifType)
        editor.putString(KEY_NOTIFICATIONS, notifAdapter.toJson(_notifications))

        // Serialize reviews
        val reviewsType = Types.newParameterizedType(List::class.java, TutorReview::class.java)
        val reviewsAdapter = moshi.adapter<List<TutorReview>>(reviewsType)
        editor.putString(KEY_REVIEWS, reviewsAdapter.toJson(_reviews))

        editor.apply()
    }
}
