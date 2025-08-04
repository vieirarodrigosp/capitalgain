package br.com.capitalgain.domain.service

import br.com.capitalgain.config.TaxProperties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.math.RoundingMode

class LossHandlerTest {

  private val taxProps = TaxProperties(
    exemptionLimit = BigDecimal("20000"),
    rate = BigDecimal("0.20"),
    scale = 2,
    roundingMode = RoundingMode.HALF_UP
  )

  @Test
  fun `should apply no loss when none accumulated`() {
    val handler = LossHandler(taxProps)
    val profit = BigDecimal("10000")
    val adjusted = handler.applyLoss(profit)
    assertEquals(BigDecimal("10000.00"), adjusted)
  }

  @Test
  fun `should reduce profit with accumulated loss`() {
    val handler = LossHandler(taxProps)
    handler.applyLoss(BigDecimal("-8000")) // acumula prejuizo
    val adjusted = handler.applyLoss(BigDecimal("10000"))
    assertEquals(BigDecimal("2000.00"), adjusted)
  }

  @Test
  fun `should consume full profit when loss is greater`() {
    val handler = LossHandler(taxProps)
    handler.applyLoss(BigDecimal("-12000")) // acumula prejuizo
    val adjusted = handler.applyLoss(BigDecimal("8000"))
    assertEquals(BigDecimal("0.00"), adjusted)
  }

  @Test
  fun `should accumulate more loss when profit is negative`() {
    val handler = LossHandler(taxProps)
    handler.applyLoss(BigDecimal("-5000"))
    val adjusted = handler.applyLoss(BigDecimal("-2000"))
    assertEquals(BigDecimal("0.00"), adjusted)
  }
}
