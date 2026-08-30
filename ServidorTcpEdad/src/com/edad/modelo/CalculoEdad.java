package com.edad.modelo;

/**
 * Modelo encargado de realizar los cálculos de edad y validaciones correspondientes.
 */
public class CalculoEdad {

    /**
     * Clase interna estática que representa el resultado del cálculo de edad.
     */
    public static class ResultadoEdad {
        private final int diasAproximados;
        private final String mensaje;

        public ResultadoEdad(int diasAproximados, String mensaje) {
            this.diasAproximados = diasAproximados;
            this.mensaje = mensaje;
        }

        public int getDiasAproximados() {
            return diasAproximados;
        }

        public String getMensaje() {
            return mensaje;
        }
    }

    /**
     * Valida que la edad en años sea un entero positivo mayor que cero.
     * 
     * @param edadAnios Edad ingresada por el usuario.
     * @return true si la edad es válida (> 0), false de lo contrario.
     */
    public static boolean esValido(int edadAnios) {
        return edadAnios > 0;
    }

    /**
     * Realiza el cálculo exclusivo de días (años * 365) y retorna el resultado encapsulado.
     * 
     * @param edadAnios Edad en años cumplidos.
     * @return Objeto ResultadoEdad con los días calculados y mensaje aclaratorio.
     * @throws IllegalArgumentException si la edad no es mayor que cero.
     */
    public static ResultadoEdad calcularDias(int edadAnios) {
        if (!esValido(edadAnios)) {
            throw new IllegalArgumentException("La edad debe ser un entero positivo mayor a cero.");
        }
        int dias = edadAnios * 365;
        String mensaje = "Estimación aproximada considerando 365 días por año";
        return new ResultadoEdad(dias, mensaje);
    }
}
