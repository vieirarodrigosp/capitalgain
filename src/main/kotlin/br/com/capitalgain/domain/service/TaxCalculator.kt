package br.com.capitalgain.domain.service

import br.com.capitalgain.config.TaxProperties
import java.math.BigDecimal

class TaxCalculator(private val taxProperties: TaxProperties) {
  fun calculate(profit: BigDecimal, revenue: BigDecimal): BigDecimal {
    return when {
      profit <= BigDecimal.ZERO -> BigDecimal.ZERO
      revenue <= taxProperties.exemptionLimit -> BigDecimal.ZERO
      else -> profit.multiply(taxProperties.rate)
    }
  }
}
