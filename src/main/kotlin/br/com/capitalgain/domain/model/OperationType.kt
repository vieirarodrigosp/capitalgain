package br.com.capitalgain.domain.model

import com.fasterxml.jackson.annotation.JsonCreator

enum class OperationType {
  BUY, SELL;

  companion object {
    @JsonCreator
    @JvmStatic
    fun from(value: String): OperationType =
      value.uppercase().let { OperationType.valueOf(it) }
  }
}