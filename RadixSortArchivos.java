import java.io.*;
import java.util.*;

public class RadixSortArchivos {
    
    public static void main(String[] args) {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        
        try {
            // Directorio donde buscar archivos
            File directorio = new File("C:/Archivos/");
            
            if (!directorio.exists() || !directorio.isDirectory()) {
                System.out.println("El directorio C:/Archivos/ no existe.");
                return;
            }
            
            // Listar archivos disponibles
            File[] archivos = directorio.listFiles();
            if (archivos == null || archivos.length == 0) {
                System.out.println("No hay archivos");
                return;
            }
            
            System.out.println("ARCHIVOS DISPONIBLES:");
            for (int i = 0; i < archivos.length; i++) {
                if (archivos[i].isFile()) {
                    System.out.println((i + 1) + ". " + archivos[i].getName());
                }
            }
            
            // Seleccionar archivo
            System.out.print("\nSelecciona el número del archivo a ordenar: ");
            String inputSeleccion = reader.readLine();
            int seleccion = Integer.parseInt(inputSeleccion);
            
            if (seleccion < 1 || seleccion > archivos.length) {
                System.out.println("Selección inválida.");
                return;
            }
            
            File archivoEntrada = archivos[seleccion - 1];
            System.out.println("Archivo seleccionado: " + archivoEntrada.getName());
            
            // Nombre del archivo de salida
            System.out.print("Ingresa el nombre para el archivo ordenado (sin extensión): ");
            String nombreSalida = reader.readLine().trim();
            
            if (nombreSalida.isEmpty()) {
                nombreSalida = "radix_ordenado_" + archivoEntrada.getName();
            } else {
                nombreSalida += ".txt";
            }
            
            File archivoSalida = new File(directorio, nombreSalida);
            
            // Procesar y ordenar con visualización de cada ciclo
            System.out.println("Iniciando Radix Sort con visualización de ciclos...");
            ordenarArchivoRadix(archivoEntrada.getAbsolutePath(), archivoSalida.getAbsolutePath());
            
            System.out.println("¡Proceso completado!");
            System.out.println("Archivo ordenado guardado como: " + archivoSalida.getAbsolutePath());
            
        } catch (NumberFormatException e) {
            System.err.println("Error: Debes ingresar un número válido.");
        } catch (IOException e) {
            System.err.println("Error de entrada/salida: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                System.err.println("Error al cerrar BufferedReader: " + e.getMessage());
            }
        }
    }
    
    // Método principal que ordena un archivo usando Radix Sort
    public static void ordenarArchivoRadix(String rutaArchivoEntrada, String rutaArchivoSalida) {
        try {
            // Leer números del archivo
            List<Integer> numeros = leerArchivo(rutaArchivoEntrada);
            
            if (numeros.isEmpty()) {
                System.out.println("El archivo está vacío o no contiene números válidos.");
                return;
            }
            
            System.out.println("Números leídos: " + numeros.size());
            
            // Convertir a array para ordenar
            int[] array = numeros.stream().mapToInt(Integer::intValue).toArray();
            
            // Mostrar array original
            System.out.println("\nARRAY ORIGINAL:");
            imprimirArrayCompleto(array);
            
            // Encontrar el número máximo para saber la cantidad de dígitos
            int max = encontrarMaximo(array);
            System.out.println("Número máximo: " + max);
            System.out.println("Dígitos a procesar: " + String.valueOf(max).length());
            
            // Aplicar Radix Sort con visualización de cada ciclo
            radixSort(array, max);
            
            // Guardar resultado ordenado
            guardarArchivo(array, rutaArchivoSalida);
            
            // Mostrar array ordenado final
            System.out.println("\nARRAY ORDENADO FINAL:");
            imprimirArrayCompleto(array);
            
        } catch (IOException e) {
            System.err.println("Error al procesar archivos: " + e.getMessage());
        }
    }
    
    // Método Radix Sort principal con visualización
    private static void radixSort(int[] array, int maximo) {
        System.out.println("\nINICIANDO RADIX SORT");
        System.out.println("========================");
        
        int ciclo = 1;
        
        // Realizar counting sort para cada dígito
        for (int exp = 1; maximo / exp > 0; exp *= 10) {
            System.out.println("\nCICLO " + ciclo + " - Procesando dígito en posición: " + exp);
            System.out.println("----------------------------------------");
            
            long inicio = System.currentTimeMillis();
            
            // Mostrar estado antes del ciclo
            System.out.print("ANTES del ciclo " + ciclo + ": ");
            imprimirArrayCompleto(array);
            
            // Aplicar counting sort para este dígito
            countingSortPorDigito(array, exp);
            
            long fin = System.currentTimeMillis();
            
            // Mostrar estado después del ciclo
            System.out.print("DESPUÉS del ciclo " + ciclo + ": ");
            imprimirArrayCompleto(array);
            
            System.out.println("Tiempo del ciclo: " + (fin - inicio) + " ms");
            
            // Mostrar análisis del ciclo
            System.out.println("ANÁLISIS del ciclo " + ciclo + ":");
            System.out.println("   - Dígito procesado: " + (ciclo == 1 ? "UNIDADES" : 
                               ciclo == 2 ? "DECENAS" : 
                               ciclo == 3 ? "CENTENAS" : 
                               ciclo == 4 ? "MILLARES" : "POSICIÓN " + exp));
            System.out.println("   - Números ordenados por este dígito");
            
            ciclo++;
            
            // Pequeña pausa para visualización
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        System.out.println("\nRADIX SORT COMPLETADO - Total de ciclos: " + (ciclo - 1));
        System.out.println("========================");
    }
    
    // Counting Sort para un dígito específico
    private static void countingSortPorDigito(int[] array, int exp) {
        int n = array.length;
        int[] output = new int[n];
        int[] count = new int[10];
        
        // Inicializar count array
        Arrays.fill(count, 0);
        
        // Contar la frecuencia de cada dígito
        for (int i = 0; i < n; i++) {
            int digito = (array[i] / exp) % 10;
            count[digito]++;
        }
        
        // Cambiar count[i] para que contenga la posición actual de este dígito en output[]
        for (int i = 1; i < 10; i++) {
            count[i] += count[i - 1];
        }
        
        // Construir el array de salida
        for (int i = n - 1; i >= 0; i--) {
            int digito = (array[i] / exp) % 10;
            output[count[digito] - 1] = array[i];
            count[digito]--;
        }
        
        // Copiar el array de salida al array original
        System.arraycopy(output, 0, array, 0, n);
    }
    
    // Encontrar el valor máximo en el array
    private static int encontrarMaximo(int[] array) {
        int max = array[0];
        for (int i = 1; i < array.length; i++) {
            if (array[i] > max) {
                max = array[i];
            }
        }
        return max;
    }
    
    // Método para imprimir el array completo
    private static void imprimirArrayCompleto(int[] array) {
        for (int i = 0; i < array.length; i++) {
            System.out.print(array[i]);
            if (i < array.length - 1) {
                System.out.print(" | ");
            }
        }
        System.out.println();
    }
    
    // Leer números desde archivo
    private static List<Integer> leerArchivo(String rutaArchivo) throws IOException {
        List<Integer> numeros = new ArrayList<>();
        BufferedReader fileReader = new BufferedReader(new FileReader(rutaArchivo));
        String linea;
        int lineasLeidas = 0;
        int numerosInvalidos = 0;
        
        while ((linea = fileReader.readLine()) != null) {
            lineasLeidas++;
            linea = linea.trim();
            
            if (!linea.isEmpty()) {
                try {
                    numeros.add(Integer.parseInt(linea));
                } catch (NumberFormatException e) {
                    numerosInvalidos++;
                    System.err.println("Número inválido en línea " + lineasLeidas + ": '" + linea + "'");
                }
            }
        }
        fileReader.close();
        
        if (numerosInvalidos > 0) {
            System.out.println("Se ignoraron " + numerosInvalidos + " números inválidos.");
        }
        
        return numeros;
    }
    
    // Guardar números ordenados en archivo
    private static void guardarArchivo(int[] array, String rutaArchivo) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(rutaArchivo));
        for (int numero : array) {
            writer.write(String.valueOf(numero));
            writer.newLine();
        }
        writer.close();
    }
}