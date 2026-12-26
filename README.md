# ¿Antes o Después?

Juego musical en Java: escuchas un fragmento de 30 segundos y adivinas si salió antes o después de un año, o quién lo canta.
Eliges un modo (Año o Artista) y un nivel:

| Nivel | Dificultad que puede elegir el agente | Vidas | Pistas |
|---|---|---|---|
| Baja | 1–2 | 5 | Sí |
| Media | 2–4 | 3 | Sí |
| Alta | 4–5 | 2 | No |

Dentro del rango del nivel, el agente sube o baja la dificultad según tu racha y tus vidas. A más dificultad, el año de referencia está más cerca del real y los artistas falsos son de la misma época.
Un **agente de IA** (un modelo de Ollama con herramientas) elige cada ronda según tus fallos, y un **harness** lo guía, lo limita y comprueba sus decisiones.

## Diagrama UML

Diagrama de clases del programa: paquetes MVC, patrones de diseño, agente y harness.

[![Diagrama de clases UML](docs/diagrama-uml.png)](docs/diagrama-uml.png)

### Patrones de diseño

| Estado | Estrategia |
|---|---|
| ![Patrón Estado](docs/patron-estado.png) | ![Patrón Estrategia](docs/patron-estrategia.png) |

| Fachada | Adaptador |
|---|---|
| ![Patrón Fachada](docs/patron-fachada.png) | ![Patrón Adaptador](docs/patron-adaptador.png) |

## Ejecutar

Necesitas Java 17 o superior, Maven e internet (para el audio).

```
mvn compile exec:java                          # con Ollama
mvn compile exec:java -Dexec.args=--simulado   # sin IA, con un modelo simulado
mvn verify                                     # todos los tests y comprobaciones
```

### Preparar Ollama

1. Instala Ollama desde ollama.com y ábrelo.
2. Descarga un modelo que admita herramientas: `ollama pull qwen2.5:7b`
3. Para usar otro: `mvn compile exec:java -Dollama.modelo=llama3.1`

Si Ollama no está abierto, el juego avisa y usa el modelo simulado.
El modelo simulado se equivoca a propósito de vez en cuando (canción inexistente, dificultad 7, pista con números) para que en la demo se vea cómo lo frena el harness.

Cada paso del agente se ve en la terminal y se guarda en `trazas/sesion-<fecha>.jsonl`.

## El agente

Agente = modelo de lenguaje + herramientas + bucle (pensar → actuar → observar) + condición de parada.

| Herramienta | Qué hace |
|---|---|
| `buscar_canciones` | Canciones sin usar, con filtro por década o género |
| `presentar_pregunta` | Entrega canción, modo, dificultad y motivo. Termina la ronda si el harness la acepta |
| `proponer_pista` | Entrega una pista. Termina si el harness la acepta |

El historial del jugador (aciertos por década y modo, vidas, racha y nivel) va ya en el objetivo de cada ronda, así que el agente suele necesitar solo 2 llamadas al modelo: buscar y presentar.

El bucle (`Agente`) no sabe nada del juego; todo lo específico está en el harness.

## Harness engineering

| Componente | Tipo | Dónde |
|---|---|---|
| Instrucciones del agente | Guía | `src/main/resources/guias/*.md` |
| Herramientas con esquema y vista de solo lectura del jugador | Guía y permiso | `modelo/harness/herramientas`, `EstadoJugador` |
| Contexto: el historial va en el objetivo; la pista solo recibe género y país | Guía | `ResumenJugador`, `DirectorAgente` |
| Canción existe, no repetida, modo permitido, dificultad dentro del nivel, motivo, pista sin datos | Sensores | `modelo/harness/sensores` |
| Errores que explican cómo corregir y vuelven al modelo | Retroalimentación | `PresentarPregunta`, `ProponerPista`, `Agente` |
| Puerta de salida: la ronda no empieza hasta pasar los sensores | Sensor | `PresentarPregunta` |
| Límite de pasos y plan B con reglas fijas | Límite | `DirectorAgente`, `DirectorSimple` |
| Traza de cada paso | Registro | `TrazaJsonl`, `TrazaConsola` |

La respuesta del jugador la corrige siempre el código del modo de juego, nunca el modelo.

## SDD y harness de desarrollo

- `specs/agente.md`: requisitos numerados (fuente de verdad).
- `AGENTS.md`: guía para agentes de código que modifiquen el proyecto.
- `mvn verify` ejecuta los sensores de desarrollo: tests de cada requisito, `TrazabilidadTest` (todo requisito tiene test) y `ArquitecturaTest` (reglas MVC y permisos del agente).

## Arquitectura MVC

| Parte | Paquete |
|---|---|
| Modelo | `modelo` (juego, agente, harness, IA, servicios) |
| Vista | `vista` (Swing) |
| Controlador | `controlador` (depende solo de interfaces) |

## Patrones de diseño

| Patrón | Dónde | Para qué |
|---|---|---|
| Estado | `Partida` y paquete `estado` | Permitir solo las acciones válidas en cada fase |
| Estrategia | `ModoJuego`: `ModoAnio`, `ModoArtista` | Cada modo crea sus preguntas y su respuesta correcta |
| Fachada | `MusicaFacade` | Ocultar Deezer y MusicBrainz |
| Adaptador | `ModeloOllama` | Traducir la API de Ollama a la interfaz `Modelo` del agente |

## SOLID

| Principio | Cómo se cumple | Ejemplos |
|---|---|---|
| **S** Responsabilidad única | Cada clase hace una sola cosa | Cada sensor comprueba una regla; `Agente` solo ejecuta el bucle; `TrazaJsonl` solo registra; la pantalla de juego se divide en `Marcador`, `TarjetaPresentador` y `PanelJuego` |
| **O** Abierto/cerrado | Se amplía con clases nuevas sin tocar las existentes | Un modo nuevo implementa `ModoJuego`; una regla nueva implementa `Sensor`; una herramienta nueva implementa `Herramienta`. El bucle del agente y el controlador no cambian |
| **L** Sustitución de Liskov | Las implementaciones de una interfaz son intercambiables | `ModeloOllama` / `ModeloSimulado`, `DirectorAgente` / `DirectorSimple`, `MusicaFacade` o una fuente falsa en los tests |
| **I** Segregación de interfaces | Interfaces pequeñas, cada cliente ve solo lo que usa | El agente solo ve `EstadoJugador` (lectura); la vista se divide en `EntradaVista` y `SalidaVista`; `Modelo`, `Sensor` y `Traza` tienen un solo método |
| **D** Inversión de dependencias | Lo importante depende de interfaces; las clases concretas se eligen en `Main` | El controlador recibe `VistaJuego`, `DirectorDeRonda`, `FuenteMusica`, `Reproductor` y el hilo de la interfaz como `Executor`, así que no depende de Swing |

Estas reglas no son solo intenciones: `ArquitecturaTest` comprueba que el modelo no depende de la vista (M1), que la vista no usa el agente (M2), que el controlador no depende de Swing (M3), que solo los estados modifican la partida (M4) y que el agente no recibe la partida (A10).

### Decisiones conscientes

- `DirectorAgente` crea sus herramientas y sensores: es el punto donde se monta el harness, igual que `Main` monta la aplicación. Añadir un sensor es una clase nueva y una línea en esa lista.
- Los métodos internos de `Partida` (`cambiarEstado`…) son públicos porque los estados están en su propio paquete; la regla M4 garantiza que nadie más los use.
- `Http` es una utilidad estática de infraestructura usada solo por los adaptadores (`ModeloOllama`, Deezer, MusicBrainz). En los tests se prueba la traducción de datos sin red.

## Comprobar los años

```
mvn compile exec:java -Dexec.mainClass=es.antesodespues.VerificarAnios
```

Compara `canciones.csv` con MusicBrainz. Antes, pon tu correo en `Http.java`.
