# RPG Life — Android nativo (Kotlin + Jetpack Compose)

Aplicación Android offline que convierte tus actividades reales en una aventura RPG retro de 16 bits:
el personaje gana XP, sube de nivel, desarrolla habilidades, completa misiones, desbloquea logros y colecciona objetos.

## Repositorio

- Código fuente y documentación: https://github.com/Karmas78/RpgLife
- Actualizaciones (APK y manifiesto): sección **Releases** del mismo repositorio.
- No se publican en git: APK compilados, `update.json` generado ni la clave de firma (`keystore/`).

## Estado

- Proyecto completo en `RpgLife/`, compilado y con pruebas unitarias aprobadas.
- APK instalable: `RPG-Life-v1.5.apk` (en la raíz del proyecto).
- Funciona sin conexión y sin cuentas. Solo el actualizador consulta el canal de actualizaciones (GitHub Releases) cuando se abre Más o se pulsa «Buscar actualización».

## Novedades de la v1.5

- **Biblioteca más clara**: panel de instrucciones, botones «Marcar terminado» / «Marcar completado» y accesos directos desde Inicio y Más para registrar que terminaste un libro, audiolibro, juego o curso.
- **Nueva aldea pixel art**: estilo cálido de día/atardecer, con casas detalladas, plaza, río, puente, molino, biblioteca, torre y castillo; sigue creciendo en 10 niveles con la XP total.
- **Guía rápida** dentro de Configuración y textos de versión dinámicos; revisión general de textos de la interfaz.

## Novedades de la v1.4

- **Sistema de profesiones y renacimiento** inspirado en RPG clásicos:
  - Ciclo normal: Aprendiz (1–9) → 1.ª profesión (10–29) → 2.ª profesión (30–69) → profesión máxima (70–99).
  - Al **nivel 99** se puede **renacer** desde la ficha de Personaje: vuelves al nivel 1 como **Alto Aprendiz**, conservas XP total, habilidades, inventario, logros, misiones, diario y estadísticas, y comienzas un nuevo árbol de profesiones (cambios a los niveles 10 y 50).
  - Se puede renacer repetidamente cada vez que se alcance el nivel 99; cada renacimiento añade el distintivo «Renacido N».
  - Cada rama tiene sus propias profesiones: Guerrero → Caballero → Lord Caballero → Lord Caballero Supremo; Mago → Brujo → Archimago → Archimago Supremo; Pícaro → Asesino → Asesino Cruz → Asesino Cruz Supremo; Sacerdote → Sumo Sacerdote → Alto Sacerdote → Alto Sacerdote Supremo.
  - Sprites propios por etapa (mismo pack CC-BY 3.0 de Charles Gabriel): Aprendiz/Alto Aprendiz, guerrero/caballero/paladín, mago/brujo/archimago, pícaro/ninja/samurai y sacerdote/ángel.
  - Aviso de cambio de profesión en el diálogo de resultados y nuevo sonido/animación.
  - Migración automática de la base de datos Room (v1 → v2) y compatibilidad con respaldos antiguos.

## Novedades de la v1.3

- **Iconos de interfaz renovados** con el **RPG Icon Mega-Pack** de DesignClarity (CC0 1.0 Universal): pestañas, habilidades, logros, misiones, inventario, biblioteca, categorías y objetos. Créditos dentro de la app (Configuración → Créditos gráficos), README y `tools/assets/icons-megapack/`.
- Iconos de categoría de Exploración y Descanso corregidos para usar brújula y campamento.

## Novedades de la v1.2

- **Deshacer y corregir registros**: botón «Deshacer registro» al terminar una actividad, notas editables en el Diario y eliminación de registros con recálculo de XP general y de habilidad.
- **Registro rápido**: recuerda la última duración y cantidad por actividad, chips de 1/5/10/15/30/60 min y botón «Repetir lo de ayer» en Inicio.
- **Widget de pantalla de inicio** (nivel, minutos de hoy y acceso a registrar) y **accesos directos** al mantener pulsado el icono: Registrar, Temporizador, Misiones y Estadísticas.
- **Temporizador en notificación persistente** con Pausar/Reanudar, Terminar y Cancelar; puedes cerrar la app sin detenerlo.
- **«Tu próximo paso»** en Inicio: propone la acción más útil del momento.
- **Planes si-entonces**: «Cuando pase esto → haré aquello», con franja horaria y registro directo.
- **Racha flexible y días de descanso**: los días de descanso mantienen la racha sin contar como día activo.
- **«Día mínimo»**: 1 minuto también cuenta y se registra.
- **Evolución visual del personaje**: aura, alas, corona y marco por nivel (10/25/50/75).
- **Tu aldea**: escena pixel art que crece en 10 niveles con la XP total y nunca se pierde.
- **Retos de 7 días** opcionales (movimiento, lectura, aprendizaje, concentración) sin penalización.
- **Resumen semanal** en Inicio con minutos, sesiones, XP, racha y **tarjeta PNG para compartir**.
- **Diario de aventuras**: bitácora de notas agrupada por día.
- **Recompensas sorpresa**: cada 5 actividades se desbloquea un objeto cosmético/coleccionable aleatorio.
- **Health Connect opcional**: lee pasos y ejercicios de hoy y sugiere registrarlos; siempre confirmas.
- **Respaldo automático semanal** local (se conservan los últimos 4).
- **Sonidos chiptune y animación** al subir de nivel/completar misiones, con interruptor en Configuración.
- **Recordatorio inteligente**: máximo un aviso silencioso al día y solo si llevas 2 días o más sin registrar.

## Funcionalidades implementadas

### Personaje y experiencia
- Creación de personaje: nombre, clase (Guerrero, Mago, Pícaro, Sacerdote) y apariencia pixel art.
- 99 niveles. Fórmula centralizada en `ExperienceManager`: `XP siguiente nivel = nivel actual × 100`.
- Excedentes conservados, subida de varios niveles de una vez, historial de niveles y de XP.
- Al llegar a nivel 99 no se sube más, pero la XP total sigue registrándose.

### Habilidades
- 7 habilidades independientes: Vitalidad, Intelecto, Sabiduría, Disciplina, Creatividad, Exploración y Concentración.
- Progresión propia centralizada en `SkillManager`, con nivel, XP, XP total e historial vía movimientos de XP.

### Actividades
- Catálogo con 17 actividades iniciales en 8 categorías y 5 modalidades: tiempo, cantidad, páginas, capítulos y objetivo completado.
- Creación de actividades personalizadas con XP base, XP por unidad y límite diario.
- Registro manual con vista previa transparente del cálculo de recompensa.
- Temporizador de modo concentración persistente en Room: sobrevive a cambios de pantalla y cierre de la app porque calcula el tiempo con marcas temporales.
- Recompensas: XP general + XP de habilidad, con límite diario configurable y sin quitar XP por inactividad.

### Misiones
- Diarias (se renuevan con la fecha local), semanales (semana ISO), especiales (libro, audiolibro, videojuego, curso/proyecto), jefe semanal y personalizadas.
- Progreso automático al registrar actividades o terminar elementos de la biblioteca.
- Recompensas automáticas al completar. Historial de misiones conservado.
- Creación y eliminación de misiones propias.

### Inventario, logros y biblioteca
- Inventario con títulos, cosméticos, medallas, reliquias y coleccionables; equipar y desequipar títulos/cosméticos.
- 8 logros verificables: primeros pasos, lector, explorador, ciclista, aprendiz, disciplinado, coleccionista y veterano.
- Biblioteca con libros, audiolibros, videojuegos y cursos/proyectos: alta, avance, finalización con recompensa única y eliminación.

### Estadísticas exhaustivas e historial
- **Minutos y sesiones**: totales, hoy, semana, mes y año; promedios por sesión, por día activo y semanales.
- **Por día**: gráfico de los últimos 30 días y tabla detallada de los últimos 14 (minutos, sesiones y XP).
- **Por semana**: gráfico de 12 semanas y tabla detallada de 8 semanas.
- **Por mes**: tabla y barras de los últimos 6 meses con minutos, sesiones y XP.
- **Por categoría**: minutos, sesiones, porcentaje sobre el total y XP ganados.
- **Por actividad**: top 10 por minutos, sesiones, promedio por sesión y XP.
- **Por día de la semana** y **por franja horaria** (00–05, 06–11, 12–17, 18–23).
- **Calendario de intensidad** de los últimos 28 días según minutos.
- **Récords**: mejor día en minutos, mejor día en XP, mejor semana, mejor día de la semana, racha actual y mejor racha.
- **Biblioteca y objetivos**: libros, páginas, audiolibros, juegos, cursos, páginas/capítulos registrados, misiones por tipo y logros.
- **Nivel**: XP actual, XP de los últimos 7 días, promedio diario, estimación de días al siguiente nivel y habilidades destacadas.
- Historial completo de actividades, movimientos de XP y niveles alcanzados.

### Actualizaciones desde la app
- Más → **Actualizaciones**: consulta un manifiesto JSON, descarga el APK por HTTPS, verifica su SHA-256 y abre el instalador del sistema.
- Canal por defecto: `https://github.com/Karmas78/RpgLife/releases/latest/download/update.json` (URL editable en la propia pantalla).
- La instalación conserva todos los datos porque todos los APK se firman con la misma clave. La clave de firma (`keystore/rpglife-signing.jks`) se conserva localmente y **no se publica** en el repositorio.
- Android pide una vez el permiso «Instalar apps desconocidas» para RPG Life.
- `tools/publish_update.py` publica una nueva versión y su manifiesto en GitHub Releases.
- La v1.2 está publicada en `Karmas78/RpgLife`; las instalaciones v1.1+ pueden actualizar desde Más → Actualizaciones sin cable.

### Publicar una actualización

1. Subir `versionCode` y `versionName` en `app/build.gradle.kts`.
2. Compilar: `./gradlew :app:assembleDebug` (o `:app:assembleRelease`).
3. Copiar el APK a la raíz como `RPG-Life-vX.Y.apk` y publicar:

```bash
GITHUB_TOKEN=... python3 tools/publish_update.py \
  --apk RPG-Life-vX.Y.apk --version-code N --version-name X.Y --notes "Novedades"
```

El script crea/usa `Karmas78/RpgLife` en GitHub Releases, sube el APK y `update.json`.
La app instalada (versión 1.1 o posterior) mostrará la actualización al abrir Más → Actualizaciones.
Nota: la primera vez hay que instalar la v1.1 manualmente (o con `adb install -r`); las versiones
anteriores a la 1.1 no tenían actualizador integrado.

## Respaldos, notificaciones y privacidad
- Exportación e importación JSON versionado (`format: rpg-life-backup`, `version: 1`) mediante selector de archivos del sistema.
- Validación del archivo antes de modificar datos y confirmación explícita antes de sobrescribir.
- Copia de seguridad automática previa a la importación en `files/backups/rpg-life-preimport-*.json`.
- Recordatorio diario opcional y discreto (WorkManager + notificación silenciosa de baja prioridad).
- Todo local y offline; sin publicidad ni analítica.

## Arquitectura

```
app/src/main/java/com/karmas/rpglife/
├── data/          Room: entidades, DAO, base de datos, semillas y repositorio
├── domain/        Motores puros: ExperienceManager, SkillManager, RewardEngine, QuestLogic, StatsCalculator
├── managers/      (lógica de negocio repartida entre domain + repositorio)
├── ui/
│   ├── theme/     Paleta y tipografía retro
│   ├── components/ Paneles, botones, barras, diálogos, sprites
│   ├── screens/   Pantallas Compose
│   └── GameViewModel.kt
├── notify/        NotificationHelper, ReminderWorker, ReminderScheduler, TimerNotificationHelper/TimerActionReceiver
├── update/        UpdateManager: manifiesto, descarga HTTPS, SHA-256, instalador
├── widget/        Widget de pantalla de inicio (nivel, minutos de hoy, acceso a registrar)
├── settings/      DataStore para preferencias
├── MainActivity.kt
└── RpgLifeApp.kt
```

Detalle en `docs/ARQUITECTURA.md`.

## Base de datos Room (17 tablas)

`characters`, `skills`, `skill_progress`, `activities`, `activity_logs`, `quests`, `quest_progress`,
`inventory_items`, `achievements`, `achievement_progress`, `books`, `audiobooks`, `games`, `courses`,
`xp_transactions`, `level_history`, `active_timer`.

Las operaciones de registro de actividad, recompensas, misiones, XP, habilidades y logros se ejecutan
dentro de transacciones Room (`withTransaction`) para mantener consistencia.

## Compilar

Requisitos: JDK 17+, Android SDK 34 (`platforms/android-34`, `build-tools/34.0.0`).

```bash
# 1. Abrir RpgLife/ en Android Studio (recomendado), o usar Gradle:
cd RpgLife
./gradlew :app:assembleDebug
```

En este equipo, si `/home/Karmas/.android` es de solo lectura, usar:

```bash
ANDROID_USER_HOME=/ruta/a/un/directorio/escribible ./gradlew :app:assembleDebug
```

APK resultante: `app/build/outputs/apk/debug/app-debug.apk`.

Instalar en un dispositivo/emulador conectado:

```bash
adb install -r RPG-Life-v1.5.apk
```

## Pruebas unitarias

```bash
./gradlew :app:testDebugUnitTest
```

Cubren: fórmula de XP, subida de niveles, conservación de excedentes, nivel máximo, XP de habilidades,
cálculo de recompensas, recorte por límite diario, claves diarias/semanales ISO, coincidencia de misiones,
rachas de días y estadísticas por día, semana, categoría, día de la semana y franja horaria.

## Publicar una actualización

1. Subir `versionCode` y `versionName` en `app/build.gradle.kts`.
2. Compilar: `./gradlew :app:assembleDebug` (o `:app:assembleRelease`).
3. Copiar el APK a la raíz como `RPG-Life-vX.Y.apk` y publicar:

```bash
GITHUB_TOKEN=... python3 tools/publish_update.py \
  --apk RPG-Life-vX.Y.apk --version-code N --version-name X.Y --notes "Novedades"
```

El script crea/usa `Karmas78/RpgLife` en GitHub Releases, sube el APK y `update.json`.
La app instalada (versión 1.1 o posterior) mostrará la actualización al abrir Más → Actualizaciones.
Nota: la primera vez hay que instalar la v1.1 manualmente (o con `adb install -r`); las versiones
anteriores a la 1.1 no tenían actualizador integrado.

## Respaldos

- **Exportar**: Más → Configuración → Exportar respaldo. Se guarda un JSON versionado.
- **Importar**: Más → Configuración → Importar respaldo. Se valida el archivo, se muestra un resumen,
  se pide confirmación, se crea una copia previa automática y recién entonces se reemplazan los datos.
- Los respaldos contienen personaje, habilidades, actividades, registros, misiones, inventario, logros,
  biblioteca, movimientos de XP, historial de niveles y temporizador activo.

## Recursos gráficos y créditos

- **Personajes y retratos (4 clases):** arte original de Charles Gabriel, compilado por Jorhlok en
  [Mostly 16x18 Characters and 48x48 Portraits Repack](https://opengameart.org/content/mostly-16x18-characters-and-48x48-portraits-repack),
  bajo licencia [CC-BY 3.0](https://creativecommons.org/licenses/by/3.0/).
  Atribución: *Art by Charles Gabriel. Commissioned by OpenGameArt.org (http://opengameart.org)*.
  Se usan el fotograma "de pie" (24x24) y los retratos 48x48, recortados y escalados con vecino más cercano
  por `tools/extract_characters.py`. Hojas fuente y créditos en `tools/assets/`.
- **Iconos de la interfaz (pestañas, habilidades, logros, objetos, categorías):** **RPG Icon Mega-Pack** de DesignClarity,
  bajo licencia **CC0 1.0 Universal** (dominio público; atribución no obligatoria, incluida por cortesía).
  [Repositorio](https://github.com/designclarity/rpg-icon-mega-pack). Se seleccionaron 30 iconos de `png32/` y se
  escalaron con vecino más cercano a 128×128 mediante `python3 tools/install_icons.py`; las fuentes y la licencia
  están en `tools/assets/icons-megapack/`.
- **Sprites de profesiones/renacimiento:** variantes de Charles Gabriel (CC-BY 3.0) seleccionadas de la misma hoja y extraídas con `tools/extract_job_sprites.py`.
- **Fondo de escena, icono de la app, capas de evolución, aldeas y sonidos:** recursos originales de RPG Life,
  generados de forma reproducible con `python3 tools/generate_art.py` (fondo e icono), `python3 tools/generate_extras.py` (evolución y sonidos) y `python3 tools/generate_village.py` (aldeas).
- **Tipografías:** Press Start 2P y VT323 desde Google Fonts.

Créditos completos en `tools/assets/CREDITS.md` y `tools/assets/icons-megapack/CREDITS.md`. Los créditos también
aparecen dentro de la app (Más → Configuración → Créditos gráficos).

## Fases de desarrollo

1. Fundación: Gradle, Compose, Material 3, navegación inferior de 5 secciones, Room y estética retro.
2. Personaje y experiencia: creación, clases, apariencia, ExperienceManager, historial.
3. Actividades: catálogo, personalizadas, registro manual, recompensas, temporizador persistente.
4. Habilidades y misiones: SkillManager, diarias/semanales/especiales/personalizadas/jefe.
5. Inventario y logros: objetos, equipar, desbloqueos automáticos.
6. Biblioteca, estadísticas e historial.
7. Respaldos JSON, validación, copia previa, recordatorios y privacidad.
8. Pruebas unitarias, compilación y APK.
9. Navegación por estado (corrección del botón Inicio), estadísticas exhaustivas de minutos y actualizador integrado con GitHub Releases.
10. v1.2: widget, accesos directos, notificación del temporizador, planes si-entonces, aldea, evolución, retos, diario, salud, respaldo automático, sonidos, racha flexible y corrección de registros.

No hay botones sin acción ni datos ficticios: cada pantalla opera sobre la base Room.
