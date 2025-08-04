package br.com.capitalgain

import br.com.capitalgain.adapter.input.cli.StdInProcessor
import br.com.capitalgain.application.CalculateCapitalGainUseCase
import br.com.capitalgain.config.ConfigRoot
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import kotlinx.coroutines.runBlocking
import java.io.File

fun main() = runBlocking {
  val yamlMapper = ObjectMapper(YAMLFactory())
    .registerKotlinModule()
    .setPropertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)

  val config = yamlMapper.readValue(
    File("src/main/resources/application.yml"),
    ConfigRoot::class.java
  )

  val taxProps = config.capitalgain.tax

  StdInProcessor(taxProps).run()
}
