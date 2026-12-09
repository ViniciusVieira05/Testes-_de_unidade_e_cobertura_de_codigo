package br.edu.ifpi;

public class LojaService {

    public double calcularDesconto(double valor) {
        if (valor > 200.0) {
            return valor * 0.10;
        }
        if (valor >= 100.0) {
            return valor * 0.05;
        }
        return 0.0;
    }

    public double calcularFrete(double valor, boolean clientePremium) {
        if (valor >= 300.0) {
            return 0.0;
        }
        if (clientePremium) {
            return 10.0;
        }
        return 20.0;
    }

    public boolean validarCupom(String codigo, double valor, boolean expirado) {
        return "PROMO10".equalsIgnoreCase(codigo) && valor >= 100.0 && !expirado;
    }

    public boolean autorizarCompra(boolean autenticado, boolean estoqueDisponivel,
                                   boolean pagamentoAprovado) {
        return autenticado && (estoqueDisponivel || pagamentoAprovado);
    }
}
