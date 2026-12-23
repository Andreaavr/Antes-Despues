# Spec: agente presentador de «¿Antes o Después?»

Fuente de verdad del comportamiento del juego y de su agente (SDD).
Cada requisito tiene al menos un test que lo cita con un comentario `// <id>`;
`TrazabilidadTest` falla si alguno no lo tiene. Esta spec solo la cambian las personas.

## Objetivo

Un agente basado en un modelo de lenguaje existente (Ollama) elige en cada ronda la canción,
el modo y la dificultad según cómo juega cada persona, y redacta las pistas.
Un harness lo guía, lo limita y comprueba cada decisión antes de que llegue al jugador.

## Reglas del juego

- **J1** Solo se puede responder una vez a cada pregunta.
- **J2** La partida termina cuando el jugador pierde todas sus vidas.
- **J3** En el modo Año, el año de referencia nunca coincide con el real ni está en el futuro, y la respuesta correcta es coherente con él.
- **J4** En el modo Artista hay 4 artistas distintos y uno de ellos es el correcto.
- **J5** El jugador elige un modo (Año o Artista) y un nivel. Cada nivel tiene sus vidas: Baja 5, Media 3, Alta 2.
- **J6** En nivel Alta no se pueden pedir pistas.

## Requisitos del agente y su harness

- **A1** El agente solo puede proponer canciones que existen en el catálogo.
- **A2** No puede repetir una canción en la misma partida.
- **A3** Solo puede usar los modos que ha elegido el jugador.
- **A4** La dificultad está dentro del rango del nivel elegido: Baja de 1 a 2, Media de 2 a 4, Alta de 4 a 5.
- **A5** Cada decisión incluye un motivo de entre 15 y 150 caracteres, que se enseña al jugador después de responder.
- **A6** Las pistas no contienen números, el título ni el artista, y tienen como máximo 30 palabras.
- **A7** Si el harness rechaza una propuesta, el agente recibe qué falla y cómo arreglarlo, y puede reintentarlo. Lo mismo si responde sin usar herramientas o usa una que no existe.
- **A8** El agente tiene un máximo de 6 pasos para elegir pregunta y 3 para una pista. Si no termina o el modelo falla, el juego sigue con el plan B (reglas fijas).
- **A9** Cada paso del agente queda registrado en la traza.
- **A10** El agente no puede corregir respuestas ni modificar la partida: solo recibe una vista de solo lectura del jugador.
- **A11** Para redactar una pista, el modelo solo recibe el género y el país, nunca el título, el artista ni el año.
- **A13** El objetivo de cada ronda incluye el historial del jugador (contexto), para no gastar una llamada al modelo en pedirlo.
- **A12** El adaptador de Ollama traduce correctamente las herramientas, las llamadas y sus resultados.

## Arquitectura (MVC)

- **M1** El modelo no depende de la vista, del controlador ni de Swing.
- **M2** La vista no usa el agente, el harness, la IA ni los servicios.
- **M3** El controlador no depende de Swing: solo de interfaces.
- **M4** Solo los estados de la partida cambian su estado, su pregunta o sus respuestas (patrón Estado).

## Fuera de alcance

- Entrenar un modelo propio.
- Que la IA corrija respuestas o asigne puntos.
