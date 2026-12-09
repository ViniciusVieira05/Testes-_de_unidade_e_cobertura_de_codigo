# Atividade prática — Testes de unidade e cobertura de código

**Disciplina:** Engenharia de Software III — Testes de Software
**Projeto:** `projeto-loja` / classe `LojaService`
**Ferramentas:** JUnit 5 (5.11.4), JaCoCo (0.8.14), Maven

## Como executar

```
mvn test
mvn clean verify -Dmaven.test.failure.ignore=true
```

Os testes estão em `src/test/java/br/edu/ifpi/LojaServiceTest.java`, organizados em classes `@Nested` (uma por questão) e escritos no padrão **Arrange, Act, Assert**. Os valores `double` são comparados com tolerância de `0.0001`. O código de produção **não foi alterado**.

**Resultado de `mvn test`:** 33 testes, 28 aprovados e **5 reprovados**. As 5 falhas indicam defeitos reais da implementação (ver seção "Divergências encontradas").

> Como as falhas interrompem o `mvn clean verify`, o relatório do JaCoCo pode ser gerado sem alterar o código com:
> `mvn clean verify -Dmaven.test.failure.ignore=true`
> O relatório fica em `target/site/jacoco/index.html`.

---

## Questão 01 — `calcularDesconto(double valor)`

### Classes de equivalência

| Classe | Faixa | Resultado esperado |
|---|---|---|
| CE1 (válida) | 0,00 ≤ valor < 100,00 | desconto = 0 |
| CE2 (válida) | 100,00 ≤ valor ≤ 199,99 | desconto = 5% do valor |
| CE3 (válida) | valor ≥ 200,00 | desconto = 10% do valor |
| CE4 (inválida) | valor < 0 | fora do escopo (o enunciado considera só valores não negativos) |

**Fronteiras:** R$ 100,00 e R$ 200,00. Com duas casas decimais, os valores vizinhos são ±0,01.

### Casos de teste

| ID | Entrada | Resultado esperado | Técnica | Obtido | Situação |
|---|---|---|---|---|---|
| CT01-01 | 50,00 | 0,00 | Classe de equivalência (CE1) | 0,00 | ✅ |
| CT01-02 | 150,00 | 7,50 | Classe de equivalência (CE2) | 7,50 | ✅ |
| CT01-03 | 250,00 | 25,00 | Classe de equivalência (CE3) | 25,00 | ✅ |
| CT01-04 | 99,99 | 0,00 | Valor limite (abaixo de 100) | 0,00 | ✅ |
| CT01-05 | 100,00 | 5,00 | Valor limite (em 100) | 5,00 | ✅ |
| CT01-06 | 100,01 | 5,0005 | Valor limite (acima de 100) | 5,0005 | ✅ |
| CT01-07 | 199,99 | 9,9995 | Valor limite (abaixo de 200) | 9,9995 | ✅ |
| CT01-08 | 200,00 | **20,00** | Valor limite (em 200) | **10,00** | ❌ |
| CT01-09 | 200,01 | 20,001 | Valor limite (acima de 200) | 20,001 | ✅ |

### Cobertura antes e depois dos testes de fronteira

| Momento | Instruções | Ramos | Defeito detectado? |
|---|---|---|---|
| Sem testes | 0% | 0% (0/4) | Não |
| Só casos representativos (CT01-01 a 03) | 100% | 100% (4/4) | **Não** |
| Com fronteiras (CT01-01 a 09) | 100% | 100% (4/4) | **Sim** (CT01-08) |

**Análise:** os três casos representativos já executam os dois `if` nos lados verdadeiro e falso, então a cobertura chega a 100% antes de qualquer teste de fronteira. Os testes de fronteira **não aumentaram a cobertura**, mas foram os únicos a encontrar o defeito: a implementação usa `valor > 200.0` quando a especificação exige `valor >= 200.0`.

---

## Questão 02 — `calcularFrete(double valor, boolean clientePremium)`

### Casos de teste

| ID | Entrada (valor, premium) | Resultado esperado | Técnica / ramo exercitado | Obtido | Situação |
|---|---|---|---|---|---|
| CT02-01 | 150,00, true | 10,00 | Ramo `valor>=300` F → `premium` V | 10,00 | ✅ |
| CT02-02 | 150,00, false | 20,00 | Ramo `valor>=300` F → `premium` F | 20,00 | ✅ |
| CT02-03 | 400,00, false | 0,00 | Ramo `valor>=300` V | 0,00 | ✅ |
| CT02-04 | 400,00, true | 0,00 | Ramo `valor>=300` V (premium não interfere) | 0,00 | ✅ |
| CT02-05 | 299,99, true | 10,00 | Valor limite (abaixo de 300) | 10,00 | ✅ |
| CT02-06 | 299,99, false | 20,00 | Valor limite (abaixo de 300) | 20,00 | ✅ |
| CT02-07 | 300,00, false | 0,00 | Valor limite (em 300) | 0,00 | ✅ |
| CT02-08 | 300,00, true | 0,00 | Valor limite (em 300) | 0,00 | ✅ |
| CT02-09 | 300,01, false | 0,00 | Valor limite (acima de 300) | 0,00 | ✅ |

**Análise de ramos:** o método tem 2 decisões (`valor >= 300` e `clientePremium`), ou seja, 4 ramos. CT02-01, CT02-02 e CT02-03 já cobrem os 4 (100% de ramos e de instruções). Os casos de fronteira confirmam que o operador `>=` está correto. **Nenhuma divergência foi encontrada** neste método.

| Momento | Instruções | Ramos |
|---|---|---|
| Sem testes | 0% | 0% (0/4) |
| Com os testes | 100% | 100% (4/4) |

---

## Questão 03 — `validarCupom(String codigo, double valor, boolean expirado)`

A expressão tem três condições: **C1** = código é `PROMO10`, **C2** = `valor >= 100`, **C3** = `!expirado`.

### Casos de teste (cada condição falsa isoladamente, com as demais verdadeiras)

| ID | Entrada (código, valor, expirado) | C1 | C2 | C3 | Esperado | Obtido | Situação |
|---|---|---|---|---|---|---|---|
| CT03-01 | PROMO10, 150,00, false | V | V | V | true | true | ✅ |
| CT03-02 | DESC20, 150,00, false | F | V | V | false | false | ✅ |
| CT03-03 | promo10, 150,00, false | F | V | V | **false** | **true** | ❌ |
| CT03-04 | Promo10, 150,00, false | F | V | V | **false** | **true** | ❌ |
| CT03-05 | PROMO10, 99,99, false | V | F | V | false | false | ✅ |
| CT03-06 | PROMO10, 100,00, false | V | V (limite) | V | true | true | ✅ |
| CT03-07 | PROMO10, 150,00, true | V | V | F | false | false | ✅ |

**Técnicas:** cobertura de condição/decisão (cada condição assume V e F e influencia o resultado) e valor limite para o mínimo de R$ 100,00.

### Cobertura de ramos

O JaCoCo conta 2 ramos por condição de um `&&`, então são **6 ramos**.

| Momento | Instruções | Ramos |
|---|---|---|
| Sem testes | 0% | 0% (0/6) |
| Só CT03-01 (caminho feliz) | parcial (o `return false` não é executado) | 50% (3/6) |
| CT03-01 + CT03-02 + CT03-05 + CT03-07 | 100% | 100% (6/6) |

**Defeito:** a implementação usa `equalsIgnoreCase`, mas o enunciado diz que o código é sensível a maiúsculas. O JaCoCo mostra 100% de ramos mesmo assim, porque a comparação de texto acontece dentro de um método da biblioteca e não gera ramos no código do projeto. Só um caso com o código em minúsculas (CT03-03) revela o erro.

### Como o curto-circuito afeta a execução

O operador `&&` só avalia a condição da direita se a da esquerda for verdadeira. Por isso:

- Se **C1 é falsa** (código inválido), C2 e C3 **nem são executadas**: o método retorna `false` direto. Um teste como `("XYZ", 50.00, true)` dá `false`, mas não prova nada sobre o valor mínimo nem sobre a expiração.
- Se C1 é verdadeira e **C2 é falsa**, C3 não é avaliada.
- Para que **cada condição seja realmente exercitada** como verdadeira e falsa, é preciso manter as condições anteriores verdadeiras (por isso CT03-05 e CT03-07 usam `PROMO10` e um valor válido).
- Na cobertura, isso aparece como ramos não cobertos: se todos os testes falharem já em C1, o JaCoCo marca os ramos de C2 e C3 como não executados (losango amarelo/vermelho no relatório).

---

## Questão 04 — `autorizarCompra(autenticado, estoqueDisponivel, pagamentoAprovado)`

### Tabela de decisão completa (2³ = 8 regras)

| Regra | Autenticado | Estoque disponível | Pagamento aprovado | Esperado | Obtido | Situação |
|---|---|---|---|---|---|---|
| R1 | V | V | V | **true** | true | ✅ |
| R2 | V | V | F | **false** | **true** | ❌ |
| R3 | V | F | V | **false** | **true** | ❌ |
| R4 | V | F | F | false | false | ✅ |
| R5 | F | V | V | false | false | ✅ |
| R6 | F | V | F | false | false | ✅ |
| R7 | F | F | V | false | false | ✅ |
| R8 | F | F | F | false | false | ✅ |

Cada regra tem um teste (`regra1()` a `regra8()`).

### Tabela de decisão × cobertura de ramos

- **Tabela de decisão:** 8 casos (todas as combinações).
- **Cobertura de ramos da implementação:** a expressão `autenticado && (estoque || pagamento)` tem 3 condições, ou seja, **6 ramos**. Bastam **4 casos** para cobrir todos, por exemplo: R5 (autenticado F), R1 (autenticado V, estoque V), R3 (estoque F, pagamento V) e R4 (estoque F, pagamento F).
- **Conclusão:** com só esses 4 casos, 100% de ramos seriam atingidos, mas **R2** (estoque V, pagamento F), que é uma das falhas, poderia ficar de fora. A tabela completa é mais cara, mas verifica o **comportamento especificado**; a cobertura de ramos verifica apenas a **estrutura que foi implementada**, e essa estrutura está errada.

**Defeito:** a implementação usa `||` entre estoque e pagamento, quando a especificação exige que as três condições sejam verdadeiras (`&&`). Por causa do curto-circuito, quando o cliente está autenticado e há estoque, `pagamentoAprovado` nem é avaliado: a compra é autorizada sem pagamento.

---

## Divergências encontradas

| # | Método | Entrada | Resultado esperado | Resultado obtido | Causa provável |
|---|---|---|---|---|---|
| 1 | `calcularDesconto` | `200.00` | `20.00` | `10.00` | `valor > 200.0` em vez de `valor >= 200.0` |
| 2 | `validarCupom` | `("promo10", 150.00, false)` | `false` | `true` | `equalsIgnoreCase` em vez de `equals` |
| 3 | `validarCupom` | `("Promo10", 150.00, false)` | `false` | `true` | `equalsIgnoreCase` em vez de `equals` |
| 4 | `autorizarCompra` | `(true, true, false)` | `false` | `true` | `estoque \|\| pagamento` em vez de `estoque && pagamento` |
| 5 | `autorizarCompra` | `(true, false, true)` | `false` | `true` | `estoque \|\| pagamento` em vez de `estoque && pagamento` |

`calcularFrete` está de acordo com a especificação.

Com essas correções, os 33 testes passam.

---

## Resumo da cobertura por método (relatório JaCoCo)

| Método | Antes (sem testes): instr. / ramos | Depois (todos os testes): instr. / ramos |
|---|---|---|
| `calcularDesconto` | 0% / 0% (0/4) | 100% / 100% (4/4) |
| `calcularFrete` | 0% / 0% (0/4) | 100% / 100% (4/4) |
| `validarCupom` | 0% / 0% (0/6) | 100% / 100% (6/6) |
| `autorizarCompra` | 0% / 0% (0/6) | 100% / 100% (6/6) |
| **Total da classe** | 0% / 0% | **100% (57/57 instruções) / 100% (20/20 ramos)** |

Relatório gerado com `mvn clean verify -Dmaven.test.failure.ignore=true` (`target/site/jacoco/index.html`).

![Relatório de cobertura JaCoCo](cobertura.png)

Mesmo com 100% de instruções e de ramos cobertos, **5 testes falharam**. Isso mostra que a cobertura completa não garante a ausência de defeitos.

---

## Pergunta final: atingir 100% de cobertura garante que o código está correto?

**Não.** A cobertura mede apenas **quais partes do código foram executadas**, e não se o resultado produzido está certo em relação à especificação. Ela não consegue apontar uma regra escrita errada nem uma regra que faltou.

**Exemplo da atividade (Questão 01):** só com os três casos representativos (R$ 50, R$ 150 e R$ 250), `calcularDesconto` já atinge **100% de instruções e 100% de ramos**, e os três testes passam. Mesmo assim, o método está errado: para uma compra de exatamente **R$ 200,00** ele devolve R$ 10,00 de desconto em vez de R$ 20,00, porque usa `>` no lugar de `>=`. O defeito só aparece com o teste de valor limite (CT01-08), que não acrescentou nenhum ponto de cobertura.

O mesmo acontece em `validarCupom`: os testes chegam a 100% de ramos, mas o `equalsIgnoreCase` aceita `"promo10"`, e só um caso pensado a partir da especificação revela o problema. Em `autorizarCompra`, 4 casos bastam para 100% de ramos, mas a tabela de decisão com 8 regras é o que garante que a regra de negócio foi conferida por completo.

Portanto, a cobertura é útil para mostrar **o que ainda não foi testado**, mas a qualidade dos testes depende de técnicas baseadas na especificação (classes de equivalência, valores limite, tabela de decisão), e não do código.
