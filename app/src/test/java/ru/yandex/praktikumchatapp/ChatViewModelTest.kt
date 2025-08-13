import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import ru.yandex.praktikumchatapp.presentation.ChatViewModel
import ru.yandex.praktikumchatapp.presentation.Message

@ExperimentalCoroutinesApi
class ChatViewModelTest {

    private var testDispatcher: TestDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: ChatViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ChatViewModel(isWithReplies = false)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `send message should update messages with MyMessage`() = runTest {
        val message = Message.MyMessage("TestMessage")
        viewModel.sendMyMessage(message.text)

        assert(viewModel.messages.value.size == 1) {
            "Message size did not increase after sending a message"
        }
        assert(with(viewModel.messages.value.lastOrNull()) { this is Message.MyMessage && this.text == message.text }) {
            "Message not found in the list"
        }
    }

    @Test
    fun testReceiveMessage_concurrentMessages() = runTest {
        val messagesToSend = (1..100).map { Message.MyMessage("Message $it") }

        messagesToSend.map { message ->
            launch(UnconfinedTestDispatcher()) {
                viewModel.sendMyMessage(message.text)
            }
        }.joinAll()
        val currentMessagesState = viewModel.messages.value

        assert(currentMessagesState.size == messagesToSend.size) {
            "Expected ${messagesToSend.size} messages, but found ${currentMessagesState.size}"
        }
        messagesToSend.zip(currentMessagesState).forEach { (messageToSend, sentMessage) ->
            assert(messageToSend == sentMessage) {
                "Message $messageToSend not found at expected position"
            }
        }
    }
}