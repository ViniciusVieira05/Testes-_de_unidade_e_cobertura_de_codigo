package br.edu.ifpi;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LojaServiceTest {

    private static final double DELTA = 0.0001;

    private final LojaService loja = new LojaService();

    @Nested
    @DisplayName("Q01 - calcularDesconto")
    class CalcularDesconto {

        @Test
        @DisplayName("CT01-01: classe < 100 (R$ 50,00) -> sem desconto")
        void classeSemDesconto() {
            // Arrange
            double valor = 50.00;
            // Act
            double desconto = loja.calcularDesconto(valor);
            // Assert
            assertEquals(0.00, desconto, DELTA);
        }

        @Test
        @DisplayName("CT01-02: classe 100..199,99 (R$ 150,00) -> 5% = R$ 7,50")
        void classeCincoPorCento() {
            double valor = 150.00;
            double desconto = loja.calcularDesconto(valor);
            assertEquals(7.50, desconto, DELTA);
        }

        @Test
        @DisplayName("CT01-03: classe >= 200 (R$ 250,00) -> 10% = R$ 25,00")
        void classeDezPorCento() {
            double valor = 250.00;
            double desconto = loja.calcularDesconto(valor);
            assertEquals(25.00, desconto, DELTA);
        }

        @Test
        @DisplayName("CT01-04: R$ 99,99 (abaixo do limite) -> sem desconto")
        void abaixoDeCem() {
            double valor = 99.99;
            double desconto = loja.calcularDesconto(valor);
            assertEquals(0.00, desconto, DELTA);
        }

        @Test
        @DisplayName("CT01-05: R$ 100,00 (no limite) -> R$ 5,00")
        void noLimiteDeCem() {
            double valor = 100.00;
            double desconto = loja.calcularDesconto(valor);
            assertEquals(5.00, desconto, DELTA);
        }

        @Test
        @DisplayName("CT01-06: R$ 100,01 (acima do limite) -> R$ 5,0005")
        void acimaDeCem() {
            double valor = 100.01;
            double desconto = loja.calcularDesconto(valor);
            assertEquals(5.0005, desconto, DELTA);
        }

        @Test
        @DisplayName("CT01-07: R$ 199,99 (abaixo do limite) -> R$ 9,9995")
        void abaixoDeDuzentos() {
            double valor = 199.99;
            double desconto = loja.calcularDesconto(valor);
            assertEquals(9.9995, desconto, DELTA);
        }

        @Test
        @DisplayName("CT01-08: R$ 200,00 (no limite) -> R$ 20,00  [DEFEITO ESPERADO]")
        void noLimiteDeDuzentos() {
            double valor = 200.00;
            double desconto = loja.calcularDesconto(valor);
            assertEquals(20.00, desconto, DELTA);
        }

        @Test
        @DisplayName("CT01-09: R$ 200,01 (acima do limite) -> R$ 20,001")
        void acimaDeDuzentos() {
            double valor = 200.01;
            double desconto = loja.calcularDesconto(valor);
            assertEquals(20.001, desconto, DELTA);
        }
    }

    // =====================================================================
    // Questão 02 — calcularFrete
    // Técnicas: cobertura de ramos + análise de valor limite (R$ 300,00)
    // =====================================================================
    @Nested
    @DisplayName("Q02 - calcularFrete")
    class CalcularFrete {

        @Test
        @DisplayName("CT02-01: R$ 150,00, premium -> R$ 10,00")
        void abaixoDeTrezentosPremium() {
            double valor = 150.00;
            boolean premium = true;
            double frete = loja.calcularFrete(valor, premium);
            assertEquals(10.00, frete, DELTA);
        }

        @Test
        @DisplayName("CT02-02: R$ 150,00, comum -> R$ 20,00")
        void abaixoDeTrezentosComum() {
            double frete = loja.calcularFrete(150.00, false);
            assertEquals(20.00, frete, DELTA);
        }

        @Test
        @DisplayName("CT02-03: R$ 400,00, comum -> frete grátis")
        void acimaDeTrezentosComum() {
            double frete = loja.calcularFrete(400.00, false);
            assertEquals(0.00, frete, DELTA);
        }

        @Test
        @DisplayName("CT02-04: R$ 400,00, premium -> frete grátis")
        void acimaDeTrezentosPremium() {
            double frete = loja.calcularFrete(400.00, true);
            assertEquals(0.00, frete, DELTA);
        }

        @Test
        @DisplayName("CT02-05: R$ 299,99, premium -> R$ 10,00")
        void limiteAbaixoPremium() {
            double frete = loja.calcularFrete(299.99, true);
            assertEquals(10.00, frete, DELTA);
        }

        @Test
        @DisplayName("CT02-06: R$ 299,99, comum -> R$ 20,00")
        void limiteAbaixoComum() {
            double frete = loja.calcularFrete(299.99, false);
            assertEquals(20.00, frete, DELTA);
        }

        @Test
        @DisplayName("CT02-07: R$ 300,00 (no limite), comum -> frete grátis")
        void noLimiteComum() {
            double frete = loja.calcularFrete(300.00, false);
            assertEquals(0.00, frete, DELTA);
        }

        @Test
        @DisplayName("CT02-08: R$ 300,00 (no limite), premium -> frete grátis")
        void noLimitePremium() {
            double frete = loja.calcularFrete(300.00, true);
            assertEquals(0.00, frete, DELTA);
        }

        @Test
        @DisplayName("CT02-09: R$ 300,01 (acima do limite), comum -> frete grátis")
        void acimaDoLimiteComum() {
            double frete = loja.calcularFrete(300.01, false);
            assertEquals(0.00, frete, DELTA);
        }
    }

    // =====================================================================
    // Questão 03 — validarCupom
    // Técnicas: cobertura de condições/ramos + valor limite (R$ 100,00)
    // =====================================================================
    @Nested
    @DisplayName("Q03 - validarCupom")
    class ValidarCupom {

        @Test
        @DisplayName("CT03-01: PROMO10, R$ 150,00, não expirado -> true")
        void todasAsCondicoesVerdadeiras() {
            String codigo = "PROMO10";
            double valor = 150.00;
            boolean expirado = false;
            boolean aceito = loja.validarCupom(codigo, valor, expirado);
            assertTrue(aceito);
        }

        @Test
        @DisplayName("CT03-02: código diferente (DESC20) -> false")
        void codigoInvalido() {
            boolean aceito = loja.validarCupom("DESC20", 150.00, false);
            assertFalse(aceito);
        }

        @Test
        @DisplayName("CT03-03: código em minúsculas (promo10) -> false  [DEFEITO ESPERADO]")
        void codigoMinusculo() {
            boolean aceito = loja.validarCupom("promo10", 150.00, false);
            assertFalse(aceito);
        }

        @Test
        @DisplayName("CT03-04: código com caixa mista (Promo10) -> false  [DEFEITO ESPERADO]")
        void codigoCaixaMista() {
            boolean aceito = loja.validarCupom("Promo10", 150.00, false);
            assertFalse(aceito);
        }

        @Test
        @DisplayName("CT03-05: R$ 99,99 (abaixo do mínimo) -> false")
        void valorAbaixoDoMinimo() {
            boolean aceito = loja.validarCupom("PROMO10", 99.99, false);
            assertFalse(aceito);
        }

        @Test
        @DisplayName("CT03-06: R$ 100,00 (exatamente o mínimo) -> true")
        void valorNoMinimo() {
            boolean aceito = loja.validarCupom("PROMO10", 100.00, false);
            assertTrue(aceito);
        }

        @Test
        @DisplayName("CT03-07: cupom expirado -> false")
        void cupomExpirado() {
            boolean aceito = loja.validarCupom("PROMO10", 150.00, true);
            assertFalse(aceito);
        }
    }

    // =====================================================================
    // Questão 04 — autorizarCompra
    // Técnica: tabela de decisão completa (2^3 = 8 regras)
    // =====================================================================
    @Nested
    @DisplayName("Q04 - autorizarCompra (tabela de decisão)")
    class AutorizarCompra {

        @Test
        @DisplayName("R1: autenticado=V, estoque=V, pagamento=V -> true")
        void regra1() {
            boolean autorizado = loja.autorizarCompra(true, true, true);
            assertTrue(autorizado);
        }

        @Test
        @DisplayName("R2: autenticado=V, estoque=V, pagamento=F -> false  [DEFEITO ESPERADO]")
        void regra2() {
            boolean autorizado = loja.autorizarCompra(true, true, false);
            assertFalse(autorizado);
        }

        @Test
        @DisplayName("R3: autenticado=V, estoque=F, pagamento=V -> false  [DEFEITO ESPERADO]")
        void regra3() {
            boolean autorizado = loja.autorizarCompra(true, false, true);
            assertFalse(autorizado);
        }

        @Test
        @DisplayName("R4: autenticado=V, estoque=F, pagamento=F -> false")
        void regra4() {
            boolean autorizado = loja.autorizarCompra(true, false, false);
            assertFalse(autorizado);
        }

        @Test
        @DisplayName("R5: autenticado=F, estoque=V, pagamento=V -> false")
        void regra5() {
            boolean autorizado = loja.autorizarCompra(false, true, true);
            assertFalse(autorizado);
        }

        @Test
        @DisplayName("R6: autenticado=F, estoque=V, pagamento=F -> false")
        void regra6() {
            boolean autorizado = loja.autorizarCompra(false, true, false);
            assertFalse(autorizado);
        }

        @Test
        @DisplayName("R7: autenticado=F, estoque=F, pagamento=V -> false")
        void regra7() {
            boolean autorizado = loja.autorizarCompra(false, false, true);
            assertFalse(autorizado);
        }

        @Test
        @DisplayName("R8: autenticado=F, estoque=F, pagamento=F -> false")
        void regra8() {
            boolean autorizado = loja.autorizarCompra(false, false, false);
            assertFalse(autorizado);
        }
    }
}