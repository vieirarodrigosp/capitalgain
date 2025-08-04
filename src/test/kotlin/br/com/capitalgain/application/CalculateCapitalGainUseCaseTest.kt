package br.com.capitalgain.application

import br.com.capitalgain.config.TaxProperties
import br.com.capitalgain.domain.model.Operation
import br.com.capitalgain.domain.model.OperationType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.math.RoundingMode

class CalculateCapitalGainUseCaseTest {

  private val taxProperties = TaxProperties(
    exemptionLimit = BigDecimal("20000.00"),
    rate = BigDecimal("0.20"),
    scale = 2,
    roundingMode = RoundingMode.HALF_UP
  )

  private val useCase = CalculateCapitalGainUseCase(taxProperties)

  @Test
  fun `should return zero tax for sell below exemption limit`() {
    val operations = listOf(
      Operation(OperationType.BUY, unitCost = BigDecimal("10.00"), quantity = 10000),
      Operation(OperationType.SELL, unitCost = BigDecimal("15.00"), quantity = 1000) // 15k < 20k
    )

    val result = useCase.execute(operations)

    assertEquals(BigDecimal.ZERO.setScale(2), result[1].tax)
  }

  @Test
  fun `should calculate tax for sell above exemption limit`() {
    val operations = listOf(
      Operation(OperationType.BUY, unitCost = BigDecimal("10.00"), quantity = 10000),
      Operation(OperationType.SELL, unitCost = BigDecimal("30.00"), quantity = 1000) // 30k > 20k
    )

    val result = useCase.execute(operations)
    // lucro = (30 - 10) * 1000 = 20_000
    // imposto = 20_000 * 0.20 = 4000
    assertEquals(BigDecimal("4000.00"), result[1].tax)
  }

  @Test
  fun `should return zero tax when there is a loss`() {
    val operations = listOf(
      Operation(OperationType.BUY, unitCost = BigDecimal("10.00"), quantity = 1000),
      Operation(OperationType.SELL, unitCost = BigDecimal("5.00"), quantity = 1000) // prejuízo
    )

    val result = useCase.execute(operations)

    assertEquals(BigDecimal.ZERO.setScale(2), result[1].tax)
  }
}
