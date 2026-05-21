package com.teka.storemngr.presentation.feature_template

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FeatureDataModel(
    val id: String? = null,
    val name: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)
