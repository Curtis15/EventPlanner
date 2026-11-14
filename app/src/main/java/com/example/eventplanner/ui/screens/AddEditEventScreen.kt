package com.example.eventplanner.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.eventplanner.ui.components.DatePickerDocked
import com.example.eventplanner.ui.components.DialPickerBox
import com.example.eventplanner.ui.components.ReminderDateAndTimePickerDocked
import com.example.eventplanner.ui.components.ReminderDropDown

@Composable
fun AddEditEventScreen(modifier: Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        DatePickerDocked()
        ReminderDropDown()
        Row(modifier = Modifier.fillMaxWidth()) {
            ReminderDateAndTimePickerDocked(Modifier.weight(0.6f))
            DialPickerBox(Modifier.weight(0.4f))
        }
    }
}