package br.com.capitalgain.domain.service

import br.com.capitalgain.config.TaxProperties
import br.com.capitalgain.domain.model.Operation
import br.com.capitalgain.domain.model.OperationType
import br.com.capitalgain.domain.model.TaxResult
import br.com.capitalgain.domain.validator.OperationValidator

class CapitalGainCalculator(
  private val taxProperties: TaxProperties,
  private val lossHandler: LossHandler = LossHandler(taxProperties),
  private val portfolio: Portfolio = Portfolio(taxProperties)
) {
  fun calculate(operations: List<Operation>): List<TaxResult> {
    return operations.map { op ->
      OperationValidator.validate(op, portfolio.getQuantityHeld())
      when (op.operation) {
        OperationType.BUY -> {
          portfolio.buy(op)
          TaxResult.ZERO(taxProperties)
        }

        OperationType.SELL -> {
          val profit = portfolio.sell(op)
          val adjustedProfit = lossHandler.applyLoss(profit)
          val tax = TaxCalculator(taxProperties).calculate(adjustedProfit, op.unitCost * op.quantity.toBigDecimal())
          TaxResult(tax.setScale(taxProperties.scale, taxProperties.roundingMode))
        }
      }
    }
  }
}
