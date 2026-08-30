# Parcial Sistemas Distribuidos - Ejercicio 32
## Sistema Distribuido Cliente-Servidor TCP para Cálculo de Edad en Días

Este repositorio contiene la solución completa, modular e independiente desarrollada en Java Swing y Sockets TCP bajo NetBeans IDE para la materia de **Sistemas Distribuidos**.

### 🔗 Repositorio Oficial
`https://github.com/Levelasquez15/Parcial-sistemas-distribuidos--32.git`

---

## 📁 Estructura del Repositorio

```text
Parcial-sistemas-distribuidos--32/
├── .gitignore
├── README.md
├── ServidorTcpEdad/
│   ├── build.xml
│   ├── manifest.mf
│   ├── nbproject/
│   │   ├── project.properties
│   │   └── project.xml
│   └── src/
│       └── com/
│           └── edad/
│               ├── Principal.java
│               ├── modelo/
│               │   └── CalculoEdad.java
│               ├── servidor/
│               │   ├── ServidorTcp.java
│               │   └── SubProcesoCliente.java
│               └── vistas/
│                   └── VentanaPrincipal.java
└── ClienteTcpEdad/
    ├── build.xml
    ├── manifest.mf
    ├── nbproject/
    │   ├── project.properties
    │   └── project.xml
    └── src/
        └── com/
            └── edad/
                └── cliente/
                    ├── Principal.java
                    └── vistas/
                        └── VentanaPrincipal.java
```

---

## 📐 Arquitectura del Sistema

El sistema implementa un modelo de comunicación **Cliente-Servidor TCP Multihilo (Concurrente)** no bloqueante utilizando Java Swing y Java Sockets (`ServerSocket`, `Socket`, `DataInputStream`, `DataOutputStream`).

```text
+-----------------------+                    +-------------------------------+
|    ClienteTcpEdad     |                    |        ServidorTcpEdad        |
+-----------------------+                    +-------------------------------+
| - VentanaPrincipal    |   TCP (Port 9007)  | - ServidorTcp (ServerSocket)  |
| - Hilo Secundario GUI | <================> | - SubProcesoCliente (Thread)  |
| - DataOutputStream    |   [writeInt(edad)] | - CalculoEdad (Modelo)        |
| - DataInputStream     |   [readInt(), UTF] | - DataOutputStream/InputStream|
+-----------------------+                    +-------------------------------+
```

### 1. Servidor (`ServidorTcpEdad`)
- **`com.edad.Principal`**: Punto de entrada que inicializa la GUI centrada con el Look & Feel Nimbus/System.
- **`com.edad.modelo.CalculoEdad`**: Encapsula la lógica exclusiva del cálculo ($días = años \times 365$), clase interna estática `ResultadoEdad` ($diasAproximados, mensaje$) y validación de entrada ($edad > 0$).
- **`com.edad.servidor.ServidorTcp`**: Escucha solicitudes entrantes en un puerto TCP configurable (por defecto `9007`), administra clientes concurrentes mediante un `Map<String, SubProcesoCliente>` concurrente y notifica eventos a la interfaz gráfica.
- **`com.edad.servidor.SubProcesoCliente`**: Hilo derivado (`extends Thread`) que gestiona la comunicación con cada cliente individual, formatea logs con timestamp (`dd-MM-yyyy hh:mm:ss a`) y sincroniza con la GUI.
- **`com.edad.vistas.VentanaPrincipal`**: Formulario Swing con `JTabbedPane`:
  - **Pestaña CONEXIÓN**: Muestra la IP local (detectada dinámicamente), campo para el Puerto, indicador de estado ("DETENIDO" / "ONLINE") y botón para Iniciar/Detener el servicio.
  - **Pestaña LOG DE CONEXIONES**: `JTextArea` dentro de un `JScrollPane` con actualización dinámica en tiempo real y botón **LIMPIAR**.

### 2. Cliente (`ClienteTcpEdad`)
- **`com.edad.cliente.Principal`**: Punto de entrada `main()` que inicia la interfaz del cliente.
- **`com.edad.cliente.vistas.VentanaPrincipal`**: Formulario Swing con `JTabbedPane`:
  - **Pestaña CONEXIÓN**: Campo IP Servidor (default `localhost`), Puerto (default `9007`), estado ("Desconectado" / "Conectado") y botón Conectar/Desconectar.
  - **Pestaña CALCULAR EDAD**: Campo de texto para la edad en años, botón **CALCULAR**, etiqueta para mostrar los días y el mensaje aclaratorio *"Estimación aproximada considerando 365 días por año"*.
  - **Multihilo**: Las peticiones de red se ejecutan en hilos secundarios para mantener la interfaz de usuario fluida y receptiva.

---

## 🚀 Guía de Ejecución en NetBeans IDE

1. **Clonar o descargar el repositorio**:
   ```bash
   git clone https://github.com/Levelasquez15/Parcial-sistemas-distribuidos--32.git
   ```
2. **Abrir los Proyectos en NetBeans**:
   - Abrir NetBeans IDE.
   - Ir a `File > Open Project...` (o `Ctrl + Shift + O`).
   - Seleccionar e importar la carpeta `ServidorTcpEdad`.
   - Seleccionar e importar la carpeta `ClienteTcpEdad`.

3. **Ejecutar el Servidor**:
   - Hacer clic derecho sobre el proyecto `ServidorTcpEdad` > **Run** (o `Shift + F6` sobre `com.edad.Principal.java`).
   - En la pestaña **CONEXIÓN**, verificar el puerto (`9007`) y hacer clic en **Iniciar Servicio**. El estado cambiará a **ONLINE**.

4. **Ejecutar el Cliente**:
   - Hacer clic derecho sobre el proyecto `ClienteTcpEdad` > **Run** (o `Shift + F6` sobre `com.edad.cliente.Principal.java`).
   - En la pestaña **CONEXIÓN**, ingresar `localhost` y el puerto `9007`, luego hacer clic en **Conectar**.
   - Ir a la pestaña **CALCULAR EDAD**, ingresar la edad en años (ejemplo: `25`) y presionar **CALCULAR**.
   - Se mostrarán los días aproximados (`9125 días`) junto con la nota aclaratoria de 365 días por año.

---

