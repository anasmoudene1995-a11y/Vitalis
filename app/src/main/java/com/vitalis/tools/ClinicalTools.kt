package com.vitalis.tools

import kotlin.math.abs

// ---------------------------------------------------------------------------
// Perfusion : préparation -> débit
// ---------------------------------------------------------------------------

class PerfusionTool : ClinicalTool {
    override val id = "perfusion"
    override val title = "Dose → débit de perfusion"
    override val subtitle = "Préparation d'amine ou de sédation, débit en mL/h"
    override val category = "Perfusion"
    override val reference =
        "Débit (mL/h) = dose (µg/kg/min) × poids (kg) × 60 / [concentration (mg/mL) × 1000]"

    override val inputs = listOf(
        NumberInput("poids", "Poids", "kg", default = 70.0, min = 20.0, max = 300.0, decimals = 0),
        NumberInput("dose", "Dose cible", "µg/kg/min", default = 0.1, min = 0.001, max = 100.0, decimals = 3),
        NumberInput("quantite", "Quantité dans la seringue", "mg", default = 8.0, min = 0.1, max = 5000.0, decimals = 1),
        NumberInput("volume", "Volume total", "mL", default = 250.0, min = 1.0, max = 500.0, decimals = 0),
    )

    override fun compute(values: Map<String, Double>): ToolResult? {
        val poids = values.number("poids", 1.0, 400.0) ?: return null
        val dose = values.number("dose", 0.0, 1000.0) ?: return null
        val quantite = values.number("quantite", 0.001, 100_000.0) ?: return null
        val volume = values.number("volume", 1.0, 2000.0) ?: return null

        val concentration = quantite / volume // mg/mL
        val debit = dose * poids * 60.0 / (concentration * 1000.0)
        val duree = if (debit > 0) volume / debit else Double.POSITIVE_INFINITY
        val dose24h = dose * poids * 60.0 * 24.0 / 1000.0

        val alert = when {
            debit > volume -> ToolAlert.DANGER
            debit > volume / 2 -> ToolAlert.WARNING
            else -> ToolAlert.NONE
        }

        return ToolResult(
            outputs = listOf(
                ToolOutput("Débit", format(debit, 1), "mL/h", alert = alert),
                ToolOutput("Concentration", format(concentration, 3), "mg/mL",
                    "soit ${format(concentration * 1000, 0)} µg/mL"),
                ToolOutput("Dose / 24 h", format(dose24h, 1), "mg"),
                ToolOutput("Durée de la préparation", if (duree.isFinite()) format(duree, 1) else "—", "h"),
            ),
            interpretation = when {
                debit > volume -> "Débit supérieur au volume total : la préparation ne tient pas une heure. Vérifier la concentration."
                debit > 0 && duree < 4 -> "Préparation consommée en moins de 4 h : prévoir le renouvellement."
                else -> null
            },
            interpretationAlert = alert,
        )
    }
}

// ---------------------------------------------------------------------------
// Rapport PaO2/FiO2 et classification de Berlin
// ---------------------------------------------------------------------------

class PfRatioTool : ClinicalTool {
    override val id = "pf-ratio"
    override val title = "PaO₂ / FiO₂ + Berlin"
    override val subtitle = "Sévérité du SDRA selon la conférence de Berlin"
    override val category = "Respiratoire"
    override val reference =
        "Berlin (2012) : SDRA léger 200 < P/F ≤ 300 ; modéré 100 < P/F ≤ 200 ; grave P/F ≤ 100, sous PEEP ≥ 5 cmH₂O."

    override val inputs = listOf(
        NumberInput("pao2", "PaO₂", "mmHg", default = 80.0, min = 20.0, max = 700.0, decimals = 0),
        NumberInput("fio2", "FiO₂", "%", default = 50.0, min = 21.0, max = 100.0, decimals = 0),
        NumberInput("peep", "PEEP", "cmH₂O", default = 8.0, min = 0.0, max = 30.0, decimals = 0),
    )

    override fun compute(values: Map<String, Double>): ToolResult? {
        val pao2 = values.number("pao2", 10.0, 800.0) ?: return null
        val fio2 = values.number("fio2", 21.0, 100.0) ?: return null
        val peep = values.number("peep", 0.0, 40.0) ?: return null

        val ratio = pao2 / (fio2 / 100.0)
        val underPeep = peep >= 5.0

        val classification = when {
            !underPeep -> "PEEP < 5 cmH₂O : critère de Berlin non rempli"
            ratio <= 100 -> "SDRA grave"
            ratio <= 200 -> "SDRA modéré"
            ratio <= 300 -> "SDRA léger"
            else -> "Pas de SDRA sur le critère d'oxygénation"
        }
        val alert = when {
            ratio <= 100 -> ToolAlert.DANGER
            ratio <= 200 -> ToolAlert.WARNING
            else -> ToolAlert.NONE
        }

        return ToolResult(
            outputs = listOf(
                ToolOutput("PaO₂/FiO₂", format(ratio, 0), "", alert = alert),
                ToolOutput("FiO₂", format(fio2 / 100.0, 2), "fraction"),
            ),
            interpretation = classification,
            interpretationAlert = alert,
        )
    }
}

// ---------------------------------------------------------------------------
// Score de Glasgow
// ---------------------------------------------------------------------------

class GlasgowTool : ClinicalTool {
    override val id = "glasgow"
    override val title = "Score de Glasgow"
    override val subtitle = "Évaluation du niveau de conscience (adulte)"
    override val category = "Neurologie"
    override val reference = "Glasgow = Y (1–4) + V (1–5) + M (1–6), total de 3 à 15."

    override val inputs = listOf(
        ChoiceInput(
            "yeux", "Ouverture des yeux",
            listOf(
                "Spontanée (4)",
                "À la demande (3)",
                "À la douleur (2)",
                "Aucune (1)",
            ),
        ),
        ChoiceInput(
            "verbal", "Réponse verbale",
            listOf(
                "Orientée (5)",
                "Confuse (4)",
                "Inappropriée (3)",
                "Incompréhensible (2)",
                "Aucune (1)",
            ),
        ),
        ChoiceInput(
            "moteur", "Réponse motrice",
            listOf(
                "Aux ordres (6)",
                "Orientée à la douleur (5)",
                "Évitement à la douleur (4)",
                "Flexion à la douleur (3)",
                "Extension à la douleur (2)",
                "Aucune (1)",
            ),
        ),
    )

    override fun compute(values: Map<String, Double>): ToolResult? {
        val yeux = 4 - (values.choice("yeux") ?: return null).coerceIn(0, 3)
        val verbal = 5 - (values.choice("verbal") ?: return null).coerceIn(0, 4)
        val moteur = 6 - (values.choice("moteur") ?: return null).coerceIn(0, 5)
        val total = yeux + verbal + moteur

        val (interpretation, alert) = when {
            total <= 8 -> "Coma — protection des voies aériennes à évaluer sans délai" to ToolAlert.DANGER
            total <= 12 -> "Altération modérée de la conscience" to ToolAlert.WARNING
            total <= 14 -> "Altération légère de la conscience" to ToolAlert.INFO
            else -> "Conscience normale" to ToolAlert.NONE
        }

        return ToolResult(
            outputs = listOf(
                ToolOutput("Glasgow", formatInt(total.toDouble()), "/ 15", alert = alert),
                ToolOutput("Détail", "Y$yeux · V$verbal · M$moteur", ""),
            ),
            interpretation = interpretation,
            interpretationAlert = alert,
        )
    }
}

// ---------------------------------------------------------------------------
// Clairance de la créatinine (Cockcroft-Gault)
// ---------------------------------------------------------------------------

class CockcroftTool : ClinicalTool {
    override val id = "cockcroft"
    override val title = "Clairance de la créatinine"
    override val subtitle = "Cockcroft-Gault — adaptation posologique"
    override val category = "Rénal"
    override val reference =
        "Cockcroft-Gault : (140 − âge) × poids × k / créatinine (µmol/L), k = 1,23 (homme) ou 1,04 (femme). " +
            "Non indexée à la surface corporelle."

    override val inputs = listOf(
        NumberInput("age", "Âge", "ans", default = 65.0, min = 18.0, max = 110.0, decimals = 0),
        NumberInput("poids", "Poids", "kg", default = 70.0, min = 20.0, max = 300.0, decimals = 0),
        NumberInput("creat", "Créatinine plasmatique", "µmol/L", default = 90.0, min = 10.0, max = 2000.0, decimals = 0),
        ChoiceInput("sexe", "Sexe", listOf("Homme", "Femme")),
    )

    override fun compute(values: Map<String, Double>): ToolResult? {
        val age = values.number("age", 18.0, 110.0) ?: return null
        val poids = values.number("poids", 20.0, 350.0) ?: return null
        val creat = values.number("creat", 5.0, 3000.0) ?: return null
        val homme = (values.choice("sexe") ?: 0) == 0

        val k = if (homme) 1.23 else 1.04
        val clairance = (140.0 - age) * poids * k / creat

        val (interpretation, alert) = when {
            clairance < 15 -> "Insuffisance rénale terminale — avis néphrologique, adaptation majeure des posologies" to ToolAlert.DANGER
            clairance < 30 -> "Insuffisance rénale sévère — adaptation des posologies indispensable" to ToolAlert.DANGER
            clairance < 60 -> "Insuffisance rénale modérée — vérifier chaque molécule" to ToolAlert.WARNING
            clairance < 90 -> "Fonction rénale légèrement diminuée" to ToolAlert.INFO
            else -> "Fonction rénale conservée" to ToolAlert.NONE
        }

        return ToolResult(
            outputs = listOf(
                ToolOutput("Clairance", format(clairance, 0), "mL/min", alert = alert),
                ToolOutput("Formule", if (homme) "k = 1,23 (homme)" else "k = 1,04 (femme)", ""),
            ),
            interpretation = interpretation,
            interpretationAlert = alert,
        )
    }
}

// ---------------------------------------------------------------------------
// Natrémie corrigée (hyperglycémie)
// ---------------------------------------------------------------------------

class CorrectedSodiumTool : ClinicalTool {
    override val id = "natremie"
    override val title = "Natrémie corrigée"
    override val subtitle = "Correction de l'hyponatrémie dilutive par la glycémie"
    override val category = "Métabolique"
    override val reference =
        "Na corrigé = Na + 1,6 × (glycémie en mmol/L − 5,5) / 5,5 ; 1 g/L de glucose ≈ 5,55 mmol/L."

    override val inputs = listOf(
        NumberInput("na", "Natrémie mesurée", "mmol/L", default = 132.0, min = 90.0, max = 190.0, decimals = 0),
        NumberInput("glycemie", "Glycémie", "g/L", default = 1.0, min = 0.1, max = 15.0, decimals = 2),
    )

    override fun compute(values: Map<String, Double>): ToolResult? {
        val na = values.number("na", 80.0, 200.0) ?: return null
        val glycemie = values.number("glycemie", 0.1, 20.0) ?: return null

        val glycemieMmol = glycemie * 5.551
        val corrected = na + 1.6 * (glycemieMmol - 5.5) / 5.5
        val delta = corrected - na

        val (interpretation, alert) = when {
            corrected < 120 -> "Hyponatrémie sévère corrigée — risque neurologique" to ToolAlert.DANGER
            corrected < 130 -> "Hyponatrémie modérée corrigée" to ToolAlert.WARNING
            corrected > 150 -> "Hypernatrémie corrigée" to ToolAlert.DANGER
            corrected > 145 -> "Hypernatrémie modérée corrigée" to ToolAlert.WARNING
            else -> "Natrémie corrigée dans les valeurs usuelles" to ToolAlert.NONE
        }

        return ToolResult(
            outputs = listOf(
                ToolOutput("Na corrigé", format(corrected, 0), "mmol/L", alert = alert),
                ToolOutput("Gain lié au glucose", "+" + format(abs(delta), 1), "mmol/L"),
                ToolOutput("Glycémie", format(glycemieMmol, 1), "mmol/L"),
            ),
            interpretation = interpretation,
            interpretationAlert = alert,
        )
    }
}

// ---------------------------------------------------------------------------
// SOFA
// ---------------------------------------------------------------------------

class SofaTool : ClinicalTool {
    override val id = "sofa"
    override val title = "Score SOFA"
    override val subtitle = "Défaillance d'organe — 6 systèmes, 0 à 24 points"
    override val category = "Scores"
    override val reference =
        "SOFA (Vincent 1996) : respiration, coagulation, foie, SNC, hémodynamique, rein. " +
            "Une augmentation ≥ 2 points définit la défaillance d'organe dans le sepsis (Sepsis-3)."

    override val inputs = listOf(
        NumberInput("pf", "PaO₂ / FiO₂", "", default = 300.0, min = 20.0, max = 700.0, decimals = 0),
        ChoiceInput(
            "support", "Support respiratoire",
            listOf("Aucun / oxygène standard", "O2 haut débit, VNI ou ventilation invasive"),
        ),
        NumberInput("plaquettes", "Plaquettes", "×10³/µL", default = 200.0, min = 1.0, max = 1500.0, decimals = 0),
        NumberInput("bilirubine", "Bilirubine totale", "µmol/L", default = 10.0, min = 0.0, max = 800.0, decimals = 0),
        ChoiceInput(
            "glasgow", "Glasgow",
            listOf("15", "13–14", "10–12", "6–9", "< 6"),
        ),
        ChoiceInput(
            "hemodynamique", "Hémodynamique",
            listOf(
                "PAS ≥ 70 mmHg",
                "PAS < 70 mmHg",
                "Dopamine ≤ 5 ou dobutamine (toute dose)",
                "Dopamine > 5 ou épinéphrine ≤ 0,1 ou noradrénaline ≤ 0,1 µg/kg/min",
                "Dopamine > 15 ou épinéphrine > 0,1 ou noradrénaline > 0,1 µg/kg/min",
            ),
        ),
        ChoiceInput(
            "renal", "Rein (créatinine ou diurèse)",
            listOf(
                "Créat < 106 µmol/L et diurèse ≥ 500 mL/j",
                "Créat 106–177 µmol/L",
                "Créat 178–309 µmol/L",
                "Créat 310–441 µmol/L ou diurèse < 500 mL/j",
                "Créat ≥ 442 µmol/L ou diurèse < 200 mL/j",
            ),
        ),
    )

    override fun compute(values: Map<String, Double>): ToolResult? {
        val pf = values.number("pf", 10.0, 800.0) ?: return null
        val supportIndex = values.choice("support") ?: 0
        val plaquettes = values.number("plaquettes", 1.0, 2000.0) ?: return null
        val bilirubine = values.number("bilirubine", 0.0, 1000.0) ?: return null
        val glasgow = values.choice("glasgow") ?: 0
        val hemo = values.choice("hemodynamique") ?: 0
        val renal = values.choice("renal") ?: 0

        val respiration = if (supportIndex == 1) {
            when {
                pf < 100 -> 4
                pf < 200 -> 3
                else -> 2
            }
        } else {
            when {
                pf >= 400 -> 0
                pf >= 300 -> 1
                else -> 2
            }
        }

        val coagulation = when {
            plaquettes < 20 -> 4
            plaquettes < 50 -> 3
            plaquettes < 100 -> 2
            plaquettes < 150 -> 1
            else -> 0
        }

        val foie = when {
            bilirubine >= 205 -> 4
            bilirubine >= 102 -> 3
            bilirubine >= 34 -> 2
            bilirubine >= 20 -> 1
            else -> 0
        }

        val snc = glasgow.coerceIn(0, 4)
        val hemodynamique = hemo.coerceIn(0, 4)
        val rein = renal.coerceIn(0, 4)

        val total = respiration + coagulation + foie + snc + hemodynamique + rein

        val (interpretation, alert) = when {
            total >= 13 -> "Défaillance multiviscérale critique" to ToolAlert.DANGER
            total >= 10 -> "Défaillance sévère" to ToolAlert.DANGER
            total >= 7 -> "Défaillance intermédiaire" to ToolAlert.WARNING
            total >= 2 -> "Défaillance d'organe" to ToolAlert.WARNING
            else -> "Pas de défaillance significative" to ToolAlert.NONE
        }

        return ToolResult(
            outputs = listOf(
                ToolOutput("SOFA total", formatInt(total.toDouble()), "/ 24", alert = alert),
                ToolOutput("Respiration", "$respiration", "P/F ${formatInt(pf)}"),
                ToolOutput("Coagulation", "$coagulation", "plaquettes ${formatInt(plaquettes)}"),
                ToolOutput("Foie", "$foie", "bilirubine ${formatInt(bilirubine)} µmol/L"),
                ToolOutput("SNC", "$snc", "Glasgow ${glasgowLabel(glasgow)}"),
                ToolOutput("Hémodynamique", "$hemodynamique", ""),
                ToolOutput("Rein", "$rein", ""),
            ),
            interpretation = interpretation,
            interpretationAlert = alert,
        )
    }

    private fun glasgowLabel(index: Int): String = when (index) {
        0 -> "15"
        1 -> "13–14"
        2 -> "10–12"
        3 -> "6–9"
        else -> "< 6"
    }
}
