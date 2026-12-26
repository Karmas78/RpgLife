# Arquitectura de RPG Life

## Capas

- **domain/**: lógica pura, sin Android.
  - `ExperienceManager.apply(level, currentXp, totalXp, gained)`: única fuente de la regla de niveles. Devuelve nivel, XP actual, XP total y lista de niveles ganados. Máximo 99.
  - `SkillManager`: misma progresión, independiente para cada habilidad.
  - `RewardEngine`: calcula XP de actividad (base + unidades × XP/unidad), aplica límite diario y XP de habilidad (mitad del XP otorgado, mínimo 1). Genera el texto de desglose que ve el usuario.
  - `QuestLogic`: claves de periodo local (`daily-YYYY-MM-DD`, `weekly-YYYY-Www` ISO, `once`), coincidencias por actividad/categoría/habilidad, objetivo (minutos o sesiones) y racha de días.
- `JobSystem`: profesiones por rama, umbrales de nivel (10/30/70; renacido 10/50), sprites por etapa y reglas de renacimiento (nivel 99).
- `StatsCalculator`: instantánea pura de estadísticas (minutos, sesiones, XP, promedios, récords) agrupada por día, semana ISO, mes, categoría, actividad, día de la semana y franja horaria; acepta días de descanso para la racha flexible.
- `ExperienceManager.fromTotalXp` / `SkillManager.fromTotalXp`: reconstruyen nivel y XP desde la XP total al corregir/eliminar registros.
- **data/**: entidades Room y acceso a datos.
  - `GameRepository` coordina transacciones atómicas: registrar actividad → insertar log → XP personaje → XP habilidad → avanzar misiones → evaluar logros y desbloquear objetos → completar misiones con recompensa.
  - `SeedData` siembra habilidades, actividades, misiones, inventario y logros la primera vez.
  - Respaldos JSON con `org.json`, exportación completa, validación, copia previa y reemplazo transaccional.
- **ui/**: ViewModel único (`GameViewModel`) con `StateFlow` para cada consulta Room; pantallas Compose sin lógica de negocio. Incluye `ShareCard` (tarjeta PNG semanal), `SoundHelper` (chiptune) y componentes de evolución/aldea. Navegación por estado (`tab`, `sub`, `timerActivityId`) con `BackHandler` y barra inferior de 5 secciones (Inicio, Misiones, Actividades, Personaje, Más): no depende de un back stack restaurado, por lo que el botón Inicio responde siempre.
- **widget/**: proveedor de widget y actualizador de datos en SharedPreferences.
- **update/**: `UpdateManager` consulta un manifiesto JSON (versión, URL, SHA-256, notas), descarga el APK por HTTPS con redirecciones, verifica la huella y lo entrega a Android mediante FileProvider + `ACTION_VIEW`. La app compara `versionCode` con el paquete instalado.
- **notify/**: recordatorio inteligente con WorkManager (solo si llevas 2+ días sin registrar) y notificación persistente del temporizador con acciones Pausar/Reanudar, Terminar y Cancelar vía BroadcastReceiver.
- **settings/**: DataStore Preferences para recordatorio, URL de actualizaciones, días de descanso, planes si-entonces, sonido y último respaldo automático.

## Persistencia y atomicidad

- Room versión 1, 17 tablas. Claves primarias en todas. `quest_progress` usa id compuesto lógico `questId:periodKey`.
- `GameRepository` usa `db.withTransaction` en: creación de personaje, registro de actividad, finalización de biblioteca, temporizador, misiones personalizadas, equipar objetos, importación/exportación de datos y semillas.
- El temporizador guarda `startedAt`, `accumulatedMs` y `running`; el tiempo transcurrido se recalcula con `System.currentTimeMillis` en cada observación, por lo que no depende de un contador en memoria.
- Las misiones diarias/semanales se generan por periodo local; el historial anterior no se borra. Las recompensas de misiones y elementos de biblioteca son de finalización única (`rewardGranted`/estado COMPLETED).

## Datos iniciales

- 7 habilidades.
- 17 actividades en 8 categorías.
- 4 misiones diarias, 3 semanales, 1 jefe semanal, 4 especiales.
- 17 objetos de inventario y 8 logros.

## Tema visual

- Colores oscuros con acentos dorados, púrpuras y cian.
- Paneles con doble borde pixelado y esquinas rectas.
- Tipografías Press Start 2P (títulos) y VT323 (cuerpo).
- Personajes y retratos: arte CC-BY 3.0 de Charles Gabriel (repack de Jorhlok, OpenGameArt), extraído con `tools/extract_characters.py` desde `tools/assets/`. Iconos, fondo e icono de app: originales generados con `tools/generate_art.py`. Escalado con vecino más cercano.

## Profesiones y renacimiento (v1.4)

- `CharacterEntity.rebirths` (migración Room 1→2) guarda el número de renacimientos; el nivel y el XP del nivel se reinician a 1/0 al renacer, pero `totalXp`, habilidades, inventario, logros, misiones, diario y estadísticas se conservan.
- `JobSystem.jobFor(characterClass, level, rebirths)` deriva la profesión actual; `jobPath` devuelve el camino del ciclo; `nextJob` indica el próximo cambio.
- Los avances de nivel y los cambios de profesión se comunican mediante `GameOutcome.jobChangedTo`.
- Los sprites por etapa se extraen de la hoja CC-BY con `tools/extract_job_sprites.py`.

## Extensiones futuras

- Migraciones Room explícitas al incrementar la versión de base de datos.
- Sincronización opcional (no requerida por el diseño offline).
- Más objetos y actividades iniciales sin tocar la lógica central.
