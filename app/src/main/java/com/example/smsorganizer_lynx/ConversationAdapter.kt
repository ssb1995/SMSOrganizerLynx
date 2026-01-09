package com.example.smsorganizer_lynx

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class ConversationAdapter(
    private val conversations: List<Conversation>,
    private val allSmsMap: Map<String, List<SmsData>> // Pass the full map for click handling
) : RecyclerView.Adapter<ConversationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val profileImage: ImageView = view.findViewById(R.id.imageViewProfile)
        val sender: TextView = view.findViewById(R.id.textViewSender)
        val lastMessage: TextView = view.findViewById(R.id.textViewLastMessage)
        val timestamp: TextView = view.findViewById(R.id.textViewTimestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_conversation_header, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val conversation = conversations[position]

        holder.sender.text = conversation.sender
        holder.lastMessage.text = conversation.lastMessagePreview

        // Format and set the timestamp
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        holder.timestamp.text = sdf.format(Date(conversation.lastMessageTimestamp))

        // TODO: For profile pics, you would set a real image here based on the sender
        // holder.profileImage.setImageResource(...)

        // Set the click listener to open the detail view
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ConversationDetailActivity::class.java).apply {
                putExtra("SENDER_ADDRESS", conversation.sender)
                // Pass the full list of messages for this sender
                putExtra("MESSAGES", ArrayList(allSmsMap[conversation.sender]))
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = conversations.size
}
