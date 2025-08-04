package br.com.capitalgain.e2e

import br.com.capitalgain.application.CalculateCapitalGainUseCase
import br.com.capitalgain.config.TaxProperties
import br.com.capitalgain.domain.model.Operation
import br.com.capitalgain.domain.model.TaxResult
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.math.RoundingMode

class CapitalGainE2ETest {

  private val objectMapper = jacksonObjectMapper().apply {
    configure(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, true)
  }

  private val taxProperties = TaxProperties(
    exemptionLimit = BigDecimal("20000.00"),
    rate = BigDecimal("0.20"),
    scale = 2,
    roundingMode = RoundingMode.HALF_UP
  )

  private val useCase = CalculateCapitalGainUseCase(taxProperties)

  @Test
  fun `should calculate capital gain correctly for all scenarios`() {
    val inputLines = readResourceLines("/input.txt")
    val expectedLines = readResourceLines("/expected_output.txt")

    assertEquals(inputLines.size, expectedLines.size, "Número de linhas de input/output deve ser igual")

    inputLines.forEachIndexed { index, inputLine ->
      val operations: List<Operation> = objectMapper.readValue(inputLine)
      val expectedTaxes: List<Map<String, BigDecimal>> = objectMapper.readValue(expectedLines[index])
      val actualTaxes: List<TaxResult> = useCase.execute(operations)

      assertEquals(expectedTaxes.size, actualTaxes.size, "Erro na linha ${index + 1}: tamanhos diferentes")

      expectedTaxes.forEachIndexed { i, expected ->
        val expectedTax = expected["tax"]?.setScale(taxProperties.scale, taxProperties.roundingMode)
        val actualTax = actualTaxes[i].tax.setScale(taxProperties.scale, taxProperties.roundingMode)

        assertTrue(
          expectedTax?.compareTo(actualTax) == 0,
          "Erro na linha ${index + 1}, item ${i + 1}: valor de imposto incorreto. Esperado: $expectedTax, Atual: $actualTax"
        )
      }
    }
  }

  private fun readResourceLines(path: String): List<String> {
    return this::class.java.getResource(path)
      ?.readText()
      ?.lines()
      ?.filter { it.isNotBlank() }
      ?: throw IllegalArgumentException("Recurso $path não encontrado")
  }
}
