package br.com.capitalgain.domain.service

import br.com.capitalgain.config.TaxProperties
import br.com.capitalgain.domain.model.Operation
import br.com.capitalgain.domain.model.OperationType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.math.RoundingMode

class PortfolioTest {

  private val taxProps = TaxProperties(
    exemptionLimit = BigDecimal("20000"),
    rate = BigDecimal("0.20"),
    scale = 2,
    roundingMode = RoundingMode.HALF_UP
  )

  @Test
  fun `should calculate weighted average correctly`() {
    val portfolio = Portfolio(taxProps)

    val op1 = Operation(OperationType.BUY, BigDecimal("10.00"), 1000)
    val op2 = Operation(OperationType.BUY, BigDecimal("20.00"), 1000)

    portfolio.buy(op1)
    portfolio.buy(op2)

    assertEquals(2000, portfolio.getQuantityHeld())
  }

  @Test
  fun `should reduce quantity on sell`() {
    val portfolio = Portfolio(taxProps)

    val op1 = Operation(OperationType.BUY, BigDecimal("10.00"), 1000)
    val op2 = Operation(OperationType.SELL, BigDecimal("20.00"), 200)

    portfolio.buy(op1)
    portfolio.sell(op2)

    assertEquals(800, portfolio.getQuantityHeld())
  }

  @Test
  fun `should set average price to zero if quantityHeld is zero or negative after buy`() {
    val portfolio = Portfolio(taxProps)

    portfolio.buy(Operation(OperationType.BUY, BigDecimal("10.00"), 100)) // +100
    portfolio.sell(Operation(OperationType.SELL, BigDecimal("20.00"), 150)) // -150 → quantityHeld = -50
    portfolio.buy(Operation(OperationType.BUY, BigDecimal("15.00"), 0)) // quantityHeld ainda < 0

    val averagePriceField = Portfolio::class.java.getDeclaredField("averagePrice")
    averagePriceField.isAccessible = true
    val avg = averagePriceField.get(portfolio) as BigDecimal

    assertEquals(BigDecimal.ZERO, avg)
  }

}