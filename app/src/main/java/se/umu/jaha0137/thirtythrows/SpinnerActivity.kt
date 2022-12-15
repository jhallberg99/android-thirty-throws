package se.umu.jaha0137.thirtythrows

import android.app.Activity
import android.view.View
import android.widget.AdapterView
import android.widget.Spinner

class SpinnerActivity : Activity(), AdapterView.OnItemSelectedListener {
    override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
        parent.getItemAtPosition(pos)
        val spinner: Spinner = findViewById(R.id.spinner)
        spinner.onItemSelectedListener = this
    }

    override fun onNothingSelected(parent: AdapterView<*>) {
        TODO("Not yet implemented")
    }

}