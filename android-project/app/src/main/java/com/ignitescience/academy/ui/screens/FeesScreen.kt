package com.ignitescience.academy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.data.entity.FeePaymentEntity
import com.ignitescience.academy.data.entity.StudentEntity
import com.ignitescience.academy.ui.components.LiquidGlassButton
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassDialog
import com.ignitescience.academy.ui.components.LiquidGlassEmptyState
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.components.LiquidGlassOutlinedButton
import com.ignitescience.academy.ui.components.LiquidGlassSearchBar
import com.ignitescience.academy.ui.components.LiquidGlassTabRow
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel

@Composable
fun FeesScreen(state: AcademyUiState, viewModel: AcademyViewModel) {
    val strings = LocalStrings.current
    val emsColors = LocalEmsColors.current
    val focusManager = LocalFocusManager.current
    var tab by remember { mutableIntStateOf(0) }
    var month by remember { mutableStateOf(state.currentMonth) }
    var query by remember { mutableStateOf("") }
    var payingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var deletingPayment by remember { mutableStateOf<FeePaymentEntity?>(null) }
    var whatsAppTarget by remember { mutableStateOf<Pair<StudentEntity, Double>?>(null) }
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    val currency = state.activeAcademy.currency
    val students = remember(state.activeStudents, query) {
        val q = query.trim().lowercase()
        state.activeStudents.filter {
            q.isBlank() ||
                it.fullName.lowercase().contains(q) ||
                it.fatherName.lowercase().contains(q) ||
                it.className.lowercase().contains(q) ||
                it.rollNumber.lowercase().contains(q) ||
                it.studentCode.lowercase().contains(q)
        }
    }

    val monthCollected = remember(state.fees, month) {
        state.fees.filter { it.feeMonth == month }.sumOf { it.amountPaid }
    }
    val monthPending = remember(state.activeStudents, state.fees, month) {
        state.activeStudents.sumOf { s ->
            val paid = state.fees.firstOrNull { it.studentId == s.id && it.feeMonth == month }?.amountPaid ?: 0.0
            (s.monthlyFee - paid).coerceAtLeast(0.0)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LiquidGlassTabRow(
            tabs = listOf("Fee Collection", "Pending Fees", "History"),
            selectedIndex = tab,
            onSelect = { tab = it }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = EmsDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LiquidGlassCard(
                shape = RoundedCornerShape(18.dp),
                accentTint = MaterialTheme.colorScheme.primary,
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = month,
                            onValueChange = { month = it },
                            label = {
                                Text(
                                    "Fee Month (YYYY-MM)",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        if (month != state.currentMonth) {
                            LiquidGlassChip(
                                selected = true,
                                onClick = { month = state.currentMonth },
                                label = strings.currentMonthLabel
                            )
                        } else {
                            LiquidGlassChip(
                                selected = false,
                                onClick = { tab = if (tab == 1) 0 else 1 },
                                label = "$currency ${monthCollected.toInt()} • Bal ${monthPending.toInt()}",
                                selectedAccent = emsColors.success
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidGlassSearchBar(
                            query = query,
                            onQueryChange = { query = it },
                            placeholder = strings.searchPlaceholder,
                            modifier = Modifier.weight(1f)
                        )
                        val hasFilter = query.isNotBlank() || month != state.currentMonth
                        LiquidGlassOutlinedButton(
                            text = if (hasFilter) strings.resetLabel else strings.searchFilterAction,
                            icon = if (hasFilter) Icons.Rounded.Close else Icons.Rounded.Search,
                            accentColor = if (hasFilter) emsColors.danger else MaterialTheme.colorScheme.primary,
                            minHeight = 52.dp,
                            onClick = {
                                if (hasFilter) {
                                    query = ""
                                    month = state.currentMonth
                                }
                                focusManager.clearFocus()
                            }
                        )
                    }
                }
            }

            when (tab) {
                0 -> {
                    if (students.isEmpty()) {
                        LiquidGlassEmptyState(
                            icon = Icons.Rounded.Payments,
                            message = if (query.isNotBlank()) "No matching students found for \"$query\"." else "No active students available."
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = EmsDimens.BottomBarSafePadding)
                        ) {
                            items(students, key = { it.id }) { s ->
                                val payment = state.fees.firstOrNull { it.studentId == s.id && it.feeMonth == month }
                                val paid = payment?.amountPaid ?: 0.0
                                val bal = (s.monthlyFee - paid).coerceAtLeast(0.0)
                                LiquidGlassCard(
                                    shape = RoundedCornerShape(18.dp),
                                    accentTint = if (bal > 0) emsColors.danger else emsColors.success,
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                s.fullName,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "${s.className} • Roll #${s.rollNumber}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "Paid: $currency ${paid.toInt()} / ${s.monthlyFee.toInt()} • Bal: $currency ${bal.toInt()}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (bal > 0) emsColors.danger else emsColors.success
                                            )
                                        }
                                        if (payment != null) {
                                            LiquidGlassIconButton(
                                                icon = Icons.Rounded.Send,
                                                contentDescription = "WhatsApp Receipt",
                                                onClick = { viewModel.launchWhatsAppFeeReceipt(s, payment) },
                                                tint = emsColors.success,
                                                containerTint = emsColors.success,
                                                size = 40.dp,
                                                iconSize = 18.dp
                                            )
                                            LiquidGlassIconButton(
                                                icon = Icons.Rounded.PictureAsPdf,
                                                contentDescription = "Receipt PDF",
                                                onClick = { viewModel.shareExistingReceiptPdf(s, payment) },
                                                tint = MaterialTheme.colorScheme.primary,
                                                containerTint = MaterialTheme.colorScheme.primary,
                                                size = 40.dp,
                                                iconSize = 18.dp
                                            )
                                        }
                                        LiquidGlassButton(
                                            text = if (bal > 0) "Pay" else "Add",
                                            onClick = { payingStudent = s }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val pendingList = students.mapNotNull { s ->
                        val paid = state.fees.firstOrNull { it.studentId == s.id && it.feeMonth == month }?.amountPaid ?: 0.0
                        val bal = (s.monthlyFee - paid).coerceAtLeast(0.0)
                        if (bal > 0) s to bal else null
                    }
                    if (pendingList.isEmpty()) {
                        LiquidGlassEmptyState(
                            icon = Icons.Rounded.Payments,
                            message = "No pending fees for $month."
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = EmsDimens.BottomBarSafePadding)
                        ) {
                            items(pendingList, key = { it.first.id }) { (s, bal) ->
                                LiquidGlassCard(
                                    shape = RoundedCornerShape(18.dp),
                                    accentTint = emsColors.danger,
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                s.fullName,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "${s.className} • Parent: ${s.parentContactNumber.ifBlank { s.contactNumber }}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text("Pending: $currency ${bal.toInt()}", color = emsColors.danger, fontWeight = FontWeight.Bold)
                                        }
                                        LiquidGlassOutlinedButton(
                                            text = "Remind",
                                            icon = Icons.Rounded.Send,
                                            accentColor = emsColors.success,
                                            minHeight = 44.dp,
                                            onClick = { whatsAppTarget = s to bal }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    val q = query.trim().lowercase()
                    val history = state.fees.filter { f ->
                        val st = state.students.firstOrNull { it.id == f.studentId }
                        q.isBlank() ||
                            (st?.fullName?.lowercase()?.contains(q) == true) ||
                            (st?.rollNumber?.lowercase()?.contains(q) == true) ||
                            (st?.studentCode?.lowercase()?.contains(q) == true) ||
                            f.receiptNumber.lowercase().contains(q) ||
                            f.feeMonth.lowercase().contains(q)
                    }
                    if (history.isEmpty()) {
                        LiquidGlassEmptyState(
                            icon = Icons.Rounded.Payments,
                            message = "No fee payment history found."
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = EmsDimens.BottomBarSafePadding)
                        ) {
                            items(history, key = { it.id }) { f ->
                                val st = state.students.firstOrNull { it.id == f.studentId }
                                LiquidGlassCard(shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                "${st?.fullName ?: "Student"} • #${f.receiptNumber}",
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "${f.feeMonth} • Paid $currency ${f.amountPaid.toInt()} • ${f.paymentDate}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (st != null) {
                                            LiquidGlassIconButton(
                                                icon = Icons.Rounded.Send,
                                                contentDescription = "WhatsApp Receipt",
                                                onClick = { viewModel.launchWhatsAppFeeReceipt(st, f) },
                                                tint = emsColors.success,
                                                containerTint = emsColors.success,
                                                size = 40.dp,
                                                iconSize = 18.dp
                                            )
                                            LiquidGlassIconButton(
                                                icon = Icons.Rounded.PictureAsPdf,
                                                contentDescription = "Share Receipt",
                                                onClick = { viewModel.shareExistingReceiptPdf(st, f) },
                                                tint = MaterialTheme.colorScheme.primary,
                                                containerTint = MaterialTheme.colorScheme.primary,
                                                size = 40.dp,
                                                iconSize = 18.dp
                                            )
                                        }
                                        LiquidGlassIconButton(
                                            icon = Icons.Rounded.Delete,
                                            contentDescription = "Delete Fee Record",
                                            onClick = { deletingPayment = f },
                                            tint = MaterialTheme.colorScheme.error,
                                            containerTint = MaterialTheme.colorScheme.error,
                                            size = 40.dp,
                                            iconSize = 18.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    payingStudent?.let { s ->
        val existingPaid = state.fees.firstOrNull { it.studentId == s.id && it.feeMonth == month }?.amountPaid ?: 0.0
        val remaining = (s.monthlyFee - existingPaid).coerceAtLeast(0.0)
        var amountText by remember { mutableStateOf(remaining.toInt().coerceAtLeast(0).toString()) }
        var paymentDate by remember { mutableStateOf(state.todayDate) }
        var notes by remember { mutableStateOf("") }
        var generatePdf by remember { mutableStateOf(true) }

        LiquidGlassDialog(
            onDismissRequest = { payingStudent = null },
            title = "Record Fee Payment",
            subtitle = "${s.fullName} (${s.className}) — Month: $month",
            confirmText = "Save Payment",
            onConfirm = {
                viewModel.recordFeePayment(s, month, amountText, paymentDate, notes, generatePdf) {
                    payingStudent = null
                }
            }
        ) {
            Text("Remaining Balance: $currency ${remaining.toInt()}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Payment Amount ($currency)") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = paymentDate,
                onValueChange = { paymentDate = it },
                label = { Text("Payment Date") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = generatePdf, onCheckedChange = { generatePdf = it })
                Text("Generate & Share PDF Receipt")
            }
        }
    }

    whatsAppTarget?.let { (student, pending) ->
        LiquidGlassDialog(
            onDismissRequest = { whatsAppTarget = null },
            title = "Confirm WhatsApp Reminder",
            confirmText = "Open WhatsApp",
            onConfirm = {
                viewModel.launchWhatsAppReminder(student, month, pending)
                whatsAppTarget = null
            }
        ) {
            Text(
                "Send bilingual English/Urdu fee reminder for ${student.fullName} ($currency ${pending.toInt()} pending for $month) via WhatsApp to ${student.parentContactNumber.ifBlank { student.contactNumber }}?"
            )
        }
    }

    deletingPayment?.let { target ->
        LiquidGlassDialog(
            onDismissRequest = { deletingPayment = null },
            title = "Delete Fee Payment",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteFeePayment(target)
                deletingPayment = null
            }
        ) {
            Text("Delete fee receipt #${target.receiptNumber} (${target.feeMonth})? This will recalculate pending balances.")
        }
    }
}
