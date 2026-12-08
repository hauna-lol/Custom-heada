# HeadChanger — Minecraft 1.21 (Fabric) · 100 % client-side

Cambia **solo visualmente** (en tu cliente) la cabeza de jugador que llevas en el slot del casco, usando
PNGs de tu PC. El servidor sigue viendo la cabeza original: no se toca el `ItemStack`, ni NBT/componentes,
ni inventario, ni paquetes. Todo ocurre en el renderizado.

## Requisitos (los tres mods deben estar instalados en la carpeta `mods/`)
| Pieza | Versión objetivo |
|---|---|
| Minecraft | **1.21** (exacto; `fabric.mod.json` rechaza 1.21.1+) |
| Fabric Loader | ≥ 0.15.11 (proyecto compila con 0.16.0) |
| Fabric API | 0.102.0+1.21 |
| Cloth Config API | 15.0.x (Fabric) |
| Mod Menu | 11.0.0 |
| Java | 21 |

## Compilar (genera el JAR)
```
./gradlew build          # Windows: gradlew.bat build
```
JAR resultante: `build/libs/headchanger-1.0.0.jar` (no usar el `-sources.jar`).
Para probar en entorno de desarrollo: `./gradlew runClient`.
En IntelliJ IDEA: *File → Open* sobre la carpeta (importa `build.gradle`), esperar la sincronización de Gradle.

## Uso (todo por interfaz, sin comandos)
Menú de Mods → HeadChanger → **Configure**:
* **General**: Enable HeadChanger, Visual replacement, Apply to other players (opcional), estado actual,
  botones Hide Head / Unhide Head / Reset Original. *(Los interruptores se aplican con "Save & Quit"; los botones, al instante.)*
* **Head Library**: miniatura + nombre + **Select** + **Delete** (Delete pide una segunda pulsación para confirmar).
  Select aplica al instante y además muestra la cabeza si estaba oculta.
* **Import Media**: **Import PNG** (explorador nativo de archivos) → vista previa → nombre → **Save** / **Cancel**.
* **Active Head**: vista previa, nombre, **Change** (abre la biblioteca), **Reset Original**, **Hide / Unhide**.

Datos persistentes: `config/headchanger/headchanger.json` y `config/headchanger/heads/*.png`.

## Formatos de imagen aceptados
PNG de skin de Minecraft: 64×64, 64×32 (legado) o múltiplos HD (128×128, … hasta 1024), máx. 4 MB.
Otros tamaños/archivos corruptos muestran un mensaje de error en la GUI (no crashean).

## Cómo funciona (render)
Mixin en `HeadFeatureRenderer.render(...)` (la capa que dibuja el casco de entidades vivas):
* `HEAD` + cancel → **Hide**.
* `@Redirect` de `SkullBlockEntityRenderer.getRenderLayer(SkullType, ProfileComponent)` → devuelve la capa con tu textura.
Solo actúa si el casco es `player_head` y la entidad es tu jugador (o cualquier jugador si activas la opción opcional).
Todos los inyectores usan `require = 0`: si otro mod choca, el hook simplemente no se aplica en vez de crashear.
Al arrancar, `latest.log` incluye `Head render hook is active.` la primera vez que el hook se ejecuta.

## Límites conocidos
* **Primera persona:** Minecraft no dibuja el casco del propio jugador en primera persona (solo la tercera persona,
  el inventario y F5). No hay nada que sustituir ahí.
* "Aplicar a otros jugadores" reemplaza/oculta **todas** las cabezas de jugador ajenas con la misma textura, solo en tu pantalla.
* Solo se sustituyen cabezas de jugador (`player_head`); otros cascos o modelos de resource pack del servidor no se tocan.
* El selector de archivos usa AWT (`FileDialog`); si el sistema es headless se muestra un error en la GUI.
