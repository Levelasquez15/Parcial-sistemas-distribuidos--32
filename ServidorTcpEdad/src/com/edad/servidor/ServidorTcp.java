package com.edad.servidor;

import com.edad.vistas.VentanaPrincipal;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.SwingUtilities;

/**
 * Hilo principal del Servidor TCP encargado de escuchar conexiones entrantes
 * y administrar los subprocesos de clientes concurrentes.
 */
public class ServidorTcp extends Thread {

    private final int puerto;
    private final VentanaPrincipal ventana;
    private ServerSocket serverSocket;
    private volatile boolean ejecutando = false;
    private final Map<String, SubProcesoCliente> clientesConectados = new ConcurrentHashMap<>();

    public ServidorTcp(int puerto, VentanaPrincipal ventana) {
        this.puerto = puerto;
        this.ventana = ventana;
    }

    private String obtenerTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss a");
        return sdf.format(new Date());
    }

    private void registrarLog(String mensaje) {
        String logConTimestamp = "[" + obtenerTimestamp() + "] [SERVIDOR] " + mensaje;
        SwingUtilities.invokeLater(() -> ventana.agregarLog(logConTimestamp));
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(puerto);
            ejecutando = true;
            
            SwingUtilities.invokeLater(() -> ventana.actualizarEstadoServicio(true));
            registrarLog("Servidor TCP iniciado exitosamente en el puerto " + puerto + ".");

            while (ejecutando && !serverSocket.isClosed()) {
                try {
                    Socket socketCliente = serverSocket.accept();
                    SubProcesoCliente subProceso = new SubProcesoCliente(socketCliente, this, ventana);
                    clientesConectados.put(subProceso.getIdCliente(), subProceso);
                    subProceso.start();
                } catch (IOException e) {
                    if (ejecutando) {
                        registrarLog("Error al aceptar conexión de cliente: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            registrarLog("Error al abrir ServerSocket en puerto " + puerto + ": " + e.getMessage());
        } finally {
            detenerServicio();
        }
    }

    public synchronized void detenerServicio() {
        if (!ejecutando && (serverSocket == null || serverSocket.isClosed())) {
            return;
        }

        ejecutando = false;
        registrarLog("Deteniendo servicio de servidor TCP...");

        // Desconectar todos los clientes activos
        for (SubProcesoCliente cliente : clientesConectados.values()) {
            cliente.cerrarConexion();
        }
        clientesConectados.clear();

        // Cerrar ServerSocket
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                registrarLog("Error al cerrar ServerSocket: " + e.getMessage());
            }
        }

        SwingUtilities.invokeLater(() -> ventana.actualizarEstadoServicio(false));
        registrarLog("Servidor TCP detenido.");
    }

    public void removerCliente(String idCliente) {
        clientesConectados.remove(idCliente);
    }

    public boolean isEjecutando() {
        return ejecutando;
    }
}
