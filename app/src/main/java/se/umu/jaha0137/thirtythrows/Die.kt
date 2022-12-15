package se.umu.jaha0137.thirtythrows

import android.os.Parcel
import android.os.Parcelable

/**
 * Die class stored in [Game].
 * @author Jacob Hållberg (ens19jbg)
 */

class Die():Parcelable{
    var value:Int = 1
    var isSelected:Boolean = false
    var isCounted:Boolean = false

    constructor(parcel: Parcel) : this() {
        value = parcel.readInt()
        isSelected = parcel.readByte() != 0.toByte()
        isCounted = parcel.readByte() != 0.toByte()
    }

    /**
     * Randomizes the value of the die to a number from 1 to 6.
     * @return the new value of the die.
     */
    fun roll():Int {
        value = (1..6).random()
        return value
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(value)
        parcel.writeByte(if (isSelected) 1 else 0)
        parcel.writeByte(if (isCounted) 1 else 0)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Die> {
        override fun createFromParcel(parcel: Parcel): Die {
            return Die(parcel)
        }

        override fun newArray(size: Int): Array<Die?> {
            return arrayOfNulls(size)
        }
    }
}