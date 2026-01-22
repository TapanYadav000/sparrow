package com.opensociety.sparrow.chats

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.R

class ImageGridAdapter(
    private val context: Context,
    private val imageUrls: List<String>,
    private val imageClickListener: (String) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = imageUrls.size

    override fun getItem(position: Int): Any = imageUrls[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_image_grid, parent, false)
        val imageView: ImageView = view.findViewById(R.id.grid_image_view)

        Glide.with(context).load(imageUrls[position]).into(imageView)

        imageView.setOnClickListener {
            imageClickListener(imageUrls[position])
        }

        return view
    }
}
