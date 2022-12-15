package se.umu.jaha0137.thirtythrows

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.*
import se.umu.jaha0137.thirtythrows.databinding.ActivityMainBinding

/**
 * Main Activity for the dice game Thirty Throws.
 * @author Jacob Hållberg (ens19jbg)
 */

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var game:Game
    private lateinit var diceImageViewList:ArrayList<ImageView>
    private lateinit var scoreOptionList:ArrayList<String>
    private var chosenScoreOption = 2

    private val gameKey = "se.umu.jaha0137.gameKey"
    private val scoreOptionListKey = "se.umu.jaha0137.scoreOptionListKey"
    private val chosenScoreOptionKey ="se.umu.jaha0137.chosenScoreOptionKey"

    override fun onCreate(savedInstanceState: Bundle?) {
        // Set up layout and imageViews.
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        fillImageViewList()

        // If the app is started for the first time, set up new game.
        if (savedInstanceState == null){
            game = Game()
            scoreOptionList = ArrayList<String>().apply {
                addAll(resources.getStringArray(R.array.score_options))
            }
        }
        else{
            // If the activity is restored, get previous states of properties.
            game = savedInstanceState.getParcelable(gameKey)!!
            scoreOptionList = savedInstanceState.getStringArrayList(scoreOptionListKey)!!
            chosenScoreOption = savedInstanceState.getInt(chosenScoreOptionKey)
            updateImageViews()

            // If the app was destroyed during the end of a round, go to endRound().
            if (game.rounds[game.currentRound].currentThrow >= 3) {
                // If the score option has already been chosen, lock the spinner
                // to prevent the user from changing option.
                if (chosenScoreOption != 2) binding.spinner.isEnabled = false
                endRound()
            }
        }
        initializeSpinnerAdapter()

        //Disable the dice views so the user is forced to throw all dice on the first throw
        if(game.rounds[game.currentRound].currentThrow == 0){
            disableAllDiceViews()
        }

        // Lets the user be able to select dice and throw the unselected ones.
        toggleSelectedDice()
        binding.throwButton.setOnClickListener{
            throwDice()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(gameKey, game)
        outState.putStringArrayList(scoreOptionListKey, scoreOptionList)
        outState.putInt(chosenScoreOptionKey, chosenScoreOption)
    }

    /**
     * Runs each time the user clicks the throw button, if the throws reaches
     * three the round comes to an end.
     */
    private fun throwDice(){
        // For each throw of the dice enable all views to be clickable.
        enableAllDiceViews()

        game.rollUnselectedDice()
        game.clearSelectedDice()
        updateImageViews()

        game.rounds[game.currentRound].currentThrow++

        //When the dice have been thrown three times, let the user combine to calculate a score.
        if (game.rounds[game.currentRound].currentThrow >= 3){
            endRound()
        }
    }

    /**
     * Ends a round by letting the user combine dices to get a score.
     */
    private fun endRound(){
        // Hide the throw button and show
        setViewVisibility(View.INVISIBLE, View.VISIBLE, View.VISIBLE, View.VISIBLE)

        binding.combineButton.setOnClickListener{
            countScore()
        }

        binding.doneButton.setOnClickListener{
            if(binding.spinner.selectedItemPosition == 0){
                Toast.makeText(this, getString(R.string.select_option_message),
                    Toast.LENGTH_SHORT).show()
            }
            else{
                game.rounds[game.currentRound].scoreCategory = binding.spinner.selectedItem.toString()
                game.currentRound++
                setupForNextRound()

                //End the game if it has gone through 10 rounds.
                if (game.currentRound > 9){
                    createResultActivity()
                    // Replace the game with a new one and add all original
                    // score options to the array.
                    game = Game()
                    scoreOptionList.clear()
                    scoreOptionList.addAll(resources.getStringArray(R.array.score_options))
                    disableAllDiceViews()
                }
            }
        }
    }

    /**
     * Checks what option the user wants to use to score the round and calls the
     */
    private fun countScore(){
        chosenScoreOption = readSpinnerOption(binding.spinner.selectedItem.toString())
        var rightCount = false

        // Encourage the user to choose an option and change the spinner from "select option".
        if (chosenScoreOption == 2){
            Toast.makeText(this, getString(R.string.select_option_message),
                Toast.LENGTH_SHORT).show()
        }
        else{
            // Lock to spinner to prevent the user from changing scoring option amid scoring.
            binding.spinner.isEnabled = false
            if (chosenScoreOption == 3){
                rightCount = game.controlLowScore()
            }
            else if (chosenScoreOption > 3) {
                rightCount = game.controlNumberedScore(chosenScoreOption)
            }

            // Let the user know if the dice combination resulted in points
            // or if it was counted wrong.
            if(rightCount){
                val currentScoreMessage = String.format(
                    resources.getString(R.string.current_score_message),
                    game.currentRound+1,
                    game.rounds[game.currentRound].roundScore)
                Toast.makeText(this, currentScoreMessage, Toast.LENGTH_SHORT).show()
            } else{
                Toast.makeText(this, getString(R.string.wrong_count_message),
                    Toast.LENGTH_SHORT).show()
            }

        }
        game.clearSelectedDice()
        updateImageViews()
    }

    /**
     * Sets up for next round by making the throw button visible and hiding the
     * views used for counting the score.
     */
    private fun setupForNextRound(){
        // Shows throw button, hides spinner, combine button and done button.
        setViewVisibility(View.VISIBLE, View.INVISIBLE, View.INVISIBLE, View.INVISIBLE)
        binding.spinner.isEnabled = true
        // Removes the score option last used from the spinner.
        if(binding.spinner.selectedItemPosition != 0){
            scoreOptionList.remove(binding.spinner.selectedItem.toString())
        }
        binding.spinner.setSelection(0)
        chosenScoreOption = 2

        // Reset dice so none are considered counted and make the dice image views disabled
        // to prevent the user from keeping any dice from the previous round.
        game.clearSelectedDice()
        game.clearCountedDice()
        updateImageViews()
        disableAllDiceViews()
    }

    /** FIXED!
     * Loops throughout the dice image views and set listeners that makes the dice
     * selected/unselected.
     */
    private fun toggleSelectedDice(){
        diceImageViewList.forEachIndexed { index, imageView ->
            imageView.setOnClickListener {
                game.toggleDieSelected(index)
                if (game.diceList[index].isSelected){
                    changeDiceImageViewResource(game.diceList[index].value, index, "red")
                } else{
                    changeDiceImageViewResource(game.diceList[index].value, index, "white")
                }
            }
        }
    }

    /**
     * Disables all dice image views.
     */
    private fun disableAllDiceViews(){
        diceImageViewList.forEach{
            it.isEnabled = false
        }
    }

    /**
     * Enables all dice image views.
     */
    private fun enableAllDiceViews(){
        diceImageViewList.forEach{
            it.isEnabled = true
        }
    }

    /** FIXED
     * Restores all die image views to the dice properties.
     */
    private fun updateImageViews() {
        game.diceList.forEachIndexed { index, die ->
            if (die.isSelected) {
                changeDiceImageViewResource(die.value, index, "red")
            } else if (die.isCounted){
                changeDiceImageViewResource(die.value, index, "grey")
                diceImageViewList[index].isEnabled = false
            }
            else {
                changeDiceImageViewResource(die.value, index, "white")
            }
        }
    }

    /**
     * Changes a die image view to a new value and/or color.
     * @param value - the new die value.
     * @param index - the index specifying which die image view that should be modified.
     * @param color - specifying which color the new die image view should be.
     */
    private fun changeDiceImageViewResource(value:Int, index:Int, color:String){
        when(color){
            "white" -> when(value){
                1 -> diceImageViewList[index].setImageResource(R.drawable.white1)
                2 -> diceImageViewList[index].setImageResource(R.drawable.white2)
                3 -> diceImageViewList[index].setImageResource(R.drawable.white3)
                4 -> diceImageViewList[index].setImageResource(R.drawable.white4)
                5 -> diceImageViewList[index].setImageResource(R.drawable.white5)
                6 -> diceImageViewList[index].setImageResource(R.drawable.white6)
            }
            "grey" -> when(value){
                1 -> diceImageViewList[index].setImageResource(R.drawable.grey1)
                2 -> diceImageViewList[index].setImageResource(R.drawable.grey2)
                3 -> diceImageViewList[index].setImageResource(R.drawable.grey3)
                4 -> diceImageViewList[index].setImageResource(R.drawable.grey4)
                5 -> diceImageViewList[index].setImageResource(R.drawable.grey5)
                6 -> diceImageViewList[index].setImageResource(R.drawable.grey6)
            }
            "red" -> when(value){
                1 -> diceImageViewList[index].setImageResource(R.drawable.red1)
                2 -> diceImageViewList[index].setImageResource(R.drawable.red2)
                3 -> diceImageViewList[index].setImageResource(R.drawable.red3)
                4 -> diceImageViewList[index].setImageResource(R.drawable.red4)
                5 -> diceImageViewList[index].setImageResource(R.drawable.red5)
                6 -> diceImageViewList[index].setImageResource(R.drawable.red6)
            }
        }
    }

    /**
     * Reads the string of the spinner choice and return a corresponding value.
     * @param option - String containing the option to translate.
     * @return integer translated from the string.
     */
    private fun readSpinnerOption(option:String):Int{
        return when(option){
            "Select option" -> 2
            "LOW" -> 3
            "FOUR" -> 4
            "FIVE" -> 5
            "SIX" -> 6
            "SEVEN" -> 7
            "EIGHT" -> 8
            "NINE" -> 9
            "TEN" -> 10
            "ELEVEN" -> 11
            "TWELVE" -> 12
            else -> 0
        }
    }

    /**
     * Fills a list with the dice image views.
     */
    private fun fillImageViewList(){
        diceImageViewList = arrayListOf(
            binding.imageDie1,
            binding.imageDie2,
            binding.imageDie3,
            binding.imageDie4,
            binding.imageDie5,
            binding.imageDie6)
    }

    /**
     * Sets the visibility of the buttons and spinner.
     * @param throwVisibility - visibility of throw button
     * @param combineVisibility - visibility of combine button
     * @param doneVisibility - visibility of done button
     * @param spinnerVisibility - visibility of spinner.
     */
    private fun setViewVisibility(throwVisibility: Int, combineVisibility: Int,
                                  doneVisibility: Int, spinnerVisibility:Int){
        binding.throwButton.visibility = throwVisibility
        binding.combineButton.visibility = combineVisibility
        binding.doneButton.visibility = doneVisibility
        binding.spinner.visibility = spinnerVisibility
    }

    /**
     * Initializes the spinner with an adapter.
     */
    private fun initializeSpinnerAdapter(){
        val adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, scoreOptionList)
        binding.spinner.adapter = adapter
    }

    /**
     * Creates the new activity to showcase the results of the game.
     */
    private fun createResultActivity(){
        Intent(this, ResultActivity::class.java).apply {
            putExtra("EXTRA_game", game)
            startActivity(this)
        }
    }
}