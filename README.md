# Pac-Man Dinámico

Arcade infinito en Java / libGDX (2.5D top-down). Cada ronda genera un laberinto nuevo con un **grafo explícito**, **recursive backtracking** y un **BFS** que valida conectividad y persigue al jugador.

## CV bullet

> Procedural maze generation on an explicit graph, recursive backtracking plus braid/validation, and BFS pathfinding for ghosts. libGDX 2.5D arcade loop with State-based ghost modes.

## Run

Requiere **JDK 21**.

```bash
./gradlew lwjgl3:run
```

Windows:

```bat
gradlew.bat lwjgl3:run
```

Tests del generador (sin abrir ventana):

```bash
./gradlew :core:test
```

Runnable JAR: `./gradlew lwjgl3:jar` → `lwjgl3/build/libs/pacmanDinamico-1.0.0.jar`.

## Cómo se juega

- **WASD / flechas**: mover. El giro se bufferiza en la intersección.
- **ESC**: pausa.
- **F1**: overlay del grafo y del path BFS de cada fantasma (demo de entrevista).
- 3 vidas. No hay win: al limpiar los dots se regenera el maze, sube la ronda y se suma un fantasma (máximo 4). Después de 4, sube la velocidad y se acorta el frightened.
- Pelota azul: fantasmas a estado `FRIGHTENED`; comerlos los manda a la casa (`EATEN`) y vuelven en `CHASE`.

## Pipeline del maze

1. Stamp de la ghost house en el centro (un gate; el jugador no entra).
2. Recursive backtracking en pasillos de 1 tile.
3. Braid local: cada dead-end abre una pared adyacente a un pasillo.
4. BFS desde el spawn del jugador; si hay islas, se regenera (seed logueable en `Maze.seed()`).

El pathfinding de los fantasmas **reutiliza** el mismo BFS del validador (`graph.Pathfinder`).

## Arquitectura

- `graph` — ADT `Graph` + `Pathfinder` (sin libGDX)
- `maze` — generador, stamp, braid, validador
- `entity` — Player, Ghost, `GhostState`
- `sim` — `GameSession`: score, vidas, ronda, reglas
- `render` / `ui` / `screens` — 2.5D + Scene2D

El generador y el grafo no conocen al renderer.

## Controles de demo (entrevista)

Arrancar, Play, **F1**. Se ve el grafo y las rutas BFS. Comer todos los dots muestra que el maze no es un layout fijo.
