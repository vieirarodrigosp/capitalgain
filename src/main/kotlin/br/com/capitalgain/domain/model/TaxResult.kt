package br.com.capitalgain.domain.model

import br.com.capitalgain.config.TaxProperties
import java.math.BigDecimal

data class TaxResult(val tax: BigDecimal) {
  companion object {
    fun ZERO(taxProperties: TaxProperties): TaxResult {
      return TaxResult(BigDecimal.ZERO.setScale(taxProperties.scale, taxProperties.roundingMode))
    }
  }
}