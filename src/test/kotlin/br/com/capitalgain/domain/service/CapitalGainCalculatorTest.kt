package br.com.capitalgain.domain.service

import br.com.capitalgain.config.TaxProperties
import br.com.capitalgain.domain.model.Operation
import br.com.capitalgain.domain.model.OperationType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.math.RoundingMode

class CapitalGainCalculatorTest {

  private val taxProperties = TaxProperties(
    exemptionLimit = BigDecimal("20000.00"),
    rate = BigDecimal("0.20"),
    scale = 2,
    roundingMode = RoundingMode.HALF_UP
  )

  private fun op(type: OperationType, unitCost: Double, quantity: Int) =
    Operation(type, BigDecimal.valueOf(unitCost), quantity)

  private fun result(vararg taxes: Double) =
    taxes.map { BigDecimal.valueOf(it).setScale(2) }

  @Test
  fun `Case 1 - all zero taxes`() {
    val operations = listOf(
      op(OperationType.BUY, 10.00, 100),
      op(OperationType.SELL, 15.00, 50),
      op(OperationType.SELL, 15.00, 50)
    )
    val expected = result(0.0, 0.0, 0.0)
    assertEquals(expected, CapitalGainCalculator(taxProperties).calculate(operations).map { it.tax })
  }

  @Test
  fun `Case 2 - one taxable gain`() {
    val operations = listOf(
      op(OperationType.BUY, 10.00, 10000),
      op(OperationType.SELL, 20.00, 5000),
      op(OperationType.SELL, 5.00, 5000)
    )
    val expected = result(0.0, 10000.0, 0.0)
    assertEquals(expected, CapitalGainCalculator(taxProperties).calculate(operations).map { it.tax })
  }

  @Test
  fun `Case 3 - carry loss to next gain`() {
    val operations = listOf(
      op(OperationType.BUY, 10.00, 10000),
      op(OperationType.SELL, 5.00, 5000),
      op(OperationType.SELL, 20.00, 3000)
    )
    val expected = result(0.0, 0.0, 1000.0)
    assertEquals(expected, CapitalGainCalculator(taxProperties).calculate(operations).map { it.tax })
  }

  @Test
  fun `Case 4 - no gain or loss`() {
    val operations = listOf(
      op(OperationType.BUY, 10.00, 10000),
      op(OperationType.BUY, 25.00, 5000),
      op(OperationType.SELL, 15.00, 10000)
    )
    val expected = result(0.0, 0.0, 0.0)
    assertEquals(expected, CapitalGainCalculator(taxProperties).calculate(operations).map { it.tax })
  }

  @Test
  fun `Case 5 - taxable only on second sell`() {
    val operations = listOf(
      op(OperationType.BUY, 10.00, 10000),
      op(OperationType.BUY, 25.00, 5000),
      op(OperationType.SELL, 15.00, 10000),
      op(OperationType.SELL, 25.00, 5000)
    )
    val expected = result(0.0, 0.0, 0.0, 10000.0)
    assertEquals(expected, CapitalGainCalculator(taxProperties).calculate(operations).map { it.tax })
  }

  @Test
  fun `Case 6 - multiple sells with accumulated loss`() {
    val operations = listOf(
      op(OperationType.BUY, 10.00, 10000),
      op(OperationType.SELL, 2.00, 5000),
      op(OperationType.SELL, 20.00, 2000),
      op(OperationType.SELL, 20.00, 2000),
      op(OperationType.SELL, 25.00, 1000)
    )
    val expected = result(0.0, 0.0, 0.0, 0.0, 3000.0)
    assertEquals(expected, CapitalGainCalculator(taxProperties).calculate(operations).map { it.tax })
  }

  @Test
  fun `Case 8 - two distinct taxable gains`() {
    val operations = listOf(
      op(OperationType.BUY, 10.00, 10000),
      op(OperationType.SELL, 50.00, 10000),
      op(OperationType.BUY, 20.00, 10000),
      op(OperationType.SELL, 50.00, 10000)
    )
    val expected = result(0.0, 80000.0, 0.0, 60000.0)
      assertEquals(expected, CapitalGainCalculator(taxProperties).calculate(operations).map { it.tax })
  }

  @Test
  fun `invalid inputs - empty operations`() {
    val result = CapitalGainCalculator(taxProperties).calculate(emptyList())
    assertEquals(emptyList<BigDecimal>(), result.map { it.tax })
  }

  @Test
  fun `invalid quantity or price should throw`() {
    try {
      CapitalGainCalculator(taxProperties).calculate(
        listOf(op(OperationType.SELL, -10.0, 100))
      )
      assert(false) { "Should throw ArithmeticException or IllegalArgumentException" }
    } catch (e: Exception) {
      assert(true)
    }
  }
}
