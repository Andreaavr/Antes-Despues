# Guía para agentes de código

Si eres un agente (Claude Code, Codex, Cursor…) modificando este proyecto, lee esto primero.

## Mapa

- `specs/agente.md`: requisitos (fuente de verdad). **No la modifiques**: la cambian las personas.
- `modelo/`: reglas del juego. `modelo/agente/`: bucle genérico del agente.
  `modelo/harness/`: guías, herramientas, sensores y traza. `modelo/ia/`: modelos (Ollama y simulado).
- `vista/`: Swing. `controlador/`: une vista y modelo.

## Reglas

1. Todo requisito nuevo va primero a la spec y lleva un test con `// <id>`.
2. El modelo no importa nada de `vista`, `controlador`, `javax.swing` ni `java.awt`.
3. El agente solo recibe `EstadoJugador` (solo lectura). Nunca le pases `Partida`.
4. Una comprobación nueva sobre el agente es un `Sensor` nuevo, no un `if` en el bucle.
5. No borres ni debilites tests para que el build pase.

## Comprobar

`mvn verify` ejecuta todos los sensores: tests, trazabilidad spec→tests y reglas de arquitectura.
No des una tarea por terminada si falla.
