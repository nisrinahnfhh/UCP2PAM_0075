@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ucp2.ui.screen

import androidx.compose.foundation.clickable
import com.example.ucp2.data.utils.formatTanggal
import com.example.ucp2.data.utils.millisToApiDate
import com.example.ucp2.data.utils.parseDateToMillis
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.data.model.StatusHewan
import com.example.ucp2.ui.component.AppFilterChip
import com.example.ucp2.ui.component.GradientTopBar
import com.example.ucp2.ui.component.LocalFunSnackbar
import com.example.ucp2.ui.viewmodel.AppViewModelProvider
import com.example.ucp2.ui.viewmodel.FormViewModel

@Composable
fun FormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: FormViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }
    val snackbar = LocalFunSnackbar.current

    LaunchedEffect(state.saved) {
        if (state.saved) {
            snackbar.show(
                if (state.isEdit) "Sip! Data hewan berhasil diperbarui ✨"
                else "Yeay! Data hewan berhasil ditambahkan 🎉"
            )
            onSaved()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            GradientTopBar(
                title = if (state.isEdit) "Edit Hewan" else "Tambah Hewan",
                subtitle = "Lengkapi data hewan ternak",
                onBack = onBack
            )

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    OutlinedTextField(
                        value = state.nama,
                        onValueChange = viewModel::onNamaChange,
                        label = { Text("Nama hewan") },
                        isError = state.namaError != null,
                        supportingText = { state.namaError?.let { Text(it) } },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.jenis,
                        onValueChange = viewModel::onJenisChange,
                        label = { Text("Jenis (contoh: Sapi, Kambing)") },
                        isError = state.jenisError != null,
                        supportingText = { state.jenisError?.let { Text(it) } },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))

                    // Tanggal lahir: read-only, seluruh area bisa diklik untuk membuka DatePicker
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (state.tanggalLahir.isBlank()) "" else formatTanggal(state.tanggalLahir),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal lahir (opsional)") },
                            trailingIcon = {
                                IconButton(onClick = { showDatePicker = true }) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showDatePicker = true }
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = state.harga,
                        onValueChange = viewModel::onHargaChange,
                        label = { Text("Harga (Rp)") },
                        prefix = { Text("Rp ") },
                        isError = state.hargaError != null,
                        supportingText = { state.hargaError?.let { Text(it) } },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))

                    // Status hanya tampil saat edit. Saat tambah data, otomatis "tersedia".
                    if (state.isEdit) {
                        Text(
                            "Status",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            if (state.initialStatus != StatusHewan.TERJUAL) {
                                AppFilterChip("Tersedia", state.status == StatusHewan.TERSEDIA) {
                                    viewModel.onStatusChange(StatusHewan.TERSEDIA)
                                }
                            }
                            AppFilterChip("Terjual", state.status == StatusHewan.TERJUAL) {
                                viewModel.onStatusChange(StatusHewan.TERJUAL)
                            }
                        }
                    }

                    state.errorMessage?.let {
                        Spacer(Modifier.height(12.dp))
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = viewModel::save,
                        enabled = !state.isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                if (state.isEdit) "Simpan Perubahan" else "Simpan",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.navigationBarsPadding())
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseDateToMillis(state.tanggalLahir),
            selectableDates = object : SelectableDates {
                // Tanggal lahir tidak boleh di masa depan
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { viewModel.onTanggalChange(millisToApiDate(it)) }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}