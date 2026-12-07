


import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicación.
 *
 * <p>Se mantiene en el paquete por defecto para poder ejecutarlo directamente
 * como {@code Main}, igual que en el resto de proyectos del TFG.</p>
 */
public final class Main {

    private Main() {
        // Clase de utilidad.
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception excepcion) {
            // Si no se puede cargar el look and feel del sistema,
            // se mantiene el de Java por defecto.
        }

        SwingUtilities.invokeLater(() -> {
            VentanaCalculadora ventana = new VentanaCalculadora();
            ventana.setVisible(true);
        });
    }
}
