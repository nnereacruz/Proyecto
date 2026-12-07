

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reglas de cálculo del importe desgravable de las donaciones.
 *
 * <p>La base liquidable es el dato que se introduce. A partir de ella se
 * calcula internamente el 10 %, que limita la donación que se tiene en cuenta;
 * ese 10 % no se muestra en la interfaz.</p>
 *
 * <p>De la donación del año actual, los primeros 250 € se desgravan al 80 % y
 * el resto al 45 % o al 40 %. Los tres años de donaciones se usan para
 * comprobar si el socio cumple la regla de los tres años y si las donaciones
 * han sido cada vez mayores.</p>
 */
public final class CalculoDonacion {

    /** Porcentaje de la base liquidable que limita la donación. Dato interno. */
    private static final double PORCENTAJE_LIMITE = 0.10;

    /** Importe inicial de la donación que se desgrava al 80 %. */
    private static final double LIMITE_PRIMER_TRAMO = 250.0;

    /** Porcentaje que se aplica a los primeros 250 € de la donación. */
    private static final double PORCENTAJE_PRIMER_TRAMO = 0.80;

    /** Porcentaje que se aplica al resto cuando NO se cumplen los requisitos. */
    private static final double PORCENTAJE_RESTO = 0.40;

    /** Porcentaje que se aplica al resto cuando SÍ se cumplen los requisitos. */
    private static final double PORCENTAJE_RESTO_RECURRENTE = 0.45;

    private CalculoDonacion() {
        // Clase de utilidad.
    }

    /**
     * Calcula el importe desgravable de un socio.
     *
     * @param baseLiquidable        base liquidable del socio (mayor o igual que cero)
     * @param llevaTresAniosDonando si el socio lleva tres años donando a la ONG
     * @param donaciones            donaciones de los tres últimos años
     * @param anioActual            año en curso, cuya donación se tiene en cuenta
     * @return el importe desgravable y el porcentaje aplicado al resto
     */
    public static Resultado calcular(double baseLiquidable,
                                     boolean llevaTresAniosDonando,
                                     List<DonacionAnual> donaciones,
                                     int anioActual) {
        if (!Double.isFinite(baseLiquidable) || baseLiquidable < 0) {
            throw new IllegalArgumentException(
                    "La base liquidable debe ser un número mayor o igual que cero.");
        }
        validarDonaciones(donaciones);

        List<DonacionAnual> ordenadas = new ArrayList<>(donaciones);
        ordenadas.sort(Comparator.comparingInt(DonacionAnual::anio));

        // Debe haber donado en los tres años y cada año más que el anterior.
        boolean importesCrecientes = ordenadas.stream()
                .allMatch(donacion -> donacion.importe() > 0);
        if (importesCrecientes) {
            for (int i = 1; i < ordenadas.size(); i++) {
                if (ordenadas.get(i).importe() <= ordenadas.get(i - 1).importe()) {
                    importesCrecientes = false;
                    break;
                }
            }
        }

        boolean aplicaPorcentajeRecurrente = llevaTresAniosDonando && importesCrecientes;
        int porcentajeResto = aplicaPorcentajeRecurrente ? 45 : 40;

        // La donación que se tiene en cuenta es la del año actual.
        DonacionAnual donacionActual = null;
        for (DonacionAnual donacion : ordenadas) {
            if (donacion.anio() == anioActual) {
                donacionActual = donacion;
                break;
            }
        }
        if (donacionActual == null) {
            throw new IllegalArgumentException(
                    "Debe incluirse la donación del año actual (" + anioActual + ").");
        }

        // Límite interno: 10 % de la base liquidable.
        double limite = baseLiquidable * PORCENTAJE_LIMITE;
        double donacionComputable = Math.min(donacionActual.importe(), limite);

        // 1) Primeros 250 € de la donación del año actual al 80 %.
        double primerTramo = Math.min(donacionComputable, LIMITE_PRIMER_TRAMO)
                * PORCENTAJE_PRIMER_TRAMO;

        // 2) Resto que supera los 250 €, al 45 % o al 40 %.
        double resto = Math.max(donacionComputable - LIMITE_PRIMER_TRAMO, 0);
        double segundoTramo = resto * (aplicaPorcentajeRecurrente
                ? PORCENTAJE_RESTO_RECURRENTE
                : PORCENTAJE_RESTO);

        // 3) Resultado desgravable = 80 % de los primeros 250 € + porcentaje del resto.
        double importeDesgravable = redondear(primerTramo + segundoTramo);
        return new Resultado(importeDesgravable, porcentajeResto);
    }

    private static void validarDonaciones(List<DonacionAnual> donaciones) {
        if (donaciones == null || donaciones.size() != 3) {
            throw new IllegalArgumentException(
                    "Deben indicarse exactamente las donaciones de tres años.");
        }

        Set<Integer> anios = new HashSet<>();
        for (DonacionAnual donacion : donaciones) {
            if (donacion == null) {
                throw new IllegalArgumentException("Las donaciones no pueden ser nulas.");
            }
            if (!anios.add(donacion.anio())) {
                throw new IllegalArgumentException(
                        "Los tres años de las donaciones deben ser distintos.");
            }
        }
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /**
     * Donación realizada por el socio en un año concreto.
     */
    public record DonacionAnual(int anio, double importe) {

        public DonacionAnual {
            if (!Double.isFinite(importe) || importe < 0) {
                throw new IllegalArgumentException(
                        "El importe de la donación no puede ser negativo.");
            }
        }
    }

    /**
     * Resultado del cálculo. No incluye el 10 % de la base liquidable: ese dato
     * es interno.
     *
     * @param importeDesgravable importe final que se muestra al usuario
     * @param porcentajeResto    45 o 40, según se cumplan los requisitos
     */
    public record Resultado(double importeDesgravable, int porcentajeResto) {
    }
}

