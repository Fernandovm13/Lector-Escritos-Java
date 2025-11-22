# Lectores-Escritores con Monitor (Java)

## Descripción
Ejemplo didáctico en Java que resuelve el problema **lectores-escritores** usando un **monitor** implementado con `synchronized`, `wait()` y `notifyAll()`. La política por defecto es **preferencia a escritores** (evita starvation de escritores). Código compacto, fácil de leer y listo para compilar.

## Contenido
- `ReadersWritersDemo.java` — todo el ejemplo en un único archivo (monitor, recurso, hilos y `main`).

## Cómo compilar y ejecutar
Desde la terminal (en la carpeta donde esté el archivo):

```bash
javac ReadersWritersDemo.java
java ReadersWritersDemo
