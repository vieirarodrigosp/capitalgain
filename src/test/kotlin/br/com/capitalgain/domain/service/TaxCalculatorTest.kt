package br.com.capitalgain.domain.service

import br.com.capitalgain.config.TaxProperties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.math.RoundingMode

class TaxCalculatorTest {
  private val taxProps = TaxProperties(
    exemptionLimit = BigDecimal("20000.00"),
    rate = BigDecimal("0.20"),
    scale = 2,
    roundingMode = RoundingMode.HALF_UP
  )

  private val calculator = TaxCalculator(taxProps)

  @Test
  fun `should return zero tax when profit is zero`() {
    val result = calculator.calculate(BigDecimal.ZERO, BigDecimal("25000"))
    assertEquals(BigDecimal.ZERO, result)
  }

  @Test
  fun `should return zero tax when profit positive but below exemption`() {
    val result = calculator.calculate(BigDecimal("5000"), BigDecimal("15000"))
    assertEquals(BigDecimal.ZERO, result)
  }

  @Test
  fun `should return tax when above exemption and profit positive`() {
    val result = calculator.calculate(BigDecimal("10000"), BigDecimal("30000"))
    assertEquals(BigDecimal("2000.00"), result.setScale(2))
  }
}