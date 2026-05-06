package com.example.balance

import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.NumberPicker
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment

class SetLimitDialogFragment : DialogFragment() {

    // Interface to communicate back to the fragment
    interface OnLimitSetListener {
        fun onLimitSet(packageName: String, limitInMillis: Long)
    }

    var listener: OnLimitSetListener? = null
    private var packageName: String? = null
    private var appName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            packageName = it.getString(ARG_PACKAGE_NAME)
            appName = it.getString(ARG_APP_NAME)
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return activity?.let {
            val builder = AlertDialog.Builder(it)
            val inflater = requireActivity().layoutInflater
            val view = inflater.inflate(R.layout.dialog_set_limit, null)

            val titleView = view.findViewById<TextView>(R.id.dialogTitle)
            val hoursPicker = view.findViewById<NumberPicker>(R.id.hoursPicker)
            val minutesPicker = view.findViewById<NumberPicker>(R.id.minutesPicker)
            val saveButton = view.findViewById<Button>(R.id.saveButton)
            val cancelButton = view.findViewById<Button>(R.id.cancelButton)

            titleView.text = "Set limit for $appName"

            // Setup NumberPickers
            hoursPicker.minValue = 0
            hoursPicker.maxValue = 23
            minutesPicker.minValue = 0
            minutesPicker.maxValue = 59

            builder.setView(view)
            val dialog = builder.create()

            saveButton.setOnClickListener {
                val hours = hoursPicker.value
                val minutes = minutesPicker.value
                val limitInMillis = (hours * 3600000L) + (minutes * 60000L)
                packageName?.let { pkg ->
                    listener?.onLimitSet(pkg, limitInMillis)
                }
                dialog.dismiss()
            }

            cancelButton.setOnClickListener {
                dialog.dismiss()
            }

            dialog
        } ?: throw IllegalStateException("Activity cannot be null")
    }

    companion object {
        private const val ARG_PACKAGE_NAME = "packageName"
        private const val ARG_APP_NAME = "appName"

        fun newInstance(packageName: String, appName: String): SetLimitDialogFragment {
            val args = Bundle().apply {
                putString(ARG_PACKAGE_NAME, packageName)
                putString(ARG_APP_NAME, appName)
            }
            return SetLimitDialogFragment().apply {
                arguments = args
            }
        }
    }
}
