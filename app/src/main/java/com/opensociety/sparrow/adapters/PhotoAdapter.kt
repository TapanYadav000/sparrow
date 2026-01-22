package com.opensociety.sparrow.adapters

import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.opensociety.sparrow.Models.Post
import com.opensociety.sparrow.R

class PhotoAdapter(private val photoList: MutableList<ContactsContract.CommonDataKinds.Photo>) : RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.fragment_profile, parent, false)
        return PhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val photo = photoList[position]
        // Bind your photo data to the view here
        // For example, using Picasso to load images
//        Picasso.get().load(photo.postUrl).into(holder.imageView)
    }

    override fun getItemCount(): Int = photoList.size

    fun updatePhotos(newPhotos: List<Post>) {
        photoList.clear()
//        photoList.addAll(newPhotos)
        notifyDataSetChanged()
    }

    class PhotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.viewPager)
    }
}
