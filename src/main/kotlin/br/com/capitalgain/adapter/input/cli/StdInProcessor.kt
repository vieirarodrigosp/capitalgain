  package br.com.capitalgain.adapter.input.cli

  import br.com.capitalgain.application.CalculateCapitalGainUseCase
  import br.com.capitalgain.config.TaxProperties
  import br.com.capitalgain.domain.model.Operation
  import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
  import com.fasterxml.jackson.module.kotlin.readValue
  import kotlinx.coroutines.async
  import kotlinx.coroutines.coroutineScope

  class StdInProcessor(private val taxProperties: TaxProperties) {
    private val objectMapper = jacksonObjectMapper()

    suspend fun run() = coroutineScope {
      val lines = generateSequence(::readLine).takeWhile { it.isNotBlank() }.toList()

      val deferredResults = lines.map { line ->
        async {
          val operations: List<Operation> = objectMapper.readValue(line)
          val useCase = CalculateCapitalGainUseCase(taxProperties)
          val result = useCase.execute(operations)
          objectMapper.writeValueAsString(result)
        }
      }

      deferredResults.forEach {
        println(it.await())
      }
    }
  }
