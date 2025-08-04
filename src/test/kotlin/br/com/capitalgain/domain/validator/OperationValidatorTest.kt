package br.com.capitalgain.domain.validator

import br.com.capitalgain.domain.model.Operation
import br.com.capitalgain.domain.model.OperationType
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class OperationValidatorTest {
  @Test
  fun `should pass valid operation`() {
    val op1 = Operation(OperationType.BUY, BigDecimal("10.00"), 1000)
    OperationValidator.validate(op1, 1000)
  }

  @Test
  fun `should fail on negative unit cost`() {
    assertThrows(IllegalArgumentException::class.java) {
      val op1 = Operation(OperationType.BUY, BigDecimal("-1.00"), 100)
      OperationValidator.validate(op1, 1000)
    }
  }

  @Test
  fun `should fail on zero quantity`() {
    assertThrows(IllegalArgumentException::class.java) {
      val op1 = Operation(OperationType.BUY, BigDecimal("1.00"), 0)
      OperationValidator.validate(op1, 1000)
    }
  }

  @Test
  fun `should fail on sell more than held`() {
    assertThrows(IllegalArgumentException::class.java) {
      val op1 = Operation(OperationType.SELL, BigDecimal("10.00"), 200)
      OperationValidator.validate(op1, 100)
    }
  }
}