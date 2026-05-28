package com.example.lacafeteriaa

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.lacafeteriaa.database.DatabaseHelper
import com.google.android.material.button.MaterialButton

class FeedbackFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var selectedEmoji: String
    private lateinit var etComment: EditText
    private lateinit var btnSubmitFeedback: MaterialButton
    private lateinit var emojiList: List<TextView>
    private lateinit var emojiLabels: List<TextView>

    private val emojiNames = listOf("Angry", "Sad", "Neutral", "Happy", "Excellent")
    private val emojis = listOf("😡", "😞", "😐", "😊", "😍")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_feedback, container, false)

        dbHelper = DatabaseHelper(requireContext())
        etComment = view.findViewById(R.id.etComment)
        btnSubmitFeedback = view.findViewById(R.id.btnSubmitFeedback)

        // Mapping emojis and labels
        emojiList = listOf(
            view.findViewById(R.id.emoji1),
            view.findViewById(R.id.emoji2),
            view.findViewById(R.id.emoji3),
            view.findViewById(R.id.emoji4),
            view.findViewById(R.id.emoji5)
        )

        emojiLabels = listOf(
            view.findViewById(R.id.tvEmoji1),
            view.findViewById(R.id.tvEmoji2),
            view.findViewById(R.id.tvEmoji3),
            view.findViewById(R.id.tvEmoji4),
            view.findViewById(R.id.tvEmoji5)
        )

        selectedEmoji = emojis[2] // Default to Neutral
        highlightSelectedEmoji(2) // Set default highlight

        // Set click listeners for emojis
        emojiList.forEachIndexed { index, emoji ->
            emoji.setOnClickListener {
                selectedEmoji = emojis[index]
                highlightSelectedEmoji(index)
                Toast.makeText(requireContext(), "Selected: ${emojiNames[index]}", Toast.LENGTH_SHORT).show()
            }
        }

        // Submit button listener
        btnSubmitFeedback.setOnClickListener {
            val comment = etComment.text.toString().trim()

            if (comment.isNotEmpty()) {
                dbHelper.insertFeedback(selectedEmoji, comment)
                Toast.makeText(requireContext(), "Feedback Submitted ✅", Toast.LENGTH_SHORT).show()
                etComment.text.clear()
                resetEmojiSelection()
            } else {
                Toast.makeText(requireContext(), "Please enter a comment ✍️", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun highlightSelectedEmoji(selectedIndex: Int) {
        emojiList.forEachIndexed { index, emoji ->
            emoji.setTextColor(Color.BLACK)  // Reset color
            emoji.setTypeface(null, Typeface.NORMAL)
            emoji.setBackgroundColor(Color.TRANSPARENT) // Reset background
            emojiLabels[index].visibility = View.GONE // Hide all labels
        }

        // Highlight the selected emoji
        emojiList[selectedIndex].setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_light))
        emojiList[selectedIndex].setTypeface(null, Typeface.BOLD)
        emojiList[selectedIndex].setBackgroundResource(R.drawable.selected_emoji_background)

        // Show the label for the selected emoji
        emojiLabels[selectedIndex].visibility = View.VISIBLE
    }

    private fun resetEmojiSelection() {
        selectedEmoji = emojis[2] // Reset to default (Neutral)
        highlightSelectedEmoji(2)
    }
}
