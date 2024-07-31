import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.randomchat.R
import com.example.randomchat.Utils
import com.example.randomchat.models.Message
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ChatAdapter(private val Message: MutableList<Message>) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false)
        return ChatViewHolder(view)

    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = Message[position]
        holder.bind(message)
    }

    override fun getItemCount(): Int {
        return Message.size
    }

    fun addMessage(message: Message) {
//        messages.add(message)
//        notifyDataSetChanged()
    }

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val messageTextView: TextView = itemView.findViewById(R.id.messageTextView)
//        private val send: TextView = itemView.findViewById(R.id.send)
//        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        fun bind(message: Message) {
            // Check if the message is sent by the current user
            if (message.senderId == Utils.getCurrentUserId()) {
                // Customize appearance for sent messages
                messageTextView.setBackgroundColor(Color.parseColor("#C8F7D7")) // Example: White text color for sent messages
                messageTextView.setTextColor(Color.BLACK)
                messageTextView.text = message.content
            }
            else{
                messageTextView.setBackgroundColor(Color.WHITE) // Reset to default for received messages
                messageTextView.setTextColor(Color.BLACK)
                messageTextView.text = message.content
            }

        }
    }
}
