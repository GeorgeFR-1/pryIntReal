package org.episs;

// MÉTODO DE LA BISECCIÓN (JAVA FUNCIONAL): tasa de interés real de una compra en cuotas
import java.util.OptionalDouble;
import java.util.function.DoubleUnaryOperator;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public class BiseccionCuotasFuncional {

    // 1. DATOS DEL PROBLEMA (Constantes inmutables)
    static final double PRECIO = 3000.0;   // precio al contado (S/)
    static final double CUOTA  = 290.0;    // cuota mensual (S/)
    static final int    N      = 12;       // número de cuotas

    // 3. REGISTRO INMUTABLE para cada iteración k
    record Iteracion(int k, double a, double b, double fa, double m, double fm, double error) {}

    // 4. MÉTODO DE LA BISECCIÓN (Función de orden superior)
    public static OptionalDouble biseccion(
            DoubleUnaryOperator f, double a, double b, double tol, int maxIter) {

        double fa = f.applyAsDouble(a);
        double fb = f.applyAsDouble(b);

        // 4.2 Validar Teorema de Bolzano (signos opuestos)
        if (fa * fb >= 0) {
            return OptionalDouble.empty();
        }

        // 4.1 Escribir el encabezado de la tabla
        System.out.printf("%2s %10s %10s %10s %11s %10s%n",
                "k", "a", "b", "m", "f(m)", "error");

        double m0 = (a + b) / 2.0;
        var inicial = new Iteracion(1, a, b, fa, m0, f.applyAsDouble(m0), (b - a) / 2.0);

        // 4.3 Función pura de transición entre estados
        UnaryOperator<Iteracion> siguiente = actual -> {
            boolean izq = actual.fa() * actual.fm() < 0;
            double aSig  = izq ? actual.a()  : actual.m();
            double bSig  = izq ? actual.m()  : actual.b();
            double faSig = izq ? actual.fa() : actual.fm();
            double mSig  = (aSig + bSig) / 2.0;
            double fmSig = f.applyAsDouble(mSig);
            double err   = Math.abs(mSig - actual.m());
            return new Iteracion(actual.k() + 1, aSig, bSig, faSig, mSig, fmSig, err);
        };

        // 4.4 Flujo declarativo con Stream.iterate
        return Stream.iterate(inicial, siguiente)
                .limit(maxIter)
                .peek(it -> System.out.printf("%2d %10.6f %10.6f %10.6f %+11.4f %10.6f%n",
                        it.k(), it.a(), it.b(), it.m(), it.fm(), it.error()))
                .filter(it -> it.error() < tol || it.fm() == 0.0)
                .mapToDouble(Iteracion::m)
                .findFirst();
    }

    public static void main(String[] args) {
        // 2. FUNCIÓN PURA f(i) como expresión Lambda
        DoubleUnaryOperator f = i -> CUOTA * (1.0 - Math.pow(1.0 + i, -N)) / i - PRECIO;

        // 5. TÍTULO (centrado y subrayado)
        int ancho = 58;
        String titulo = "MÉTODO DE LA BISECCIÓN";
        System.out.println(" ".repeat((ancho - titulo.length()) / 2) + titulo);
        System.out.println("=".repeat(ancho));
        System.out.println();

        // 6. EJECUTAR con el intervalo [0.01, 0.03], tol = 0.0001
        OptionalDouble res = biseccion(f, 0.01, 0.03, 1e-4, 50);

        // 7. RESULTADOS
        System.out.println();
        res.ifPresentOrElse(
                i -> {
                    System.out.printf("Tasa mensual: %.4f%%%n", i * 100.0);
                    System.out.printf("Tasa efectiva anual: %.2f%%%n", (Math.pow(1.0 + i, 12) - 1.0) * 100.0);
                    System.out.printf("Intereses pagados: S/ %.0f%n", CUOTA * N - PRECIO);
                },
                () -> System.out.println("No existe cambio de signo en el intervalo dado.")
        );
    }
}
