package com.example.smartwristdemo

data class RiskAnswers(
    val age: Int = 0,
    val isMale: Boolean = false,
    val hadGestationalDiabetes: Boolean = false,
    val familyHistory: Boolean = false,
    val highBloodPressure: Boolean = false,
    val physicallyActive: Boolean = true,
    val heightCm: Double = 170.0,
    val weightKg: Double = 70.0
)

data class RiskResult(
    val score: Int,
    val isElevated: Boolean,
    val message: String,
    val vitalsFlagRaised: Boolean = false
)

object DiabetesRiskCalculator {

    fun bmi(heightCm: Double, weightKg: Double): Double {
        val heightM = heightCm / 100.0
        if (heightM <= 0) return 0.0
        return weightKg / (heightM * heightM)
    }

    private fun bmiPoints(bmiValue: Double): Int = when {
        bmiValue < 25.0 -> 0
        bmiValue < 30.0 -> 1
        bmiValue < 40.0 -> 2
        else -> 3
    }

    private fun agePoints(age: Int): Int = when {
        age < 40 -> 0
        age < 50 -> 1
        age < 60 -> 2
        else -> 3
    }

    fun calculate(
        answers: RiskAnswers,
        avgBpm: Int? = null,
        avgTemp: Double? = null
    ): RiskResult {
        var score = 0
        score += agePoints(answers.age)
        score += if (answers.isMale) 1 else 0
        score += if (!answers.isMale && answers.hadGestationalDiabetes) 1 else 0
        score += if (answers.familyHistory) 1 else 0
        score += if (answers.highBloodPressure) 1 else 0
        score += if (!answers.physicallyActive) 1 else 0
        score += bmiPoints(bmi(answers.heightCm, answers.weightKg))

        var vitalsFlagRaised = false
        if ((avgBpm != null && avgBpm > 100) || (avgTemp != null && avgTemp > 37.5)) {
            score += 1
            vitalsFlagRaised = true
        }

        val elevated = score >= 5
        val message = if (elevated) {
            "Elevated risk. This is a screening indicator, not a diagnosis. Consider discussing with a healthcare provider and requesting an HbA1c or fasting glucose test."
        } else {
            "Lower risk based on this screener. Still worth periodic reassessment, especially if other risk factors appear over time."
        }

        return RiskResult(score, elevated, message, vitalsFlagRaised)
    }
}
