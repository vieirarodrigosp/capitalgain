package br.com.capitalgain.application

import br.com.capitalgain.config.TaxProperties
import br.com.capitalgain.domain.model.Operation
import br.com.capitalgain.domain.model.TaxResult
import br.com.capitalgain.domain.service.CapitalGainCalculator

class CalculateCapitalGainUseCase(
  taxProperties: TaxProperties
) {
  private val calculator = CapitalGainCalculator(taxProperties)

  fun execute(operations: List<Operation>): List<TaxResult> {
    return calculator.calculate(operations)
  }
}