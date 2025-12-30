package com.example.fountofhopebible.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.fountofhopebible.ui.viewmodels.EnhancedModalViewModel
import com.example.fountofhopebible.ui.viewmodels.ModalState
import com.example.fountofhopebible.utils.parseTextForAnnotations

@Composable
fun EnhancedModal(
    viewModel: EnhancedModalViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.modalState != null) {
        Dialog(onDismissRequest = { viewModel.closeModal() }) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (uiState.isLoading) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        when (val state = uiState.modalState) {
                            is ModalState.Commentary -> {
                                Text("Commentary for ${state.tagContent}", style = MaterialTheme.typography.titleLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(parseTextForAnnotations(uiState.commentaryText, themeColors = MaterialTheme.colorScheme))
                            }
                            is ModalState.Word -> {
                                Text("Definition for ${state.word}", style = MaterialTheme.typography.titleLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(uiState.wordDefinition)
                            }

                            else -> {}
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.closeModal() }) {
                        Text("Close")
                    }
                }
            }
        }
    }
}
