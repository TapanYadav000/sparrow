package com.opensociety.sparrow.communitypost

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.databinding.ItemCommentBinding


class CommentAdapter( val comments: MutableList<Comment>,
                      private val onReplyClick: (String, String) -> Unit,
                      private val onViewRepliesClick: (Comment) -> Unit) :
    RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    class CommentViewHolder(val binding: ItemCommentBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(comment: Comment) {
            Log.d("CommentAdapter", "Binding comment: $comment")
            binding.textUsername.text = comment.user.username
            binding.textComment.text = comment.text
            binding.replyingTo.text = "Replying to @${comment.replies.toString()}"
            Log.d("CommentAdapter", "replies: ${comment.replies}")
            Glide.with(binding.imageProfile.context)
                .load(comment.user.mainPhotoUrl)
                .circleCrop()
                .into(binding.imageProfile)
            // Show "View replies" if there are replies
            // Load profile image
            Glide.with(binding.imageProfile.context)
                .load(comment.user.mainPhotoUrl)
                .circleCrop()
                .into(binding.imageProfile)


            // If it's a reply, indent it and hide extra UI
            if (comment.isReply) {
                val params = binding.root.layoutParams as ViewGroup.MarginLayoutParams
                params.marginStart = 64
                binding.root.layoutParams = params

                binding.textViewReplies.visibility = View.GONE
                binding.buttonReply.visibility = View.GONE
                binding.replyingTo.visibility = View.GONE
            } else {
                val params = binding.root.layoutParams as ViewGroup.MarginLayoutParams
                params.marginStart = 0
                binding.root.layoutParams = params

                if (comment.repliesCount > 0) {
                    binding.textViewReplies.visibility = View.VISIBLE
                    binding.textViewReplies.text = "View ${comment.repliesCount} replies"
                } else {
                    binding.textViewReplies.visibility = View.GONE
                }

                binding.buttonReply.visibility = View.VISIBLE
                binding.replyingTo.visibility = View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding = ItemCommentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        Log.d("CommentAdapter", "Binding comment at position $position: ${comments[position]}")
        val comment = comments[position]
        holder.bind(comment)

        holder.binding.buttonReply.setOnClickListener {
            comment.user.username?.let { it1 -> onReplyClick(it1, comment._id) }
        }


        holder.binding.textViewReplies.setOnClickListener {
            val currentComment = comments[holder.adapterPosition]
            val insertPosition = holder.adapterPosition + 1

            if (!currentComment.isRepliesVisible) {
                // Show replies
                val replyModels = currentComment.replies.map { reply ->
                    Comment(
                        _id = "",
                        postId = currentComment.postId,
                        userId = currentComment.userId,
                        text = reply.content,
                        likes = reply.likes,
                        repliesCount = 0,
                        replies = mutableListOf(),
                        createdAt = reply.createdAt,
                        user = User(
                            id = "",
                            username = reply.user?.username ?: "Unknown",
                            name = reply.user?.name ?: "Unknown",
                            mainPhotoUrl = "" // Optional: update if available
                        ),
                        isRepliesVisible = false,
                        isReply = true
                    )
                }

                comments.addAll(insertPosition, replyModels)
                notifyItemRangeInserted(insertPosition, replyModels.size)
            } else {
                // Hide replies
                val repliesCount = currentComment.replies.size
                comments.subList(insertPosition, insertPosition + repliesCount).clear()
                notifyItemRangeRemoved(insertPosition, repliesCount)
            }

            currentComment.isRepliesVisible = !currentComment.isRepliesVisible
            notifyItemChanged(holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = comments.size

    fun updateComments(newComments: List<Comment>) {
        Log.d("CommentAdapter", "Updating comments: $newComments")
        comments.clear()
        comments.addAll(newComments)
        notifyDataSetChanged()  // Notify the adapter that data has changed
    }
}
