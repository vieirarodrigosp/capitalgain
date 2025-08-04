package br.com.capitalgain.domain.service

import br.com.capitalgain.config.TaxProperties
import java.math.BigDecimal

class LossHandler(private val taxProperties: TaxProperties) {
  private var accumulatedLoss = BigDecimal.ZERO.setScale(taxProperties.scale, taxProperties.roundingMode)

  fun applyLoss(profit: BigDecimal): BigDecimal {
    var adjustedProfit = profit
    if (accumulatedLoss > BigDecimal.ZERO) {
      if (adjustedProfit > accumulatedLoss) {
        adjustedProfit -= accumulatedLoss
        accumulatedLoss = BigDecimal.ZERO
      } else {
        accumulatedLoss -= adjustedProfit
        adjustedProfit = BigDecimal.ZERO
      }
    }

    if (adjustedProfit < BigDecimal.ZERO) {
      accumulatedLoss += adjustedProfit.abs()
      adjustedProfit = BigDecimal.ZERO
    }

    return adjustedProfit.setScale(taxProperties.scale, taxProperties.roundingMode)
  }
}
