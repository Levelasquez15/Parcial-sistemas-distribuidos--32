package com.edad.servidor;

import com.edad.modelo.CalculoEdad;
import com.edad.vistas.VentanaPrincipal;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.SwingUtilities;

/**
 * Subproceso (Thread) dedicado a la atención concurrente de un cliente TCP individual.
 */
public class SubProcesoCliente extends Thread {

    private final Socket socket;
    private final ServidorTcp servidor;
    private final VentanaPrincipal ventana;
    private final String idCliente;

    private DataInputStream entrada;
    private DataOutputStream salida;
    private volatile boolean activo = true;

    public SubProcesoCliente(Socket socket, ServidorTcp servidor, VentanaPrincipal ventana) {
        this.socket = socket;
        this.servidor = servidor;
        this.ventana = ventana;
        this.idCliente = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
    }

    public String getIdCliente() {
        return idCliente;
    }

    private String obtenerTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss a");
        return sdf.format(new Date());
    }

    private void registrarLog(String mensaje) {
        String logConTimestamp = "[" + obtenerTimestamp() + "] [" + idCliente + "] " + mensaje;
        SwingUtilities.invokeLater(() -> ventana.agregarLog(logConTimestamp));
    }

    @Override
    public void run() {
        try {
            entrada = new DataInputStream(socket.getInputStream());
            salida = new DataOutputStream(socket.getOutputStream());

            registrarLog("Cliente conectado exitosamente.");

            while (activo && !socket.isClosed()) {
                try {
                    // Lee la edad enviada por el cliente (entero)
                    int edadAnios = entrada.readInt();
                    registrarLog("Petición recibida - Edad: " + edadAnios + " años.");

                    if (CalculoEdad.esValido(edadAnios)) {
                        CalculoEdad.ResultadoEdad resultado = CalculoEdad.calcularDias(edadAnios);
                        
                        // Transmite la respuesta mediante DataOutputStream
                        salida.writeInt(resultado.getDiasAproximados());
                        salida.writeUTF(resultado.getMensaje());
                        salida.flush();

                        registrarLog("Respuesta enviada - Días: " + resultado.getDiasAproximados() + " (" + resultado.getMensaje() + ")");
                    } else {
                        salida.writeInt(-1);
                        salida.writeUTF("Error: La edad debe ser un número entero positivo mayor a cero.");
                        salida.flush();
                        registrarLog("Advertencia: Edad inválida recibida (" + edadAnios + "). Respuesta de error enviada.");
                    }
                } catch (EOFException e) {
                    // El cliente cerró la conexión
                    break;
                } catch (IOException e) {
                    if (activo) {
                        registrarLog("Error en lectura/escritura con cliente: " + e.getMessage());
                    }
                    break;
                }
            }
        } catch (IOException e) {
            registrarLog("Error al inicializar streams del cliente: " + e.getMessage());
        } finally {
            cerrarConexion();
        }
    }

    public void cerrarConexion() {
        activo = false;
        try {
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            // Ignorar excepciones al cerrar
        }
        servidor.removerCliente(idCliente);
        registrarLog("Cliente desconectado.");
    }
}
