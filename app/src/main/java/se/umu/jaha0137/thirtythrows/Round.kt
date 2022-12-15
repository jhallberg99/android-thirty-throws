package se.umu.jaha0137.thirtythrows

import android.os.Parcel
import android.os.Parcelable

/**
 * Round class representing a round of the game. Stored in [Game].
 * @author Jacob Hållberg (ens19jbg)
 */


class Round() : Parcelable{
    var currentThrow = 0
    var scoreCategory: String = ""
    var roundScore:Int = 0

    constructor(parcel: Parcel) : this() {
        currentThrow = parcel.readInt()
        scoreCategory = parcel.readString().toString()
        roundScore = parcel.readInt()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(currentThrow)
        parcel.writeString(scoreCategory)
        parcel.writeInt(roundScore)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Round> {
        override fun createFromParcel(parcel: Parcel): Round {
            return Round(parcel)
        }

        override fun newArray(size: Int): Array<Round?> {
            return arrayOfNulls(size)
        }
    }
}