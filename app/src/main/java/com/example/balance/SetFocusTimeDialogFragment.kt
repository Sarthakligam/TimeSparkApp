package com.example.balance

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.NumberPicker
import androidx.fragment.app.DialogFragment

class SetFocusTimeDialogFragment : DialogFragment() {

    interface OnFocusTimeSetListener {
        fun onFocusTimeSet(minutes: Int)
    }

    var listener: OnFocusTimeSetListener? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_set_focus_time, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val minutesPicker = view.findViewById<NumberPicker>(R.id.minutesPicker)
        val saveButton = view.findViewById<Button>(R.id.saveButton)
        val cancelButton = view.findViewById<Button>(R.id.cancelButton)

        // Configure the number picker
        minutesPicker.minValue = 5
        minutesPicker.maxValue = 120 // Max 2 hours
        minutesPicker.value = arguments?.getInt("current_minutes") ?: 25

        saveButton.setOnClickListener {
            listener?.onFocusTimeSet(minutesPicker.value)
            dismiss()
        }

        cancelButton.setOnClickListener {
            dismiss()
        }
    }

    companion object {
        fun newInstance(currentMinutes: Int): SetFocusTimeDialogFragment {
            val args = Bundle()
            args.putInt("current_minutes", currentMinutes)
            val fragment = SetFocusTimeDialogFragment()
            fragment.arguments = args
            return fragment
        }
    }
}
