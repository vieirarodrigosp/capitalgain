package br.com.capitalgain.domain.service

import br.com.capitalgain.config.TaxProperties
import br.com.capitalgain.domain.model.Operation
import java.math.BigDecimal

class Portfolio(private val taxProperties: TaxProperties) {
  private var quantityHeld = 0
  private var averagePrice = BigDecimal.ZERO.setScale(taxProperties.scale, taxProperties.roundingMode)

  fun buy(op: Operation) {
    val totalCost = averagePrice * quantityHeld.toBigDecimal()
    val buyCost = op.unitCost * op.quantity.toBigDecimal()
    quantityHeld += op.quantity
    averagePrice = if (quantityHeld > 0) {
      (totalCost + buyCost).divide(quantityHeld.toBigDecimal(), taxProperties.scale, taxProperties.roundingMode)
    } else BigDecimal.ZERO
  }

  fun sell(op: Operation): BigDecimal {
    val sellRevenue = op.unitCost * op.quantity.toBigDecimal()
    val costBasis = averagePrice * op.quantity.toBigDecimal()
    quantityHeld -= op.quantity
    return sellRevenue - costBasis
  }

  fun getQuantityHeld(): Int = quantityHeld
}
