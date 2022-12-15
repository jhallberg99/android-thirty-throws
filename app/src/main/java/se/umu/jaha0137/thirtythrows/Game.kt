package se.umu.jaha0137.thirtythrows

import android.os.Parcel
import android.os.Parcelable

/**
 * Game class containing a counter for the current round and arrays of [Round] and [Die].
 * @author Jacob Hållberg (ens19jbg)
 */

class Game() : Parcelable{
    var currentRound = 0
    var diceList:ArrayList<Die> = arrayListOf(Die(), Die(), Die(), Die(), Die(), Die())
    var rounds: ArrayList<Round> = arrayListOf(
        Round(),
        Round(),
        Round(),
        Round(),
        Round(),
        Round(),
        Round(),
        Round(),
        Round(),
        Round())

    constructor(parcel: Parcel) : this() {
        currentRound = parcel.readInt()
        diceList = parcel.createTypedArrayList(Die.CREATOR)!!
        rounds = parcel.createTypedArrayList(Round.CREATOR)!!
    }

    /**
     * Loops through all dice and rolls the ones that are not selected.
     */
    fun rollUnselectedDice(){
        diceList.forEach { die ->
            if (!die.isSelected) die.roll()
        }
    }

    /**
     * Toggles the die is selected boolean.
     * @param index - index for which die to toggle selection on.
     */
    fun toggleDieSelected(index:Int){
        diceList[index].isSelected = !diceList[index].isSelected
    }

    /**
     * Resets dice from being marked as selected.
     */
    fun clearSelectedDice(){
        diceList.forEach { die ->
            die.isSelected = false
        }
    }

    /**
     * Resets dice from being marked as counted.
     */
    fun clearCountedDice(){
        diceList.forEach { die ->
            die.isCounted = false
        }
    }

    /**
     * Loops through the dice and summarizes all selected dice with a value of three or lower.
     * @return boolean depending on if the selected dice values was three or lower.
     */
    fun controlLowScore():Boolean{
        var sum = 0
        diceList.forEach{ die ->
            if (die.isSelected) {
                if (die.value <= 3){
                    sum += die.value
                    die.isSelected = false
                    die.isCounted = true
                }else{
                    return false
                }
            }
        }
        rounds[currentRound].roundScore += sum
        return true
    }

    /**
     * Checks if the selected dice combines to the scoreOption value.
     * @param scoreOption - the option selected by the user in which the
     * selected dice should combine to.
     * @return boolean depending on if the selected dice combines to the score option.
     */
    fun controlNumberedScore(scoreOption:Int):Boolean{
        var sum = 0
        diceList.forEach { die ->
            if (die.isSelected){
                sum += die.value
            }
        }

        return if (sum == scoreOption){
            diceList.forEach { die ->
                if (die.isSelected){
                    die.isSelected = false
                    die.isCounted = true
                }
            }
            rounds[currentRound].roundScore += sum
            true
        } else false
    }

    /**
     * Loops through all rounds and summarizes the total score.
     * @return the final total sum of the game score.
     */
    fun sumGameScore():Int{
        var sum = 0
        rounds.forEach{ die ->
            sum += die.roundScore
        }
        return sum
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(currentRound)
        parcel.writeTypedList(diceList)
        parcel.writeTypedList(rounds)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Game> {
        override fun createFromParcel(parcel: Parcel): Game {
            return Game(parcel)
        }

        override fun newArray(size: Int): Array<Game?> {
            return arrayOfNulls(size)
        }
    }
}