# Comparador de Servicios (`Comparador`)

Programa en Java que solicita dos URLs por consola, realiza un número configurable de peticiones HTTP (`GET`) a cada una reutilizando un único `HttpClient` con *timeout*, mide el tiempo medio de respuesta en milisegundos con `System.nanoTime()` y calcula el tamaño del cuerpo de la respuesta en caracteres.

## Requisitos y características implementadas

- **Petición de URLs:** Solicita dos URLs distintas al usuario por consola (por ejemplo, `https://www.google.com` y `https://www.bing.com`).
- **Medición por rondas:** Ejecuta `RONDAS_MEDICION = 3` peticiones a cada web usando un bucle controlado por dicha constante.
- **Cliente HTTP único y *timeout*:** Crea un único `HttpClient` con tiempo límite de conexión y de respuesta (`Duration.ofSeconds(5)`), siguiendo redirecciones normales.
- **Tiempo medio en milisegundos:** Mide cada petición con `System.nanoTime()` y calcula la media en `ms`.
- **Tamaño de respuesta:** Obtiene la longitud en caracteres del cuerpo de la respuesta (`response.body().length()`).
- **Gestión de errores sin trazas:** Si una web no responde, no existe o la URL no es válida, muestra un mensaje informativo sin lanzar trazas de error (`stack trace`) y la excluye de la comparación.
- **Formato de salida:**
  - `La web más rápida ha sido: [URL] con una media de [X] ms`
  - `La web con más contenido ha sido: [URL] con [X] caracteres`

## Compilación y ejecución

Desde una terminal en la carpeta donde se encuentra `Comparador.java` (requiere JDK 11 o superior):

```bash
javac Comparador.java
java Comparador
```

### Ejemplo de uso (dos webs válidas)

```text
Introduce la primera URL (ej. https://www.google.com): https://www.google.com
Introduce la segunda URL (ej. https://www.bing.com): https://www.bing.com

Iniciando mediciones (3 rondas por web)...

--- RESULTADOS ---
La web más rápida ha sido: ... con una media de ... ms
La web con más contenido ha sido: ... con ... caracteres
```

### Ejemplo de uso (una web que no responde)

```text
Introduce la primera URL (ej. https://www.google.com): https://www.google.com
Introduce la segunda URL (ej. https://www.bing.com): https://noexiste.invalid

Iniciando mediciones (3 rondas por web)...
No se ha podido conectar con https://noexiste.invalid (ronda 1).

--- RESULTADOS ---
La web https://noexiste.invalid no ha respondido y no se tendrá en cuenta.
La web más rápida ha sido: https://www.google.com con una media de ... ms
La web con más contenido ha sido: https://www.google.com con ... caracteres
```

## Estructura del proyecto

- `Comparador.java`: Clase principal con la lógica de lectura de entradas, configuración de `HttpClient`, bucle de medición (`medirWeb`), cálculo de medias y presentación de resultados.

## Declaración de uso de IA

- **Herramienta utilizada:** Gemini.
- **Para qué se usó:** Apoyo en la estructura inicial del programa en Java, explicación del funcionamiento de `HttpClient`, `System.nanoTime()` y el cálculo de medias, y redacción de comentarios y creacion de `Readme.md`.
