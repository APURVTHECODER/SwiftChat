package com.example.randomchat.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.example.randomchat.Utils
import com.example.randomchat.databinding.ItemViewLockBinding
import com.example.randomchat.databinding.ItemViewOrdersBinding
import com.example.randomchat.models.UserList
//, val onOrderItemViewClicked: (UserList) -> Unit
class UserAdpater(val context: Context) :RecyclerView.Adapter<UserAdpater.UserViewHolder>(){
    class UserViewHolder(val binding: ItemViewLockBinding) : ViewHolder(binding.root) {

    }
    val diffUtil = object : DiffUtil.ItemCallback<UserList>(){
        override fun areItemsTheSame(oldItem: UserList, newItem: UserList): Boolean {
            return oldItem.uid==newItem.uid
        }

        override fun areContentsTheSame(oldItem: UserList, newItem: UserList): Boolean {
            return oldItem == newItem
        }


    }
    val differ = AsyncListDiffer(this , diffUtil)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserAdpater.UserViewHolder {
        return UserViewHolder(ItemViewLockBinding.inflate(LayoutInflater.from(parent.context),parent,false))
    }

    override fun onBindViewHolder(holder: UserAdpater.UserViewHolder, position: Int) {
        val order = differ.currentList[position]
        holder.binding.apply {
            name.text = order.username.toString().uppercase()
            if(order.status.toString().uppercase()=="TRUE"){
                tvOrderStatus.text = "ONLINE"
            }
            else{
                tvOrderStatus.text = "OFFLINE"
                status.visibility = View.VISIBLE
            }
            if (order.lastseen == null || order.lastseen == "null") {
                status.visibility = View.GONE
            } else {
                val time = try {
                    Utils.getTimeAgo(order.lastseen.toLong())
                } catch (e: NumberFormatException) {
                    // Handle the case where order.lastseen is not a valid Long
                    // You might want to log an error or do some fallback action
                    ""
                }
                status.text = time
            }



        }
//        holder.itemView.setOnClickListener{
//            onOrderItemViewClicked(order)
//        }

    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

}