package com.opensociety.sparrow.profile
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.opensociety.sparrow.databinding.ItemConnectionBinding
import com.squareup.picasso.Picasso

class ConnectionAdapter : RecyclerView.Adapter<ConnectionAdapter.ConnectionViewHolder>() {
    private val connections = mutableListOf<Connection>()

    fun submitList(newConnections: List<Connection>) {
        connections.clear()
        connections.addAll(newConnections)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConnectionViewHolder {
        val binding = ItemConnectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ConnectionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ConnectionViewHolder, position: Int) {
        holder.bind(connections[position])
    }

    override fun getItemCount(): Int = connections.size

    class ConnectionViewHolder(private val binding: ItemConnectionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(connection: Connection) {
            binding.username.text = connection.by.name
            Picasso.get().load(connection.by.mainPhotoUrl).into(binding.userImage)
        }
    }
}


