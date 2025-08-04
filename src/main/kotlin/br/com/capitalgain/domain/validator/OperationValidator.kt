package br.com.capitalgain.domain.validator

import br.com.capitalgain.domain.model.Operation
import br.com.capitalgain.domain.model.OperationType
import java.math.BigDecimal

object OperationValidator {
  fun validate(op: Operation, quantityHeld: Int) {
    requireNotNull(op.operation) { "Operação não pode ser nula" }
    require(op.unitCost >= BigDecimal.ZERO) { "unitCost não pode ser negativo" }
    require(op.quantity > 0) { "quantity deve ser maior que zero" }

    if (op.operation == OperationType.SELL) {
      require(op.quantity <= quantityHeld) {
        "Quantidade a vender (${op.quantity}) excede a quantidade disponível ($quantityHeld)"
      }
    }
  }
}