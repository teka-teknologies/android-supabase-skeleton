package com.teka.storemngr.data_layer

data class UserData(
    val userID: Long,
    val password: String,
    val user_name: String,
    val manager_id: String?,
    val loader_id: String?,
    val agent_id: String?,
    val staff_id: Long,
    val branch_id: Long,
    val mobile: String,
    val category: String
)


data class LoggedInUser(
    val id: Int,
    val name: String,
    val email: String?,
    val phone: String,
    val created_at: String,
    val updated_at: String,
    val roles: List<UserRoleDto>
)



data class UserRoleDto(
    val id: Int,
    val name: String,
    val guardName: String,
    val createdAt: String,
    val updatedAt: String,
)