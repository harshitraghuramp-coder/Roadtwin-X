package com.example.domain.engine

import com.example.data.model.SensitivityScenario
import com.example.data.model.SocioeconomicInputs
import com.example.data.model.SocioeconomicResult
import kotlin.math.pow

/**
 * Transparent Cost-Benefit Analysis (CBA), Net Present Value (NPV), Benefit-Cost Ratio (BCR),
 * and sensitivity analysis engine using editable assumptions.
 * All economic figures are strictly illustrative planning estimates.
 */
object SocioeconomicEngine {

    fun calculate(inputs: SocioeconomicInputs): SocioeconomicResult {
        val r = (inputs.discountRatePct / 100.0).coerceIn(0.0, 0.25)
        val n = inputs.horizonYears.coerceIn(1, 30)

        fun eval(benefitMult: Double, costMult: Double): Triple<Double, Double, Double> {
            val cap = inputs.capitalCostLakhs * costMult
            var pvCosts = cap
            var pvBenefits = 0.0
            val annualGrossBenefit = (inputs.annualSafetyValueProxyLakhs +
                inputs.annualAccessMedicalBenefitLakhs +
                inputs.annualTravelTimeChangeLakhs) * benefitMult
            val annualMaint = inputs.annualMaintenanceLakhs * costMult
            for (t in 1..n) {
                val df = (1.0 + r).pow(t.toDouble())
                pvCosts += annualMaint / df
                pvBenefits += annualGrossBenefit / df
            }
            return Triple(pvCosts, pvBenefits, pvBenefits - pvCosts)
        }

        val (pvCosts, pvBenefits, npv) = eval(1.0, 1.0)
        val bcr = if (pvCosts > 0.0) pvBenefits / pvCosts else 0.0

        val annualGross = inputs.annualSafetyValueProxyLakhs +
            inputs.annualAccessMedicalBenefitLakhs +
            inputs.annualTravelTimeChangeLakhs
        val annualNet = annualGross - inputs.annualMaintenanceLakhs

        var cumulative = -inputs.capitalCostLakhs
        var payback: Double? = null
        val flows = mutableListOf("Y0" to cumulative)
        for (t in 1..n) {
            cumulative += annualNet
            flows.add("Y$t" to cumulative)
            if (payback == null && cumulative >= 0.0 && annualNet > 0.0) {
                val prev = cumulative - annualNet
                payback = (t - 1) + (-prev / annualNet)
            }
        }

        val scenarios = listOf(
            Triple("Conservative (0.75× B, 1.15× C)", 0.75, 1.15),
            Triple("Base Case (1.00× B, 1.00× C)", 1.00, 1.00),
            Triple("Optimistic (1.25× B, 0.90× C)", 1.25, 0.90),
            Triple("High Cost Stress (1.00× B, 1.35× C)", 1.00, 1.35)
        ).map { (lbl, bm, cm) ->
            val (c, b, scNpv) = eval(bm, cm)
            SensitivityScenario(
                label = lbl,
                benefitMultiplier = bm,
                costMultiplier = cm,
                npvLakhs = scNpv,
                bcr = if (c > 0) b / c else 0.0
            )
        }

        return SocioeconomicResult(
            inputs = inputs,
            pvCostsLakhs = pvCosts,
            pvBenefitsLakhs = pvBenefits,
            npvLakhs = npv,
            benefitCostRatio = bcr,
            paybackYears = payback,
            sensitivityScenarios = scenarios,
            annualNetCashFlows = flows,
            disclaimer = "Illustrative socioeconomic planning estimate only. Never represents guaranteed monetary savings or validated economic valuations; edit assumptions to test uncertainty."
        )
    }
}
