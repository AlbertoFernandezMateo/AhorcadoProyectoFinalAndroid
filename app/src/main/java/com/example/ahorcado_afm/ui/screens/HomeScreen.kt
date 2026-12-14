package com.example.ahorcado_afm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ahorcado_afm.R
import com.example.ahorcado_afm.data.Category
import com.example.ahorcado_afm.data.Difficulty

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onStartGame: (String, Category, Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    var playerName by rememberSaveable { mutableStateOf("") }

    var selectedCategoryName by rememberSaveable {
        mutableStateOf(Category.ANIMALES.name)
    }

    var selectedDifficultyName by rememberSaveable {
        mutableStateOf(Difficulty.NORMAL.name)
    }

    var difficultyMenuExpanded by remember {
        mutableStateOf(false)
    }

    var showNameError by rememberSaveable {
        mutableStateOf(false)
    }

    val selectedDifficulty = Difficulty.valueOf(selectedDifficultyName)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = playerName,
            onValueChange = { newName ->
                playerName = newName
                showNameError = false
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(stringResource(R.string.player_name))
            },
            singleLine = true,
            isError = showNameError,
            supportingText = {
                if (showNameError) {
                    Text(stringResource(R.string.player_name_error))
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.category_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )

        CategoryOption(
            text = stringResource(R.string.category_animals),
            selected = selectedCategoryName == Category.ANIMALES.name,
            onSelect = {
                selectedCategoryName = Category.ANIMALES.name
            }
        )

        CategoryOption(
            text = stringResource(R.string.category_computing),
            selected = selectedCategoryName == Category.INFORMATICA.name,
            onSelect = {
                selectedCategoryName = Category.INFORMATICA.name
            }
        )

        CategoryOption(
            text = stringResource(R.string.category_sports),
            selected = selectedCategoryName == Category.DEPORTES.name,
            onSelect = {
                selectedCategoryName = Category.DEPORTES.name
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.difficulty_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = difficultyMenuExpanded,
            onExpandedChange = {
                difficultyMenuExpanded = !difficultyMenuExpanded
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = when (selectedDifficulty) {
                    Difficulty.FACIL ->
                        stringResource(R.string.difficulty_easy)

                    Difficulty.NORMAL ->
                        stringResource(R.string.difficulty_normal)

                    Difficulty.DIFICIL ->
                        stringResource(R.string.difficulty_hard)
                },
                onValueChange = {},
                readOnly = true,
                label = {
                    Text(stringResource(R.string.difficulty_title))
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = difficultyMenuExpanded
                    )
                },
                modifier = Modifier
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType.PrimaryNotEditable
                    )
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = difficultyMenuExpanded,
                onDismissRequest = {
                    difficultyMenuExpanded = false
                }
            ) {
                Difficulty.entries.forEach { difficulty ->
                    val difficultyText = when (difficulty) {
                        Difficulty.FACIL ->
                            stringResource(R.string.difficulty_easy)

                        Difficulty.NORMAL ->
                            stringResource(R.string.difficulty_normal)

                        Difficulty.DIFICIL ->
                            stringResource(R.string.difficulty_hard)
                    }

                    DropdownMenuItem(
                        text = {
                            Text(difficultyText)
                        },
                        onClick = {
                            selectedDifficultyName = difficulty.name
                            difficultyMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                if (playerName.isBlank()) {
                    showNameError = true
                } else {
                    onStartGame(
                        playerName.trim(),
                        Category.valueOf(selectedCategoryName),
                        Difficulty.valueOf(selectedDifficultyName)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.start_game))
        }
    }
}

@Composable
private fun CategoryOption(
    text: String,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect
        )

        Text(
            text = text,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}