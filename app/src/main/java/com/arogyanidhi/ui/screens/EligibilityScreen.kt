package com.arogyanidhi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arogyanidhi.data.model.EligibilityAnswers
import com.arogyanidhi.data.model.IncomeOptions
import com.arogyanidhi.data.model.Occupation
import com.arogyanidhi.data.model.ResidenceType
import com.arogyanidhi.ui.components.ArogyaCard
import com.arogyanidhi.ui.components.ArogyaGradientBackground
import com.arogyanidhi.ui.components.IconBubble
import com.arogyanidhi.ui.components.VoiceAssistButton
import com.arogyanidhi.viewmodel.EligibilityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EligibilityScreen(
    viewModel: EligibilityViewModel,
    onBack: () -> Unit,
    onResult: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(
                        text = "Eligibility Check",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    VoiceAssistButton(
                        speechText = speechForStep(state.currentStep),
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        ArogyaGradientBackground(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ArogyaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconBubble(
                                icon = Icons.Rounded.FactCheck,
                                contentDescription = null
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Step ${state.currentStep + 1} of 7",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = questionTitle(state.currentStep),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        QuestionContent(
                            step = state.currentStep,
                            answers = state.answers,
                            viewModel = viewModel
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = viewModel::previousStep,
                        enabled = state.currentStep > 0 && !state.isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Previous")
                    }
                    Button(
                        onClick = {
                            if (state.currentStep == 6) {
                                viewModel.submit(onFinished = onResult)
                            } else {
                                viewModel.nextStep()
                            }
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(if (state.currentStep == 6) "Show Result" else "Next")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionContent(
    step: Int,
    answers: EligibilityAnswers,
    viewModel: EligibilityViewModel
) {
    when (step) {
        0 -> IncomeQuestion(
            selectedIncome = answers.annualIncome,
            onSelected = viewModel::setAnnualIncome
        )
        1 -> BooleanQuestion(
            selected = answers.hasBplCard,
            yesText = "Yes, BPL card is available",
            noText = "No, BPL card is not available",
            onSelected = viewModel::setBplCard
        )
        2 -> OccupationQuestion(
            selected = answers.occupation,
            onSelected = viewModel::setOccupation
        )
        3 -> ResidenceQuestion(
            selected = answers.residenceType,
            onSelected = viewModel::setResidence
        )
        4 -> BooleanQuestion(
            selected = answers.hasSeniorCitizen,
            yesText = "Yes, senior citizen in family",
            noText = "No senior citizen in family",
            onSelected = viewModel::setSeniorCitizen
        )
        5 -> BooleanQuestion(
            selected = answers.hasDisability,
            yesText = "Yes, disability certificate/status available",
            noText = "No disability status",
            onSelected = viewModel::setDisability
        )
        6 -> FamilyMembersQuestion(
            value = answers.familyMembers,
            onValueChange = viewModel::setFamilyMembers
        )
    }
}

@Composable
private fun IncomeQuestion(
    selectedIncome: Int?,
    onSelected: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        IncomeOptions.values.forEach { option ->
            ChoiceRow(
                text = option.label,
                selected = selectedIncome == option.estimatedAmount,
                onClick = { onSelected(option.estimatedAmount) }
            )
        }
    }
}

@Composable
private fun BooleanQuestion(
    selected: Boolean?,
    yesText: String,
    noText: String,
    onSelected: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ChoiceRow(text = yesText, selected = selected == true, onClick = { onSelected(true) })
        ChoiceRow(text = noText, selected = selected == false, onClick = { onSelected(false) })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OccupationQuestion(
    selected: Occupation?,
    onSelected: (Occupation) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected?.label ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Select occupation") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            Occupation.entries.forEach { occupation ->
                DropdownMenuItem(
                    text = { Text(occupation.label) },
                    onClick = {
                        onSelected(occupation)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ResidenceQuestion(
    selected: ResidenceType?,
    onSelected: (ResidenceType) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ResidenceType.entries.forEach { residence ->
            FilterChip(
                selected = selected == residence,
                onClick = { onSelected(residence) },
                label = { Text(residence.label) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FamilyMembersQuestion(
    value: Int?,
    onValueChange: (Int) -> Unit
) {
    val currentValue = value ?: 4
    LaunchedEffect(Unit) {
        if (value == null) {
            onValueChange(currentValue)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Include adults, children, and elders living in the same household.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedIconButton(onClick = { onValueChange(currentValue - 1) }) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease family members")
            }
            Text(
                text = currentValue.toString(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 28.dp)
            )
            OutlinedIconButton(onClick = { onValueChange(currentValue + 1) }) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase family members")
            }
        }
    }
}

@Composable
private fun ChoiceRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun questionTitle(step: Int): String {
    return when (step) {
        0 -> "Annual family income?"
        1 -> "BPL card available?"
        2 -> "Occupation?"
        3 -> "Rural or Urban?"
        4 -> "Senior citizen in family?"
        5 -> "Disability status?"
        else -> "Number of family members?"
    }
}

private fun speechForStep(step: Int): String {
    return when (step) {
        0 -> "Select your approximate annual family income."
        1 -> "Choose whether your family has a BPL card."
        2 -> "Select the main occupation of your household."
        3 -> "Choose rural if you live in a village area, or urban if you live in a town or city."
        4 -> "Choose yes if any family member is a senior citizen."
        5 -> "Choose yes if any family member has a disability status or certificate."
        else -> "Select the number of family members in your household."
    }
}
