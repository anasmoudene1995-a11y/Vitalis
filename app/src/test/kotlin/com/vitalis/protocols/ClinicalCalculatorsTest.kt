package com.vitalis.protocols

import com.vitalis.protocols.domain.ClinicalCalculators
import com.vitalis.protocols.domain.CreatinineUnit
import com.vitalis.protocols.domain.InfusionRateUnit
import com.vitalis.protocols.domain.PatientSex
import com.vitalis.protocols.domain.RenalTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ClinicalCalculatorsTest {

  @Test
  fun cockcroftGault_maleUmol_returnsExpectedClearanceAndTier() {
    val result =
      ClinicalCalculators.cockcroftGault(
        ageYears = 60.0,
        weightKg = 70.0,
        creatinine = 100.0,
        unit = CreatinineUnit.UMOL_L,
        sex = PatientSex.MALE,
      )
    assertNotNull(result)
    assertEquals(68.88, result!!.clearanceMlMin, 0.05)
    assertEquals(RenalTier.NORMAL_OR_MILD, result.tier)
  }

  @Test
  fun cockcroftGault_femaleSevereRenalFailure_returnsSevereTier() {
    val result =
      ClinicalCalculators.cockcroftGault(
        ageYears = 78.0,
        weightKg = 55.0,
        creatinine = 320.0,
        unit = CreatinineUnit.UMOL_L,
        sex = PatientSex.FEMALE,
      )
    assertNotNull(result)
    assertEquals(11.08, result!!.clearanceMlMin, 0.1)
    assertEquals(RenalTier.SEVERE_OR_DIALYSIS, result.tier)
  }

  @Test
  fun cockcroftGault_invalidInput_returnsNull() {
    assertNull(
      ClinicalCalculators.cockcroftGault(
        ageYears = 0.0,
        weightKg = 70.0,
        creatinine = 80.0,
        unit = CreatinineUnit.UMOL_L,
        sex = PatientSex.MALE,
      )
    )
  }

  @Test
  fun weightMetrics_devineAndAdjustedWeight_areAccurate() {
    val result =
      ClinicalCalculators.weightMetrics(
        heightCm = 175.0,
        actualWeightKg = 110.0,
        sex = PatientSex.MALE,
      )
    assertNotNull(result)
    assertEquals(70.46, result!!.idealBodyWeightKg, 0.2)
    assertEquals(86.28, result.adjustedBodyWeightKg, 0.2)
    assertEquals(422.8, result.tidalVolume6MlKg, 1.5)
  }

  @Test
  fun infusionRate_noradrenalineMcgKgMin_computesMlPerHour() {
    // 70 kg, 0.2 mcg/kg/min, syringe 0.5 mg/mL (8 mg in 16 mL or 25 mg in 50 mL)
    val result =
      ClinicalCalculators.infusionRate(
        weightKg = 70.0,
        rate = 0.2,
        unit = InfusionRateUnit.MCG_KG_MIN,
        concentrationMgPerMl = 0.5,
      )
    assertNotNull(result)
    assertEquals(0.84, result!!.mgPerHour, 0.001)
    assertEquals(1.68, result.mlPerHour!!, 0.01)
  }
}
