package com.example.data

import com.example.model.MessageCategory
import com.example.model.MessageTone
import com.example.model.TemplateItem

object CuratedTemplates {
    val all: List<TemplateItem> = listOf(
        TemplateItem(
            id = "tpl_late",
            title = "Llegada con retraso",
            category = MessageCategory.LIBRE,
            tone = MessageTone.CERCANO,
            previewText = "¡Hola [Nombre]! Voy saliendo para allá, pero hay bastante tráfico y llegaré unos [15] minutos tarde. ¡Gracias por esperarme!",
            promptHint = "Avisar que llegaré unos 15 minutos tarde por tráfico y agradecer la paciencia"
        ),
        TemplateItem(
            id = "tpl_followup_quote",
            title = "Seguimiento de cotización",
            category = MessageCategory.VENTAS,
            tone = MessageTone.PROFESIONAL,
            previewText = "Hola [Nombre], espero que estés muy bien 😊 Te escribo para confirmar si pudiste revisar la propuesta que te compartí el [día]. Con gusto resuelvo cualquier duda.",
            promptHint = "Hacer seguimiento cordial a una propuesta o cotización enviada hace unos días"
        ),
        TemplateItem(
            id = "tpl_payment_reminder",
            title = "Recordatorio amable de pago",
            category = MessageCategory.VENTAS,
            tone = MessageTone.EMPATICO,
            previewText = "Hola [Nombre], ¡buen día! Paso a recordarte con mucho gusto que la factura #[Número] venció el [fecha]. Si ya realizaste el pago, por favor haz caso omiso. ¡Quedo atento!",
            promptHint = "Recordar de manera muy amable y sin incomodar un pago pendiente"
        ),
        TemplateItem(
            id = "tpl_confirm_meeting",
            title = "Confirmar reunión",
            category = MessageCategory.TRABAJO,
            tone = MessageTone.PROFESIONAL,
            previewText = "Hola [Nombre], te confirmo nuestra reunión para mañana a las [hora]. Si necesitas ajustar algún punto de la agenda antes, avísame con tiempo. ¡Nos vemos!",
            promptHint = "Confirmar asistencia y horario de una reunión laboral para mañana"
        ),
        TemplateItem(
            id = "tpl_decline_plan",
            title = "Rechazar plan con tacto",
            category = MessageCategory.RESPONDER,
            tone = MessageTone.EMPATICO,
            previewText = "¡Mil gracias por invitarme! Me encantaría acompañarlos, pero hoy ya tengo un compromiso previo. Ojalá la pasen increíble y nos pongamos al día muy pronto.",
            promptHint = "Responder rechazando una invitación con cariño y proponiendo verse pronto"
        ),
        TemplateItem(
            id = "tpl_good_morning_love",
            title = "Buenos días especial",
            category = MessageCategory.PAREJA,
            tone = MessageTone.ROMANTICO,
            previewText = "Buenos días, mi amor ☀️ Solo quería desearte un día increíble y recordarte que me encanta compartir la vida contigo. ¡Te mando un abrazo enorme!",
            promptHint = "Dar los buenos días a mi pareja con un mensaje cálido y cariñoso"
        ),
        TemplateItem(
            id = "tpl_apology_late_reply",
            title = "Disculpa por tardar en responder",
            category = MessageCategory.DISCULPA,
            tone = MessageTone.CERCANO,
            previewText = "¡Hola [Nombre]! Perdona la demora en responder, he estado a mil estos días. Ya leí tu mensaje con calma y te cuento...",
            promptHint = "Pedir disculpas por haber tardado varios días en contestar un mensaje"
        ),
        TemplateItem(
            id = "tpl_birthday_wish",
            title = "Felicitación de cumpleaños",
            category = MessageCategory.EVENTO,
            tone = MessageTone.DIVERTIDO,
            previewText = "¡Feliz cumpleaños, [Nombre]! 🎉🎂 Que este nuevo año venga cargado de risas, metas cumplidas y cero lunes pesados. ¡A celebrar en grande!",
            promptHint = "Felicitar a un amigo o amiga por su cumpleaños con alegría y humor"
        ),
        TemplateItem(
            id = "tpl_order_ready",
            title = "Pedido listo para entrega",
            category = MessageCategory.VENTAS,
            tone = MessageTone.DIRECTO,
            previewText = "¡Hola [Nombre]! 📦 Tu pedido ya está listo. Podemos coordinar la entrega hoy entre las [hora inicio] y [hora fin]. ¿Te funciona ese horario?",
            promptHint = "Avisar a un cliente que su pedido está listo y coordinar horario de entrega"
        ),
        TemplateItem(
            id = "tpl_day_off",
            title = "Solicitar día libre",
            category = MessageCategory.TRABAJO,
            tone = MessageTone.PROFESIONAL,
            previewText = "Hola [Nombre], espero que tengas excelente día. Quería solicitar permiso para tomar el próximo [fecha] como día libre por un asunto personal. Dejaré mis pendientes cubiertos con anticipación.",
            promptHint = "Pedir un día libre en el trabajo con respeto asegurando que los pendientes quedarán cubiertos"
        )
    )
}
