package se.umu.jaha0137.thirtythrows

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import se.umu.jaha0137.thirtythrows.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResultBinding
    private lateinit var categoryTextViewList:ArrayList<TextView>
    private lateinit var scoreTextViewList:ArrayList<TextView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)
        fillTextViewLists()

        val game = intent.getParcelableExtra<Game>("EXTRA_game")!!

        categoryTextViewList.forEachIndexed { index, textView ->
            textView.text = game.rounds[index].scoreCategory
            scoreTextViewList[index].text = game.rounds[index].roundScore.toString()
        }
        scoreTextViewList[10].text = game.sumGameScore().toString()

        binding.newGameButton.setOnClickListener{
            finish()
        }
    }

    private fun fillTextViewLists(){
        categoryTextViewList = arrayListOf(
            binding.round1Category,
            binding.round2Category,
            binding.round3Category,
            binding.round4Category,
            binding.round5Category,
            binding.round6Category,
            binding.round7Category,
            binding.round8Category,
            binding.round9Category,
            binding.round10Category
        )
        scoreTextViewList = arrayListOf(
            binding.round1Score,
            binding.round2Score,
            binding.round3Score,
            binding.round4Score,
            binding.round5Score,
            binding.round6Score,
            binding.round7Score,
            binding.round8Score,
            binding.round9Score,
            binding.round10Score,
            binding.totalScore
        )
    }
}