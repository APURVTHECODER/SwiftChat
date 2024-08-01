package com.example.randomchat.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.randomchat.Utils
import com.example.randomchat.databinding.ItemViewOrdersBinding
import com.example.randomchat.models.UserList

class SavedUserListAdapter(
    private val context: Context,
    private val onOrderItemViewClicked: (UserList) -> Unit,
    private val onItemLongClicked: (String,String) -> Unit
) : RecyclerView.Adapter<SavedUserListAdapter.UserViewHolder>() {

    class UserViewHolder(val binding: ItemViewOrdersBinding) : RecyclerView.ViewHolder(binding.root)

    private val diffUtil = object : DiffUtil.ItemCallback<UserList>() {
        override fun areItemsTheSame(oldItem: UserList, newItem: UserList): Boolean {
            return oldItem.uid == newItem.uid
        }

        override fun areContentsTheSame(oldItem: UserList, newItem: UserList): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffUtil)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        return UserViewHolder(
            ItemViewOrdersBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = differ.currentList[position]
        holder.binding.apply {
            name.text = user.username?.uppercase()
            tvOrderStatus.text = if (user.status.toString().uppercase() == "TRUE") {
                "ONLINE"
            } else {
                "OFFLINE"
            }
            status.visibility = if (user.status.toString().uppercase() == "TRUE") {
                View.GONE
            } else {
                View.VISIBLE
            }
            if (user.lastseen.isNullOrEmpty() || user.lastseen == "null") {
                status.visibility = View.GONE
            } else {
                val time = try {
                    Utils.getTimeAgo(user.lastseen.toLong())
                } catch (e: NumberFormatException) {
                    // Handle the case where user.lastseen is not a valid Long
                    ""
                }
                status.text = time
            }
        }
        holder.itemView.setOnClickListener {
            onOrderItemViewClicked(user)
        }
        holder.itemView.setOnLongClickListener(){
            val rev = Utils.getCurrentUserId()+user.uid
            onItemLongClicked(user.uid+Utils.getCurrentUserId(),rev)
            true
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }
}
