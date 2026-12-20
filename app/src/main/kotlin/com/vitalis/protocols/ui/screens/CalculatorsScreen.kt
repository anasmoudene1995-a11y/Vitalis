package com.vitalis.protocols.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vitalis.protocols.domain.ClinicalCalculators
import com.vitalis.protocols.domain.CreatinineUnit
import com.vitalis.protocols.domain.InfusionRateUnit
import com.vitalis.protocols.domain.PatientSex
import com.vitalis.protocols.domain.RenalTier
import com.vitalis.protocols.ui.theme.CyanAccent
import com.vitalis.protocols.ui.theme.DangerRed
import com.vitalis.protocols.ui.theme.NavyPrimary
import com.vitalis.protocols.ui.theme.PositiveTeal
import com.vitalis.protocols.ui.theme.TabularNumberStyle
import com.vitalis.protocols.ui.theme.WarningAmber
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorsScreen(
  initialTab: Int,
  onOpenDrawer: () -> Unit,
  onOpenDrugIndex: () -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
  val tabs = listOf("Posologie / IVSE", "Clairance (CrCl)", "Poids & Vt")

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Medi-Calculs", fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onOpenDrawer) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = NavyPrimary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
          ),
      )
    },
    bottomBar = bottomBar,
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      TabRow(selectedTabIndex = selectedTab) {
        tabs.forEachIndexed { idx, title ->
          Tab(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            text = { Text(title, maxLines = 1) },
          )
        }
      }
      when (selectedTab) {
        0 -> DosingAndInfusionCalculator()
        1 -> CreatinineClearanceCalculator(onOpenDrugIndex = onOpenDrugIndex)
        else -> WeightAndVentilationCalculator()
      }
    }
  }
}

@Composable
private fun DosingAndInfusionCalculator() {
  var weightText by remember { mutableStateOf("70") }
  var bolusDoseText by remember { mutableStateOf("1.2") }
  var bolusConcText by remember { mutableStateOf("10") }

  var infRateText by remember { mutableStateOf("0.2") }
  var infUnit by remember { mutableStateOf(InfusionRateUnit.MCG_KG_MIN) }
  var infConcText by remember { mutableStateOf("0.5") }

  val weight = parseDecimal(weightText)
  val bolusResult =
    if (weight != null && parseDecimal(bolusDoseText) != null) {
      ClinicalCalculators.bolusDose(
        weightKg = weight,
        dosePerKgMg = parseDecimal(bolusDoseText)!!,
        concentrationMgPerMl = parseDecimal(bolusConcText),
      )
    } else null

  val infResult =
    if (weight != null && parseDecimal(infRateText) != null) {
      ClinicalCalculators.infusionRate(
        weightKg = weight,
        rate = parseDecimal(infRateText)!!,
        unit = infUnit,
        concentrationMgPerMl = parseDecimal(infConcText),
      )
    } else null

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      NumericField(
        label = "Poids du patient (kg)",
        value = weightText,
        onValueChange = { weightText = it },
      )
    }

    item {
      CalculatorSectionCard(title = "Bolus pondéral (mg/kg)") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          NumericField(
            label = "Dose (mg/kg)",
            value = bolusDoseText,
            onValueChange = { bolusDoseText = it },
            modifier = Modifier.weight(1f),
          )
          NumericField(
            label = "Seringue (mg/mL)",
            value = bolusConcText,
            onValueChange = { bolusConcText = it },
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (bolusResult != null) {
          ResultMetricRow("Dose totale", "${fmt(bolusResult.totalDoseMg, 2)} mg (${fmt(bolusResult.totalDoseMcg, 0)} µg)")
          if (bolusResult.volumeMl != null) {
            ResultMetricRow("Volume à injecter", "${fmt(bolusResult.volumeMl, 2)} mL", highlight = true)
          }
        } else {
          Text(
            text = "Saisir un poids et une dose valides (> 0).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      CalculatorSectionCard(title = "Perfusion continue (IVSE)") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = infUnit == InfusionRateUnit.MCG_KG_MIN,
            onClick = { infUnit = InfusionRateUnit.MCG_KG_MIN },
            label = { Text("µg/kg/min") },
          )
          FilterChip(
            selected = infUnit == InfusionRateUnit.MG_KG_HOUR,
            onClick = { infUnit = InfusionRateUnit.MG_KG_HOUR },
            label = { Text("mg/kg/h") },
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          NumericField(
            label = if (infUnit == InfusionRateUnit.MCG_KG_MIN) "Posologie (µg/kg/min)" else "Posologie (mg/kg/h)",
            value = infRateText,
            onValueChange = { infRateText = it },
            modifier = Modifier.weight(1f),
          )
          NumericField(
            label = "Concentration (mg/mL)",
            value = infConcText,
            onValueChange = { infConcText = it },
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (infResult != null) {
          ResultMetricRow("Débit massique", "${fmt(infResult.mgPerHour, 2)} mg/h (${fmt(infResult.mcgPerMinute, 1)} µg/min)")
          if (infResult.mlPerHour != null) {
            ResultMetricRow("Vitesse pousse-seringue", "${fmt(infResult.mlPerHour, 2)} mL/h", highlight = true)
          }
        } else {
          Text(
            text = "Saisir un débit et une concentration valides (> 0).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun CreatinineClearanceCalculator(onOpenDrugIndex: () -> Unit) {
  var ageText by remember { mutableStateOf("65") }
  var weightText by remember { mutableStateOf("70") }
  var creatText by remember { mutableStateOf("110") }
  var unit by remember { mutableStateOf(CreatinineUnit.UMOL_L) }
  var sex by remember { mutableStateOf(PatientSex.MALE) }

  val result =
    run {
      val age = parseDecimal(ageText)
      val weight = parseDecimal(weightText)
      val creat = parseDecimal(creatText)
      if (age != null && weight != null && creat != null) {
        ClinicalCalculators.cockcroftGault(age, weight, creat, unit, sex)
      } else null
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      CalculatorSectionCard(title = "Formule de Cockcroft-Gault") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = sex == PatientSex.MALE,
            onClick = { sex = PatientSex.MALE },
            label = { Text("Homme (1,23)") },
          )
          FilterChip(
            selected = sex == PatientSex.FEMALE,
            onClick = { sex = PatientSex.FEMALE },
            label = { Text("Femme (1,04)") },
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          NumericField("Âge (ans)", ageText, { ageText = it }, Modifier.weight(1f))
          NumericField("Poids (kg)", weightText, { weightText = it }, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = unit == CreatinineUnit.UMOL_L,
            onClick = { unit = CreatinineUnit.UMOL_L },
            label = { Text("µmol/L") },
          )
          FilterChip(
            selected = unit == CreatinineUnit.MG_DL,
            onClick = { unit = CreatinineUnit.MG_DL },
            label = { Text("mg/dL") },
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        NumericField(
          label = if (unit == CreatinineUnit.UMOL_L) "Créatininémie (µmol/L)" else "Créatininémie (mg/dL)",
          value = creatText,
          onValueChange = { creatText = it },
        )
      }
    }

    item {
      if (result != null) {
        val tierColor =
          when (result.tier) {
            RenalTier.NORMAL_OR_MILD -> PositiveTeal
            RenalTier.MODERATE_SEVERE -> WarningAmber
            RenalTier.SEVERE_OR_DIALYSIS -> DangerRed
          }
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .border(1.dp, tierColor, RoundedCornerShape(12.dp)),
          color = MaterialTheme.colorScheme.surface,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Clairance estimée", style = MaterialTheme.typography.titleMedium)
              Text(
                text = "${fmt(result.clearanceMlMin, 1)} mL/min",
                style = TabularNumberStyle.copy(fontSize = 22.sp, color = tierColor),
              )
            }
            Text(
              text = result.tier.label,
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
              modifier =
                Modifier.background(tierColor, RoundedCornerShape(6.dp))
                  .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Text(
              text = result.tier.guidance,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        Text(
          text = "Saisir un âge (1–129 ans), un poids et une créatininémie valides.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item {
      OutlinedButton(
        onClick = onOpenDrugIndex,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
      ) {
        Icon(Icons.Rounded.Medication, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Ouvrir l’index des adaptations rénales")
      }
    }
  }
}

@Composable
private fun WeightAndVentilationCalculator() {
  var heightText by remember { mutableStateOf("175") }
  var weightText by remember { mutableStateOf("95") }
  var sex by remember { mutableStateOf(PatientSex.MALE) }

  val metrics =
    run {
      val h = parseDecimal(heightText)
      val w = parseDecimal(weightText)
      if (h != null && w != null) ClinicalCalculators.weightMetrics(h, w, sex) else null
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      CalculatorSectionCard(title = "Poids idéal (Devine), Poids ajusté & Vt") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = sex == PatientSex.MALE,
            onClick = { sex = PatientSex.MALE },
            label = { Text("Homme") },
          )
          FilterChip(
            selected = sex == PatientSex.FEMALE,
            onClick = { sex = PatientSex.FEMALE },
            label = { Text("Femme") },
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          NumericField("Taille (cm)", heightText, { heightText = it }, Modifier.weight(1f))
          NumericField("Poids réel (kg)", weightText, { weightText = it }, Modifier.weight(1f))
        }
      }
    }

    item {
      if (metrics != null) {
        CalculatorSectionCard(title = "Repères calculés") {
          ResultMetricRow("Poids idéal théorique (Devine)", "${fmt(metrics.idealBodyWeightKg, 1)} kg", highlight = true)
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          ResultMetricRow("Poids ajusté (facteur 0,4)", "${fmt(metrics.adjustedBodyWeightKg, 1)} kg")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          ResultMetricRow("IMC", "${fmt(metrics.bmi, 1)} kg/m²")
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          ResultMetricRow("Volume courant protecteur (6 mL/kg PI)", "${fmt(metrics.tidalVolume6MlKg, 0)} mL", highlight = true)
        }
      } else {
        Text(
          text = "Saisir une taille entre 120 et 230 cm et un poids > 0 kg.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun CalculatorSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(2.dp))
      content()
    }
  }
}

@Composable
private fun NumericField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier.fillMaxWidth(),
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
  )
}

@Composable
private fun ResultMetricRow(
  label: String,
  value: String,
  highlight: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = value,
      style =
        TabularNumberStyle.copy(
          fontSize = if (highlight) 17.sp else 15.sp,
          color = if (highlight) CyanAccent else MaterialTheme.colorScheme.onSurface,
        ),
    )
  }
}

private fun parseDecimal(raw: String): Double? = raw.trim().replace(',', '.').toDoubleOrNull()

private fun fmt(value: Double, decimals: Int): String =
  String.format(Locale.FRANCE, "%.${decimals}f", value)
