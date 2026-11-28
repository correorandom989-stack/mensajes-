package com.example.model

enum class MessageCategory(
    val label: String,
    val description: String,
    val quickStarters: List<String>
) {
    LIBRE(
        label = "Libre",
        description = "Cualquier situación",
        quickStarters = listOf(
            "Avisar que llego 15 min tarde por tráfico",
            "Reagendar nuestra reunión para mañana por la tarde",
            "Preguntar cómo salió todo hoy con mucho tacto"
        )
    ),
    RESPONDER(
        label = "Responder",
        description = "Contestar un chat",
        quickStarters = listOf(
            "Decir que no puedo ir, pero agradecer la invitación",
            "Aceptar la propuesta pidiendo confirmar la hora",
            "Responder amablemente que lo reviso y confirmo luego"
        )
    ),
    TRABAJO(
        label = "Trabajo",
        description = "Jefes y colegas",
        quickStarters = listOf(
            "Pedir un día libre con antelación de forma profesional",
            "Enviar un avance del proyecto y pedir feedback",
            "Confirmar asistencia a la videollamada de mañana"
        )
    ),
    VENTAS(
        label = "Ventas",
        description = "Clientes y cobros",
        quickStarters = listOf(
            "Recordar un pago pendiente de forma cordial",
            "Hacer seguimiento a una cotización enviada hace 3 días",
            "Confirmar pedido recibido y fecha estimada de envío"
        )
    ),
    PAREJA(
        label = "Pareja",
        description = "Detalles y cariño",
        quickStarters = listOf(
            "Dar los buenos días con un mensaje especial",
            "Invitar a una cena sorpresa este viernes",
            "Recordarle cuánto aprecio su apoyo esta semana"
        )
    ),
    DISCULPA(
        label = "Disculpa",
        description = "Pedir perdón",
        quickStarters = listOf(
            "Disculparme por haber tardado en responder",
            "Pedir perdón por cancelar planes a última hora",
            "Reconocer un error en el trabajo y proponer solución"
        )
    ),
    EVENTO(
        label = "Celebrar",
        description = "Cumpleaños y eventos",
        quickStarters = listOf(
            "Felicitar por cumpleaños con un toque original",
            "Invitar a una reunión en casa este sábado",
            "Felicitar por un ascenso o nuevo logro"
        )
    )
}

enum class MessageTone(
    val label: String,
    val aiInstruction: String
) {
    CERCANO("Cercano", "cálido, natural y amigable, como hablaría alguien de confianza"),
    PROFESIONAL("Profesional", "educado, claro, respetuoso y bien redactado"),
    DIVERTIDO("Divertido", "ingenioso, simpático y con un toque de humor ligero"),
    ROMANTICO("Romántico", "cariñoso, sincero, dulce y emotivo sin sonar exagerado"),
    DIRECTO("Directo", "conciso, práctico y al grano sin rodeos innecesarios"),
    EMPATICO("Empático", "comprensivo, amable, cuidadoso y lleno de tacto")
}

enum class MessageLength(
    val label: String,
    val aiInstruction: String
) {
    CORTO("Corto", "muy breve, 1 o 2 frases directas ideales para leer de un vistazo"),
    MEDIO("Medio", "equilibrado, 2 a 4 frases claras y naturales"),
    DETALLADO("Detallado", "completo y bien desarrollado, entre 4 y 6 frases organizadas")
}

enum class MessageLanguage(
    val label: String,
    val aiInstruction: String
) {
    ESPANOL("Español", "español natural y actual"),
    INGLES("Inglés", "natural conversational English")
}

data class GeneratedOption(
    val id: String,
    val label: String,
    val text: String,
    val tip: String,
    val category: MessageCategory,
    val tone: MessageTone
)

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data object Loading : GenerationUiState
    data class Success(val options: List<GeneratedOption>) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

data class TemplateItem(
    val id: String,
    val title: String,
    val category: MessageCategory,
    val tone: MessageTone,
    val previewText: String,
    val promptHint: String
)
