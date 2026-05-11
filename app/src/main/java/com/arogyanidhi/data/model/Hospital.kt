package com.arogyanidhi.data.model

data class Hospital(
    val id: String,
    val name: String,
    val district: String,
    val address: String,
    val contactNumber: String,
    val type: HospitalType,
    val schemes: List<String>
)

enum class HospitalType {
    GOVERNMENT,
    PRIVATE
}
