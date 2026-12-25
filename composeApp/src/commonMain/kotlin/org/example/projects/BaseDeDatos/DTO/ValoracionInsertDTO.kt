package org.example.projects.BaseDeDatos.DTO

import kotlinx.serialization.Serializable

@Serializable
data class ValoracionInsertDTO (
    val valoracion : Int,
    val comentario:String
)