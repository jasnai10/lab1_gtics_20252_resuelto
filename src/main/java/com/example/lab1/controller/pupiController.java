package com.example.lab1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;

@Controller
public class pupiController {

    // Variables de instancia
    private String[][] arreglo;  // Tablero global
    private List<String> palabras = new ArrayList<>();  // Lista de palabras a buscar
    private Set<String> palabrasEncontradas = new HashSet<>();

    // Ruta para la configuración del juego
    @GetMapping(value="/pupiletras")
    public String pupiletras() {
        return "config";  // Vista de configuración
    }

    // Ruta para iniciar el juego
    @PostMapping(value="/jugar")
    public String guardar(@RequestParam("filas") int filas,
                          @RequestParam("columnas") int columnas,
                          @RequestParam("palabras") String palabrasStr,
                          Model model) {

        // Guardar las palabras en la lista
        palabras.clear();
        String[] words = palabrasStr.split(" ");
        for (String word : words) {
            palabras.add(word);
            System.out.println("Palabra añadida: " + word);
        }

        // Crear el tablero con letras aleatorias
        String[] abecedario = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"};
        int cantFilas = filas;
        int cantColumnas = columnas;
        arreglo = new String[cantFilas][cantColumnas];
        Random rand = new Random();

        // Llenar el tablero con letras aleatorias
        for (int i = 0; i < cantFilas; i++) {
            for (int j = 0; j < cantColumnas; j++) {
                arreglo[i][j] = abecedario[rand.nextInt(abecedario.length)];
            }
        }

        // Pasar el tablero y las palabras a la vista
        model.addAttribute("arreglo", arreglo);
        model.addAttribute("palabras", palabras);  // Pasar las palabras al modelo

        return "juego";  // Vista del juego
    }

    // Ruta para buscar la palabra
    @PostMapping(value="/buscar")
    public String buscar(@RequestParam("coordenada1") String coordenada1,
                         @RequestParam("coordenada2") String coordenada2,
                         Model model) {

        // Dividir las coordenadas de inicio y fin
        String[] coordInicio = coordenada1.split(",");
        String[] coordFinal = coordenada2.split(",");

        int filaInicio = Integer.parseInt(coordInicio[0]) - 1;
        int columnaInicio = Integer.parseInt(coordInicio[1]) - 1;
        int filaFinal = Integer.parseInt(coordFinal[0]) - 1;
        int columnaFinal = Integer.parseInt(coordFinal[1]) - 1;

        boolean palabraEncontrada = false;
        String palabraEncontradaTexto = "";

        // Verificar si la palabra está en las coordenadas proporcionadas
        for (String palabra : palabras) {
            if (buscarPalabraEnTablero(filaInicio, columnaInicio, filaFinal, columnaFinal, palabra)) {
                palabraEncontrada = true;
                palabraEncontradaTexto = palabra;
                palabrasEncontradas.add(palabra); //vamos añadiendo al conjunto de palabras encontradas
                // Marcar la palabra en el tablero
                marcarPalabra(filaInicio, columnaInicio, filaFinal, columnaFinal, palabra);
                break;
            }
        }

        if (palabraEncontrada) {
            model.addAttribute("mensaje", "¡Se ha encontrado la palabra " + palabraEncontradaTexto + "!");
        } else {
            model.addAttribute("mensaje", "Palabra no encontrada.");
        }

        // Verificar si todas las palabras fueron encontradas
        if (palabrasEncontradas.size() == palabras.size()) {
            model.addAttribute("mensajeFinal", "¡Has encontrado todas las palabras!");
        }

        model.addAttribute("arreglo", arreglo);  // Mostrar el tablero actualizado
        return "juego";  // Volver a la vista del juego
    }

    // Método para buscar la palabra en el tablero en diferentes direcciones
    public boolean buscarPalabraEnTablero(int filaInicio, int columnaInicio, int filaFinal, int columnaFinal, String palabra) {
        int longitudPalabra = palabra.length();

        // Verificar si la palabra está en horizontal
        if (filaInicio == filaFinal && columnaFinal - columnaInicio == longitudPalabra - 1) {
            for (int i = 0; i < longitudPalabra; i++) {
                if (!arreglo[filaInicio][columnaInicio + i].equals(String.valueOf(palabra.charAt(i)))) {
                    return false;
                }
            }
            return true;  // Palabra encontrada en horizontal
        }

        // Verificar si la palabra está en horizontal de derecha a izquierda
        if (filaInicio == filaFinal && columnaInicio - columnaFinal == longitudPalabra - 1) {
            for (int i = 0; i < longitudPalabra; i++) {
                // Aquí, recorremos las celdas de derecha a izquierda (es decir, empezamos en columnaInicio y vamos hacia columnaFinal)
                if (!arreglo[filaInicio][columnaInicio - i].equals(String.valueOf(palabra.charAt(i)))) {
                    return false;
                }
            }
            return true;  // Palabra encontrada en horizontal de derecha a izquierda
        }

        // Verificar si la palabra está en vertical
        if (columnaInicio == columnaFinal && filaFinal - filaInicio == longitudPalabra - 1) {
            for (int i = 0; i < longitudPalabra; i++) {
                if (!arreglo[filaInicio + i][columnaInicio].equals(String.valueOf(palabra.charAt(i)))) {
                    return false;
                }
            }
            return true;  // Palabra encontrada en vertical
        }

        //Verificaremos si está de abajo para arriba
        if(columnaInicio == columnaFinal && filaInicio - filaFinal == longitudPalabra -1) {
            for (int i = 0; i < longitudPalabra; i++) {
                if (!arreglo[filaInicio - i][columnaInicio].equals(String.valueOf(palabra.charAt(i)))) {
                    return false;
                }
            }
            return true;
        }

        // Verificar si la palabra está en diagonal (de arriba a la derecha)
        if (Math.abs(filaFinal - filaInicio) == Math.abs(columnaFinal - columnaInicio)) {
            // Buscar en diagonal inferior derecha
            for (int i = 0; i < longitudPalabra; i++) {
                if (!arreglo[filaInicio + i][columnaInicio + i].equals(String.valueOf(palabra.charAt(i)))) {
                    return false;
                }
            }
            return true;  // Palabra encontrada en diagonal inferior derecha
        }

        // Verificar si la palabra está en diagonal (de abajo a la izquierda)
        if (Math.abs(filaFinal - filaInicio) == Math.abs(columnaFinal - columnaInicio)) {
            // Buscar en diagonal superior izquierda
            for (int i = 0; i < longitudPalabra; i++) {
                if (!arreglo[filaInicio - i][columnaInicio - i].equals(String.valueOf(palabra.charAt(i)))) {
                    return false;
                }
            }
            return true;  // Palabra encontrada en diagonal superior izquierda
        }


        return false;  // Palabra no encontrada
    }

    // Método para marcar la palabra en el tablero
    public void marcarPalabra(int filaInicio, int columnaInicio, int filaFinal, int columnaFinal, String palabra) {
        int longitudPalabra = palabra.length();

        // Marcar horizontal
        if (filaInicio == filaFinal && columnaFinal - columnaInicio == longitudPalabra - 1) {
            for (int i = 0; i < longitudPalabra; i++) {
                arreglo[filaInicio][columnaInicio + i] = "<span class='highlight'>"  + arreglo[filaInicio][columnaInicio + i] + "</span>";
            }
        }

        // Marcar vertical
        if (columnaInicio == columnaFinal && filaFinal - filaInicio == longitudPalabra - 1) {
            for (int i = 0; i < longitudPalabra; i++) {
                arreglo[filaInicio + i][columnaInicio] = "<span class='highlight'>"  + arreglo[filaInicio + i][columnaInicio] + "</span>";
            }
        }

        // Marcar diagonal
        if (Math.abs(filaFinal - filaInicio) == Math.abs(columnaFinal - columnaInicio)) {
            for (int i = 0; i < longitudPalabra; i++) {
                arreglo[filaInicio + i][columnaInicio + i] ="<span class='highlight'>" + arreglo[filaInicio + i][columnaInicio + i] + "</span>";
            }
        }
    }
}
