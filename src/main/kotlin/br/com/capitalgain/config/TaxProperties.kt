package br.com.capitalgain.config

import java.math.BigDecimal
import java.math.RoundingMode

data class ConfigRoot(
  val capitalgain: CapitalGainConfig
)

data class CapitalGainConfig(
  val tax: TaxProperties
)

data class TaxProperties(
  val exemptionLimit: BigDecimal,
  val rate: BigDecimal,
  val scale: Int,
  val roundingMode: RoundingMode
)