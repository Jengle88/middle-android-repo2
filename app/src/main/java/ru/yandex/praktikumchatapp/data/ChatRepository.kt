package ru.yandex.praktikumchatapp.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.retryWhen

class ChatRepository(
    private val api: ChatApi = ChatApi()
) {

    fun getReplyMessage(): Flow<String> {
        var currentDelay = 1_000L

        return api.getReply()
            .retryWhen { cause, attempt ->
                currentDelay = if (attempt == 0L) {
                    1_000L
                } else {
                    (currentDelay * DELAY_FACTOR).toLong()
                }
                if (cause is Exception) {
                    delay(currentDelay)
                    true
                } else {
                    false
                }
            }
    }

    private companion object {
        private const val DELAY_FACTOR = 1.2f
    }
}