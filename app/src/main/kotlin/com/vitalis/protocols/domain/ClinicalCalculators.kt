package com.vitalis.protocols.domain

import kotlin.math.pow

enum class PatientSex {
  MALE,
  FEMALE,
}

enum class CreatinineUnit {
  UMOL_L,
  MG_DL,
}

enum class RenalTier(val label: String, val guidance: String) {
  NORMAL_OR_MILD(
    label = "ClCr ≥ 30 mL/min",
    guidance = "Posologie standard (vérifier si ClCr entre 30 et 60 mL/min pour molécules à marge étroite).",
  ),
  MODERATE_SEVERE(
    label = "ClCr 15–30 mL/min",
    guidance = "Palier « Clairance 30 à 15 mL/min » dans l’index médicaments.",
  ),
  SEVERE_OR_DIALYSIS(
    label = "ClCr < 15 mL/min",
    guidance = "Palier « Clairance < 15 mL/min ou hémodialyse intermittente » dans l’index médicaments.",
  ),
}

data class CrClResult(
  val clearanceMlMin: Double,
  val tier: RenalTier,
)

data class WeightMetricsResult(
  val idealBodyWeightKg: Double,
  val adjustedBodyWeightKg: Double,
  val bmi: Double,
  val tidalVolume6MlKg: Double,
)

enum class InfusionRateUnit {
  MCG_KG_MIN,
  MG_KG_HOUR,
}

data class BolusResult(
  val totalDoseMg: Double,
  val totalDoseMcg: Double,
  val volumeMl: Double?,
)

data class InfusionResult(
  val mgPerHour: Double,
  val mcgPerMinute: Double,
  val mlPerHour: Double?,
)

object ClinicalCalculators {
  /**
   * Cockcroft-Gault creatinine clearance (mL/min).
   * In µmol/L: factor = 1.23 (male) or 1.04 (female).
   * In mg/dL: converted via 1 mg/dL = 88.4 µmol/L.
   */
  fun cockcroftGault(
    ageYears: Double,
    weightKg: Double,
    creatinine: Double,
    unit: CreatinineUnit,
    sex: PatientSex,
  ): CrClResult? {
    if (ageYears <= 0.0 || ageYears >= 130.0 || weightKg <= 0.0 || creatinine <= 0.0) return null
    val creatUmol =
      when (unit) {
        CreatinineUnit.UMOL_L -> creatinine
        CreatinineUnit.MG_DL -> creatinine * 88.4
      }
    val factor = if (sex == PatientSex.MALE) 1.23 else 1.04
    val crcl = ((140.0 - ageYears) * weightKg * factor) / creatUmol
    if (!crcl.isFinite() || crcl <= 0.0) return null
    val tier =
      when {
        crcl < 15.0 -> RenalTier.SEVERE_OR_DIALYSIS
        crcl < 30.0 -> RenalTier.MODERATE_SEVERE
        else -> RenalTier.NORMAL_OR_MILD
      }
    return CrClResult(clearanceMlMin = crcl, tier = tier)
  }

  /**
   * Devine Ideal Body Weight (kg), Adjusted Body Weight (0.4 factor), BMI, and ARDS protective Vt (6 mL/kg IBW).
   */
  fun weightMetrics(
    heightCm: Double,
    actualWeightKg: Double,
    sex: PatientSex,
  ): WeightMetricsResult? {
    if (heightCm < 120.0 || heightCm > 230.0 || actualWeightKg <= 0.0) return null
    val heightInches = heightCm / 2.54
    val base = if (sex == PatientSex.MALE) 50.0 else 45.5
    val ibw = (base + 2.3 * (heightInches - 60.0)).coerceAtLeast(25.0)
    val abw =
      if (actualWeightKg > ibw) {
        ibw + 0.4 * (actualWeightKg - ibw)
      } else {
        actualWeightKg
      }
    val heightMeters = heightCm / 100.0
    val bmi = actualWeightKg / heightMeters.pow(2)
    return WeightMetricsResult(
      idealBodyWeightKg = ibw,
      adjustedBodyWeightKg = abw,
      bmi = bmi,
      tidalVolume6MlKg = ibw * 6.0,
    )
  }

  /**
   * Weight-based bolus dose calculation.
   * [dosePerKgMg] in mg/kg, [concentrationMgPerMl] optional syringe concentration in mg/mL.
   */
  fun bolusDose(
    weightKg: Double,
    dosePerKgMg: Double,
    concentrationMgPerMl: Double?,
  ): BolusResult? {
    if (weightKg <= 0.0 || dosePerKgMg <= 0.0) return null
    val totalMg = weightKg * dosePerKgMg
    val volume =
      if (concentrationMgPerMl != null && concentrationMgPerMl > 0.0) {
        totalMg / concentrationMgPerMl
      } else {
        null
      }
    return BolusResult(
      totalDoseMg = totalMg,
      totalDoseMcg = totalMg * 1000.0,
      volumeMl = volume,
    )
  }

  /**
   * Continuous syringe-pump infusion rate calculation.
   * [concentrationMgPerMl] syringe concentration in mg/mL.
   */
  fun infusionRate(
    weightKg: Double,
    rate: Double,
    unit: InfusionRateUnit,
    concentrationMgPerMl: Double?,
  ): InfusionResult? {
    if (weightKg <= 0.0 || rate <= 0.0) return null
    val mgPerHour =
      when (unit) {
        InfusionRateUnit.MCG_KG_MIN -> (rate * weightKg * 60.0) / 1000.0
        InfusionRateUnit.MG_KG_HOUR -> rate * weightKg
      }
    val mcgPerMin = (mgPerHour * 1000.0) / 60.0
    val mlPerHour =
      if (concentrationMgPerMl != null && concentrationMgPerMl > 0.0) {
        mgPerHour / concentrationMgPerMl
      } else {
        null
      }
    return InfusionResult(
      mgPerHour = mgPerHour,
      mcgPerMinute = mcgPerMin,
      mlPerHour = mlPerHour,
    )
  }
}
