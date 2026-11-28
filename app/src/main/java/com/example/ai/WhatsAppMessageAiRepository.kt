package com.example.ai

import android.util.Log
import com.example.model.GeneratedOption
import com.example.model.MessageCategory
import com.example.model.MessageLanguage
import com.example.model.MessageLength
import com.example.model.MessageTone
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "WhatsAppAiRepo"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

class WhatsAppMessageAiRepository {

    private val batchSchema = Schema.obj(
        properties = mapOf(
            "options" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(
                            description = "Etiqueta corta del enfoque (ej. 'Directa', 'Con calidez', 'Creativa')"
                        ),
                        "message" to Schema.string(
                            description = "Texto completo del mensaje listo para enviar por WhatsApp"
                        ),
                        "tip" to Schema.string(
                            description = "Consejo breve de cuándo funciona mejor esta variante"
                        )
                    )
                ),
                description = "Exactamente 3 opciones distintas de mensaje para WhatsApp"
            )
        )
    )

    private val refineSchema = Schema.obj(
        properties = mapOf(
            "label" to Schema.string(
                description = "Etiqueta breve del ajuste aplicado"
            ),
            "message" to Schema.string(
                description = "Mensaje refinado listo para enviar por WhatsApp"
            ),
            "tip" to Schema.string(
                description = "Nota breve sobre el cambio realizado"
            )
        )
    )

    private val batchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.85f
                responseMimeType = "application/json"
                responseSchema = batchSchema
            },
            systemInstruction = content {
                text(
                    "Eres un especialista en comunicación cotidiana, profesional y comercial por WhatsApp. " +
                        "Redactas mensajes naturales, humanos, persuasivos y fáciles de leer en pantalla móvil. " +
                        "Evita sonar robótico o artificial. Nunca incluyas comillas envolventes ni explicaciones fuera del JSON."
                )
            }
        )
    }

    private val refineModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.7f
                responseMimeType = "application/json"
                responseSchema = refineSchema
            },
            systemInstruction = content {
                text(
                    "Eres un editor experto de mensajes de WhatsApp. Ajustas mensajes existentes manteniendo la intención original y un estilo natural."
                )
            }
        )
    }

    suspend fun generateMessages(
        category: MessageCategory,
        tone: MessageTone,
        length: MessageLength,
        language: MessageLanguage,
        recipient: String,
        situation: String,
        receivedMessage: String,
        includeEmojis: Boolean,
        useWhatsAppFormatting: Boolean
    ): List<GeneratedOption> {
        val emojiRule = if (includeEmojis) {
            "Incluye emojis naturales y bien dosificados según el tono (sin saturar)."
        } else {
            "NO uses ningún emoji."
        }
        val formattingRule = if (useWhatsAppFormatting) {
            "Puedes usar formato nativo de WhatsApp (*negrita* para destacar palabras clave o _cursiva_ con moderación)."
        } else {
            "Usa texto plano limpio sin asteriscos ni guiones bajos de formato."
        }
        val recipientLine = if (recipient.isNotBlank()) {
            "Destinatario: $recipient."
        } else {
            "Destinatario: contacto general."
        }
        val receivedLine = if (category == MessageCategory.RESPONDER && receivedMessage.isNotBlank()) {
            "\nMensaje recibido al que hay que responder:\n\"\"\"$receivedMessage\"\"\""
        } else {
            ""
        }

        val prompt = """
            Genera exactamente 3 variaciones distintas de un mensaje para WhatsApp en ${language.aiInstruction}.

            Contexto / Categoría: ${category.label} (${category.description})
            $recipientLine$receivedLine
            Objetivo o qué quiere decir el usuario: "$situation"
            Tono deseado: ${tone.label} — debe sonar ${tone.aiInstruction}.
            Longitud: ${length.label} — ${length.aiInstruction}.
            Reglas de estilo:
            - $emojiRule
            - $formattingRule
            - Usa saltos de línea naturales para facilitar la lectura en WhatsApp.
            - Las 3 opciones deben ofrecer matices realmente distintos (por ejemplo: 1) Natural y clara, 2) Más expresiva o cercana, 3) Original o directa).
            - Cada "label" debe tener máximo 2-3 palabras en español.
            - Cada "tip" debe tener máximo 10 palabras en español.
        """.trimIndent()

        try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                batchModel.generateContent(prompt)
            }
            val rawJson = response.text
                ?: throw IllegalStateException("El modelo devolvió una respuesta vacía.")

            val root = JSONObject(rawJson)
            val optionsArray = root.getJSONArray("options")
            val result = buildList {
                for (i in 0 until optionsArray.length()) {
                    val item = optionsArray.getJSONObject(i)
                    val messageText = item.optString("message").trim()
                    if (messageText.isNotEmpty()) {
                        add(
                            GeneratedOption(
                                id = UUID.randomUUID().toString(),
                                label = item.optString("label", "Opción ${i + 1}").trim(),
                                text = messageText,
                                tip = item.optString("tip", "").trim(),
                                category = category,
                                tone = tone
                            )
                        )
                    }
                }
            }
            if (result.isEmpty()) {
                throw IllegalStateException("No se pudieron extraer opciones de mensaje válidas.")
            }
            return result
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Message generation timed out", e)
            throw IllegalStateException("La generación tardó demasiado. Intenta de nuevo.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI message generation failed", e)
            throw IllegalStateException(
                e.localizedMessage ?: "No se pudo conectar con el servicio de IA."
            )
        }
    }

    suspend fun refineMessage(
        original: GeneratedOption,
        instruction: String,
        language: MessageLanguage
    ): GeneratedOption {
        val prompt = """
            Reescribe este mensaje de WhatsApp en ${language.aiInstruction} aplicando exactamente este ajuste: "$instruction".

            Mensaje original:
            \"\"\"${original.text}\"\"\"

            Mantén la esencia y claridad para enviarlo por WhatsApp.
        """.trimIndent()

        try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                refineModel.generateContent(prompt)
            }
            val rawJson = response.text
                ?: throw IllegalStateException("El modelo devolvió una respuesta vacía.")
            val json = JSONObject(rawJson)
            val refinedText = json.optString("message").trim()
            if (refinedText.isEmpty()) {
                throw IllegalStateException("No se pudo refinar el mensaje.")
            }
            return original.copy(
                label = json.optString("label", instruction).trim().ifEmpty { instruction },
                text = refinedText,
                tip = json.optString("tip", original.tip).trim()
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Message refinement timed out", e)
            throw IllegalStateException("El ajuste tardó demasiado. Intenta de nuevo.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI refinement failed", e)
            throw IllegalStateException(
                e.localizedMessage ?: "No se pudo ajustar el mensaje."
            )
        }
    }
}
