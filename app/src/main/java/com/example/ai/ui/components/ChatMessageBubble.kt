package com.example.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ai.ui.model.ChatMessage
import com.example.ai.ui.model.Role

@Composable
fun ChatMessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier,
) {
    val isUser = message.role == Role.USER

    val parts = message.content.split("```")

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        parts.forEachIndexed { index, part ->
            val isCode = index % 2 == 1

            val bubbleColor = when {
                isCode -> MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                isUser -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            val textColor = if (isCode)
                MaterialTheme.colorScheme.onPrimary
            else
                MaterialTheme.colorScheme.onSurface

            val bubbleModifier = Modifier
                .padding(vertical = 4.dp)
                .padding(
                    start = if (isUser) 48.dp else 0.dp,
                    end = if (isUser) 0.dp else 48.dp
                )
                .background(bubbleColor, MaterialTheme.shapes.medium)
                .padding(12.dp)

            val cleaned = part.trim()

            if (cleaned.isNotEmpty()) {
                Text(
                    text = cleaned,
                    color = textColor,
                    modifier = bubbleModifier
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChatMessageBubblePreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            ChatMessageBubble(
                message = ChatMessage(
                    role = Role.ASSISTANT,
                    content = "Hello! This is a normal assistant message."
                )
            )
            ChatMessageBubble(
                message = ChatMessage(
                    role = Role.ASSISTANT,
                    content = """
                        Here is a code example:
                        ```
                        kotlin
                        val x = 10
                        println(x)
                        ```
                        Hope that helps!
                    """.trimIndent()
                )
            )
            ChatMessageBubble(
                message = ChatMessage(
                    role = Role.USER,
                    content = "Thanks Mr.Local AI"
                )
            )
        }
    }
}


