package br.com.sysmma.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class GeradorDados {
    private static final Random random = new Random();

// CPF aleatório com dígitos verificadores válidos 
    public static String cpf() {
        int[] d = new int[11];
        do {
            for (int i = 0; i < 9; i++) d[i] = random.nextInt(10);
        } while (todosIguais(d)); // 111.111.111-11 é inválido
        d[9] = digito(d, 9);
        d[10] = digito(d, 10);
        StringBuilder cpf = new StringBuilder();
        for (int n : d) cpf.append(n);
        return cpf.toString();
    }

// Cálculo do verificador
    private static int digito(int[] d, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) soma += d[i] * (tamanho + 1 - i);
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    private static boolean todosIguais(int[] d) {
        for (int i = 1; i < 9; i++) if (d[i] != d[0]) return false;
        return true;
    }

// Data e hora -> "20261216-145230" (deixa o nome único)
    public static String carimbo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }
 
    
}
