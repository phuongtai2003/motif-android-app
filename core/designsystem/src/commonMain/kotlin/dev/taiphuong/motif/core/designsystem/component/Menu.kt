package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun MotifMenu(isOpen: Boolean, onClose: () -> Unit, lines: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(expanded = isOpen, onDismissRequest = onClose, content = lines)
}

@Composable
fun MenuLine(text: String, onClick: () -> Unit) {
    DropdownMenuItem(text = { Text(text) }, onClick = onClick)
}
