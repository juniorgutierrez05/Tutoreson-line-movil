package com.example.model

import java.util.Date

enum class UserRole {
    ESTUDIANTE,
    TUTOR,
    ADMINISTRADOR
}

enum class SessionStatus {
    PENDIENTE,       // Waiting for tutor to accept
    ESPERA_PAGO,     // Tutor accepted, waiting for student payment
    CONFIRMADA,      // Payment successful, future booking
    EN_CURSO,        // Class in session
    COMPLETADA,      // Finished, eligible for rating
    CANCELADA,       // Canceled before starting
    REEMBOLSADA      // Canceled and fee refunded
}

enum class Modality {
    VIRTUAL,
    PRESENCIAL,
    AMBAS
}

enum class RequestType {
    PROGRAMADA,
    BAJO_DEMANDA
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: UserRole,
    val institution: String = "", // for students
    // For tutors
    val subjects: List<String> = emptyList(),
    val educationLevel: String = "",
    val modality: Modality = Modality.AMBAS,
    val pricePerHourCop: Int = 0,
    val bio: String = "",
    val documents: List<String> = emptyList(),
    val ratingAverage: Float = 0f,
    val isApproved: Boolean = false,
    val isAvailableNow: Boolean = false, // on-demand
    val avatarUrl: String = ""
)

data class TutoringSession(
    val id: String,
    val tutorId: String,
    val studentId: String,
    val tutorName: String,
    val studentName: String,
    val subject: String,
    val date: String,             // YYYY-MM-DD
    val timeSlot: String,         // e.g. "10:00 - 11:00"
    val price: Int,               // base price COP
    val commission: Int,          // commission fee COP
    val total: Int,               // price + commission
    var status: SessionStatus,
    val meetUrl: String = "https://meet.google.com/tutoresonline",
    val requestType: RequestType = RequestType.PROGRAMADA,
    val createdAt: Long = System.currentTimeMillis(),
    var ratingScore: Int? = null,
    var ratingComment: String? = null,
    var ratingDate: Long? = null,
    var ratingModifiedCount: Int = 0
)

data class AppNotification(
    val id: String,
    val title: String,
    val description: String,
    val iconType: String, // "CONFIRM", "CANCEL", "REMIND", "PAYMENT"
    val timestamp: String,
    var isRead: Boolean = false
)

data class TutorReview(
    val id: String,
    val tutorId: String,
    val studentName: String,
    val stars: Int,
    val comment: String,
    val date: String,
    var isFlaged: Boolean = false
)
