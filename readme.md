# Capital Gain Calculator

## Descrição

Aplicação Kotlin/JVM que calcula o imposto sobre ganho de capital a partir de uma sequência de operações financeiras (compra e venda de ativos). A aplicação processa operações em lote, calcula a média ponderada do custo das compras, e calcula o imposto sobre o lucro das vendas, considerando isenção para vendas até R$ 20.000,00.

---

## Regras de Negócio

- **Operações**: São duas operações possíveis:
    - **BUY** (Compra): atualiza a quantidade de ativos e recalcula o preço médio ponderado.
    - **SELL** (Venda): calcula o lucro comparando o preço de venda com o preço médio ponderado, desconta a quantidade vendida e calcula o imposto se houver lucro.

      - **Média ponderada do preço**:  
        Sempre que uma operação de compra ocorre, o preço médio é recalculado assim:  

\[
\text{Nova média ponderada} = \frac{
(\text{Média ponderada atual} \times \text{Quantidade atual}) + (\text{Preço da compra} \times \text{Quantidade comprada})
}{
\text{Quantidade total após compra}
}
\]

- **Cálculo do imposto na venda**:  
  O imposto só é aplicado se:
    1. O lucro for positivo (preço de venda > preço médio).
    2. O valor total da venda for superior a R$ 20.000,00 (limite de isenção).  
       A alíquota usada é de 20% sobre o lucro.

- **Impostos para vendas abaixo do limite de isenção ou prejuízo** são zerados.

---

## Requisitos Técnicos

- **Linguagem:** Kotlin 1.8+ (rodando na JVM Java 21)
- **Java:** 21 (Amazon Corretto 21)
- **Build:** Maven 3.8+
- **Bibliotecas:**
    - Jackson (com módulo Kotlin e YAML) para desserializar configuração e entrada JSON/YAML.
    - kotlinx.coroutines para processamento assíncrono e concorrente.

- **Por que essas tecnologias?**
    - Kotlin + coroutines: escrita concisa, suporte nativo a concorrência assíncrona com código sequencial.
    - Java 21: última versão LTS, melhorias de performance e novas APIs.
    - Jackson: biblioteca padrão para JSON/YAML, com bom suporte a Kotlin.
    - Maven: padrão de mercado para gerenciamento de dependências e build.

---

## Configuração

### Arquivo de configuração (`src/main/resources/application.yml`)

```yaml
capitalgain:
  tax:
    exemption-limit: 20000.00
    rate: 0.20
    scale: 2
    rounding-mode: HALF_UP
```
   - exemption-limit: valor mínimo da venda para cálculo do imposto.
   - rate: percentual do imposto sobre lucro.
   - scale: número de casas decimais para arredondamento.
   - rounding-mode: modo de arredondamento (exemplo: HALF_UP).

---

## Como Rodar a Aplicação

### Via terminal (Maven)

1. Compile o projeto:

```bash
mvn clean package
```

1. Execute com entrada JSON pelo terminal:

```bash
echo '[{"operation":"buy","unit-cost":10.00,"quantity":10000},{"operation":"sell","unit-cost":20.00,"quantity":5000}]' | mvn exec:java  
```

### Via IDE (IntelliJ IDEA)

1. Importe o projeto Maven no IntelliJ.

2. Configure a execução para a classe principal `br.com.capitalgain.MainKt`.

3. Verifique se o arquivo `application.yml` está no diretório `src/main/resources`.

4. Usando um arquivo com JSON. Crie um arquivo input.txt com:

``` input.txt
[{"operation":"buy","unit-cost":10.00,"quantity":10000},{"operation":"sell","unit-cost":20.00,"quantity":5000}]
[{"operation":"buy","unit-cost":20.00,"quantity":10000},{"operation":"sell","unit-cost":10.00,"quantity":5000}]
```

5. Vá em Run > Edit Configurations.

6. Clique em sua configuração de execução.

7. Vá em "Modify options" > marque "Redirect input from".

8. Aponte para o arquivo input.txt.

---

## Como a aplicação funciona por dentro

1. **Leitura da configuração**  
   A aplicação carrega o arquivo `application.yml` usando Jackson YAML, mapeando para as classes `ConfigRoot` e `TaxProperties`, que contêm as propriedades de imposto (limite de isenção, taxa, escala e modo de arredondamento).

2. **Entrada e Processamento**  
   A classe `StdInProcessor` lê linhas JSON da entrada padrão (`stdin`). Cada linha representa uma lista de operações financeiras (compra ou venda). Essas linhas são processadas concorrentemente com coroutines.

3. **Cálculo do imposto**  
   O caso de uso `CalculateCapitalGainUseCase` delega para o serviço `CapitalGainCalculator`, que mantém estado interno:
    - Quantidade de ações mantidas
    - Preço médio ponderado das ações

   Para cada operação:
    - **Compra (BUY):** atualiza a quantidade e recalcula o preço médio ponderado.
    - **Venda (SELL):** calcula o lucro e o imposto aplicável:
        - Se o lucro for negativo ou a venda for menor que o limite de isenção (`exemption-limit`), o imposto é zero.
        - Caso contrário, o imposto é a taxa (`rate`) multiplicada pelo lucro.

   O resultado é arredondado usando as propriedades `scale` e `roundingMode` da configuração.

4. **Saída**  
   Após processar cada linha, a aplicação imprime o resultado em JSON na saída padrão.

---

## Considerações Técnicas

- **Java 21:** versão moderna, com melhorias de desempenho e segurança.
- **Kotlin:** linguagem para simplificar e tornar o código mais conciso e seguro.
- **Coroutines:** para concorrência leve e eficiente na leitura e processamento das entradas.
- **Jackson + Jackson YAML:** para ler configurações YAML e fazer serialização/deserialização JSON.
- **Maven:** gerenciamento de dependências e execução.

---