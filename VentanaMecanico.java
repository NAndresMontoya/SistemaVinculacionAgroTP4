import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class VentanaMecanico extends JFrame {

    // Sistema que mantiene parte de la lógica en memoria
    private SistemaSolicitudes sistema;

    // DAO para consultar y actualizar solicitudes desde MySQL
    private SolicitudDAO solicitudDAO;

    // Componentes visuales principales
    private JTextArea areaSolicitudes;
    private JTextField campoIdAceptar;
    private JLabel labelCantidadSolicitudes;

    public VentanaMecanico(SistemaSolicitudes sistema) {
        this.sistema = sistema;
        this.solicitudDAO = new SolicitudDAO();

        setTitle("Panel del Mecánico - Sistema de Vinculación Agro");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(crearMenuLateral(), BorderLayout.WEST);
        add(crearPanelPrincipal(), BorderLayout.CENTER);

        mostrarSolicitudes();
    }

    private JPanel crearMenuLateral() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(220, 600));
        panel.setBackground(new Color(20, 83, 45));
        panel.setLayout(new GridLayout(5, 1, 10, 10));

        JLabel titulo = new JLabel("<html><center>SV Agro<br>Panel Mecánico</center></html>", SwingConstants.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));

        JButton btnVer = crearBotonMenu("Ver Solicitudes");
        JButton btnAceptar = crearBotonMenu("Aceptar Solicitud");
        JButton btnAceptadas = crearBotonMenu("Solicitudes Aceptadas");
        JButton btnCerrarSesion = crearBotonMenu("Cerrar Sesión");

        btnVer.addActionListener(e -> mostrarSolicitudes());
        btnAceptar.addActionListener(e -> campoIdAceptar.requestFocus());
        btnAceptadas.addActionListener(e -> mostrarSolicitudesAceptadas());

        btnCerrarSesion.addActionListener(e -> {
            dispose();
            new VentanaInicio(sistema).setVisible(true);
        });

        panel.add(titulo);
        panel.add(btnVer);
        panel.add(btnAceptar);
        panel.add(btnAceptadas);
        panel.add(btnCerrarSesion);

        return panel;
    }

    private JButton crearBotonMenu(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(new Color(45, 140, 65));
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 15));
        boton.setFocusPainted(false);
        return boton;
    }

    private JPanel crearPanelPrincipal() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel titulo = new JLabel("<html>Panel del Mecánico<br><span style='font-size:14px;'>Visualización y aceptación de solicitudes</span></html>");
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(new Color(20, 83, 45));

        panel.add(titulo, BorderLayout.NORTH);
        panel.add(crearPanelSolicitudes(), BorderLayout.CENTER);
        panel.add(crearPanelAceptar(), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelSolicitudes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Solicitudes disponibles"));

        labelCantidadSolicitudes = new JLabel("Solicitudes registradas: 0");

        areaSolicitudes = new JTextArea();
        areaSolicitudes.setEditable(false);
        areaSolicitudes.setFont(new Font("Monospaced", Font.PLAIN, 13));

        panel.add(labelCantidadSolicitudes, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaSolicitudes), BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelAceptar() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Aceptar solicitud"));

        campoIdAceptar = new JTextField();
        JButton botonAceptar = new JButton("Aceptar solicitud");

        botonAceptar.setBackground(new Color(45, 140, 65));
        botonAceptar.setForeground(Color.WHITE);

        panel.add(new JLabel("ID de solicitud:"));
        panel.add(campoIdAceptar);
        panel.add(new JLabel(""));
        panel.add(botonAceptar);

        botonAceptar.addActionListener(e -> aceptarSolicitud());

        return panel;
    }

    // Muestra las solicitudes consultándolas desde MySQL
    private void mostrarSolicitudes() {
        try {
            ArrayList<Solicitud> solicitudes = solicitudDAO.listarSolicitudes();

            labelCantidadSolicitudes.setText("Solicitudes registradas: " + solicitudes.size());
            areaSolicitudes.setText("");

            if (solicitudes.isEmpty()) {
                areaSolicitudes.setText("No hay solicitudes disponibles.");
                return;
            }

            for (Solicitud solicitud : solicitudes) {
                areaSolicitudes.append(solicitud.toString() + "\n\n");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al consultar solicitudes en MySQL: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Muestra solo las solicitudes aceptadas consultadas desde MySQL
    private void mostrarSolicitudesAceptadas() {
        try {
            ArrayList<Solicitud> solicitudes = solicitudDAO.listarSolicitudes();

            areaSolicitudes.setText("");
            boolean hayAceptadas = false;

            for (Solicitud solicitud : solicitudes) {
                if (solicitud.getEstado().equals("Aceptada")) {
                    hayAceptadas = true;

                    areaSolicitudes.append(
                            solicitud.toString() + "\n" +
                            "Contacto del productor:\n" +
                            "Nombre: " + solicitud.getProductor().getNombre() + "\n" +
                            "Teléfono: " + solicitud.getProductor().getTelefono() + "\n" +
                            "Email: " + solicitud.getProductor().getEmail() + "\n" +
                            "========================================\n\n"
                    );
                }
            }

            if (!hayAceptadas) {
                areaSolicitudes.setText("No hay solicitudes aceptadas.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al consultar solicitudes aceptadas: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Acepta una solicitud y actualiza el estado en MySQL
    private void aceptarSolicitud() {
        try {
            int id = Integer.parseInt(campoIdAceptar.getText());

            boolean resultado = solicitudDAO.aceptarSolicitud(id);

            if (resultado) {
                JOptionPane.showMessageDialog(this, "Solicitud aceptada correctamente y actualizada en MySQL.");
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró una solicitud pendiente con ese ID.");
            }

            campoIdAceptar.setText("");
            mostrarSolicitudes();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Debe ingresar un ID numérico.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar la solicitud en MySQL: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}