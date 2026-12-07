

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Ventana principal de la calculadora.
 */
public class VentanaCalculadora extends JFrame {

    private static final Locale LOCALE_ES = new Locale("es", "ES");
    private static final int NUMERO_DONACIONES = 3;
    private static final int ANIOS_EN_EL_COMBO = 10;

    private final JTextField campoBaseLiquidable = new JTextField(16);

    private final List<JComboBox<Integer>> combosAnio = new ArrayList<>();
    private final List<JTextField> camposDonacion = new ArrayList<>();

    private final JComboBox<String> comboLlevaTresAnios =
            new JComboBox<>(new String[]{"No", "Sí"});

    private final JLabel etiquetaResultado =
            new JLabel("Resultado desgravable: —");
    private final JLabel etiquetaDetalle = new JLabel(" ");

    private final JButton botonCalcular = new JButton("Calcular");
    private final JButton botonLimpiar = new JButton("Limpiar");

    public VentanaCalculadora() {
        super("Calculadora Hacienda");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(crearContenido());
        getRootPane().setDefaultButton(botonCalcular);
        botonCalcular.addActionListener(evento -> calcular());
        botonLimpiar.addActionListener(evento -> limpiar());
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private JPanel crearContenido() {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        contenido.add(crearPanelBaseLiquidable());
        contenido.add(Box.createVerticalStrut(8));
        contenido.add(crearPanelDonaciones());
        contenido.add(Box.createVerticalStrut(8));
        contenido.add(crearPanelRequisitos());
        contenido.add(Box.createVerticalStrut(12));
        contenido.add(crearPanelResultado());
        return contenido;
    }

    private JPanel crearPanelBaseLiquidable() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos del socio"));

        GridBagConstraints gbc = restricciones();
        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("<html>Base liquidable del socio (€)<br>"
                + "(si desconoces este número, consulta tu declaración de la renta):</html>"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campoBaseLiquidable, gbc);
        return panel;
    }

    private JPanel crearPanelDonaciones() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                "Donaciones de los últimos tres años"));

        Integer[] anios = crearAnios();
        int anioActual = Year.now().getValue();

        GridBagConstraints gbc = restricciones();
        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Año:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(new JLabel("Importe donado (€):"), gbc);

        for (int i = 0; i < NUMERO_DONACIONES; i++) {
            JComboBox<Integer> comboAnio = new JComboBox<>(anios);
            comboAnio.setSelectedItem(anioActual - (NUMERO_DONACIONES - 1 - i));
            JTextField campoDonacion = new JTextField(12);

            combosAnio.add(comboAnio);
            camposDonacion.add(campoDonacion);

            gbc.gridy = i + 1;

            gbc.gridx = 0;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(comboAnio, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(campoDonacion, gbc);
        }
        return panel;
    }

    private JPanel crearPanelRequisitos() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Requisitos"));

        GridBagConstraints gbc = restricciones();
        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("¿Lleva tres años donando a la ONG?"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(comboLlevaTresAnios, gbc);


        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(6, 4, 4, 4);
        return panel;
    }

    private JPanel crearPanelResultado() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Resultado"));

        etiquetaResultado.setFont(
                etiquetaResultado.getFont().deriveFont(Font.BOLD, 18f));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        etiquetaResultado.setAlignmentX(Component.LEFT_ALIGNMENT);
        etiquetaDetalle.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(etiquetaResultado);
        panel.add(textos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.add(botonLimpiar);
        botones.add(botonCalcular);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void calcular() {
        try {
            double baseLiquidable = parsearImporte(
                    campoBaseLiquidable.getText(), "la base liquidable");
            if (baseLiquidable < 0) {
                throw new IllegalArgumentException(
                        "La base liquidable no puede ser negativa.");
            }

            List<CalculoDonacion.DonacionAnual> donaciones = new ArrayList<>();
            Set<Integer> aniosUsados = new HashSet<>();

            for (int i = 0; i < NUMERO_DONACIONES; i++) {
                Integer anio = (Integer) combosAnio.get(i).getSelectedItem();
                if (!aniosUsados.add(anio)) {
                    throw new IllegalArgumentException(
                            "Los tres años de las donaciones deben ser distintos.");
                }

                double importe = parsearImporte(
                        camposDonacion.get(i).getText(),
                        "la donación del año " + anio);
                donaciones.add(new CalculoDonacion.DonacionAnual(anio, importe));
            }

            boolean llevaTresAnios = "Sí".equals(
                    comboLlevaTresAnios.getSelectedItem());

            int anioActual = Year.now().getValue();
            CalculoDonacion.Resultado resultado = CalculoDonacion.calcular(
                    baseLiquidable, llevaTresAnios, donaciones, anioActual);

            etiquetaResultado.setText("Resultado desgravable: "
                    + formatoMoneda().format(resultado.importeDesgravable()));
            etiquetaDetalle.setText(
                    "Primeros 250 € al 80 % · Resto al "
                            + resultado.porcentajeResto() + " %");
        } catch (IllegalArgumentException excepcion) {
            etiquetaResultado.setText("Resultado desgravable: —");
            etiquetaDetalle.setText(" ");
            JOptionPane.showMessageDialog(
                    this,
                    excepcion.getMessage(),
                    "Datos incorrectos",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiar() {
        campoBaseLiquidable.setText("");

        int anioActual = Year.now().getValue();
        for (int i = 0; i < NUMERO_DONACIONES; i++) {
            combosAnio.get(i).setSelectedItem(
                    anioActual - (NUMERO_DONACIONES - 1 - i));
            camposDonacion.get(i).setText("");
        }

        comboLlevaTresAnios.setSelectedItem("No");
        etiquetaResultado.setText("Resultado desgravable: —");
        etiquetaDetalle.setText(" ");
        campoBaseLiquidable.requestFocusInWindow();
    }

    private static Integer[] crearAnios() {
        int anioActual = Year.now().getValue();
        Integer[] anios = new Integer[ANIOS_EN_EL_COMBO];
        for (int i = 0; i < anios.length; i++) {
            anios[i] = anioActual - i;
        }
        return anios;
    }

    private static GridBagConstraints restricciones() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private static double parsearImporte(String texto, String nombreCampo) {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debes indicar " + nombreCampo + ".");
        }

        String normalizado = normalizarNumero(
                limpio.replace("€", "").replace(" ", ""));
        if (normalizado == null) {
            throw new IllegalArgumentException(
                    "El valor de " + nombreCampo + " no es un número válido.");
        }

        try {
            double valor = Double.parseDouble(normalizado);
            if (!Double.isFinite(valor)) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException(
                    "El valor de " + nombreCampo + " no es un número válido.");
        }
    }

    /**
     * Convierte un número escrito con coma o con punto al formato de Java.
     *
     * <p>Admite el formato español ({@code 1.234,56}), el anglosajón
     * ({@code 1,234.56}) y los decimales con punto ({@code 30.5}).
     * Devuelve {@code null} si el texto no es un número válido.</p>
     */
    private static String normalizarNumero(String texto) {
        if (texto.isEmpty()) {
            return null;
        }

        int ultimaComa = texto.lastIndexOf(',');
        int ultimoPunto = texto.lastIndexOf('.');
        Character separadorDecimal = null;

        if (ultimaComa >= 0 && ultimoPunto >= 0) {
            separadorDecimal = ultimaComa > ultimoPunto ? ',' : '.';
        } else if (ultimaComa >= 0) {
            if (contar(texto, ',') > 1) {
                return normalizarMiles(texto, ',');
            }
            separadorDecimal = ',';
        } else if (ultimoPunto >= 0) {
            int puntos = contar(texto, '.');
            int digitosFinales = texto.length() - ultimoPunto - 1;
            String parteEntera = texto.substring(0, ultimoPunto);
            boolean pareceSeparadorDeMiles = puntos > 1
                    || (digitosFinales == 3 && !parteEntera.equals("0"));
            if (pareceSeparadorDeMiles) {
                String soloMiles = normalizarMiles(texto, '.');
                if (soloMiles != null) {
                    return soloMiles;
                }
            }
            separadorDecimal = '.';
        }

        StringBuilder normalizado = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char caracter = texto.charAt(i);
            if (caracter >= '0' && caracter <= '9') {
                normalizado.append(caracter);
            } else if ((caracter == '+' || caracter == '-') && i == 0) {
                normalizado.append(caracter);
            } else if (separadorDecimal != null && caracter == separadorDecimal) {
                normalizado.append('.');
            } else if (caracter == '.' || caracter == ',') {
                // Separador de miles: se omite.
            } else {
                return null;
            }
        }
        return normalizado.toString();
    }

    private static String normalizarMiles(String texto, char separador) {
        StringBuilder normalizado = new StringBuilder();
        int inicioGrupo = 0;
        for (int i = 0; i <= texto.length(); i++) {
            if (i == texto.length() || texto.charAt(i) == separador) {
                int longitudGrupo = i - inicioGrupo;
                if (longitudGrupo == 0) {
                    return null;
                }
                if (inicioGrupo > 0 && longitudGrupo != 3) {
                    return null;
                }
                if (inicioGrupo == 0 && longitudGrupo > 3) {
                    return null;
                }
                normalizado.append(texto, inicioGrupo, i);
                inicioGrupo = i + 1;
            }
        }
        return normalizado.length() == 0 ? null : normalizado.toString();
    }

    private static int contar(String texto, char caracter) {
        int total = 0;
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) == caracter) {
                total++;
            }
        }
        return total;
    }

    private static NumberFormat formatoMoneda() {
        NumberFormat formato = NumberFormat.getCurrencyInstance(LOCALE_ES);
        formato.setMaximumFractionDigits(2);
        formato.setMinimumFractionDigits(2);
        return formato;
    }
}

