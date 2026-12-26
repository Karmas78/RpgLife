Perfecto. Con estas decisiones, RPG Life tendrá una identidad clara: un RPG clásico de 16 bits en el que el personaje evoluciona a medida que completas actividades en tu vida cotidiana.

Voy a dejar una especificación técnica y funcional definitiva, pensada para que un agente de programación pueda desarrollar el proyecto completo, no solamente generar una interfaz de demostración.

# RPG Life — Especificación definitiva

<box gap={2}>
  <AsyncImage query="16 bit pixel art fantasy RPG game main character standing in medieval fantasy village retro JRPG game screenshot pixel art" aspectRatio="16:9" width="100%"/>
  <grid columns={2} gap={2}>
    <grid-item>
      <text color="secondary" size="xs">PLATAFORMA</text>
      **Android nativo**
    </grid-item>
    <grid-item>
      <text color="secondary" size="xs">TECNOLOGÍA</text>
      **Kotlin + Jetpack Compose**
    </grid-item>
    <grid-item>
      <text color="secondary" size="xs">ESTILO</text>
      **RPG retro 16 bits**
    </grid-item>
    <grid-item>
      <text color="secondary" size="xs">PROGRESIÓN</text>
      **99 niveles**
    </grid-item>
  </grid>
</box>

## 1. Diseño del juego

La aplicación debe sentirse como un videojuego RPG tradicional.

El usuario controla un personaje que tiene:
- Una clase.
- Un nivel general.
- Experiencia acumulada.
- Atributos y habilidades.
- Equipamiento e inventario.
- Misiones activas.
- Logros desbloqueados.

El personaje no avanza por combatir monstruos, sino por completar actividades reales.

<AsyncImageGroup query={["16 bit pixel art RPG character status menu retro game interface","16 bit pixel art fantasy RPG inventory menu game interface","16 bit pixel art fantasy RPG quest journal interface","16 bit pixel art RPG skill tree menu interface"]} aspectRatio="5:4" layout="bento-four"/>

## 2. Sistema de niveles y experiencia

Esta es una de las partes que debe quedar especialmente bien implementada.

**Regla invariable:**

\[
XP_{\text{siguiente nivel}}=Nivel_{\text{actual}}\times100
\]

| Nivel | XP para avanzar |
|---:|---:|
| 1 | 100 |
| 2 | 200 |
| 3 | 300 |
| 4 | 400 |
| 5 | 500 |
| 10 | 1.000 |
| 20 | 2.000 |
| 50 | 5.000 |
| 99 | Nivel máximo |

La experiencia de cada nivel se acumula por etapas: al subir de nivel, el excedente de XP se conserva para el siguiente nivel.

- Nivel máximo: 99.
- No perder XP por descansar.
- No perder niveles por dejar de realizar actividades.
- Bonificaciones adicionales sin alterar la progresión base.
- Historial de experiencia y niveles.

## 3. Clases de personaje

<grid columns={2} gap={3}>
  <grid-item>
    <AsyncImage query="16 bit pixel art fantasy RPG warrior character full body sprite" aspectRatio="5:4"/>
    **Guerrero**

    <text color="secondary" size="xs">Vitalidad y disciplina.</text>
  </grid-item>
  <grid-item>
    <AsyncImage query="16 bit pixel art fantasy RPG mage wizard character sprite" aspectRatio="5:4"/>
    **Mago**

    <text color="secondary" size="xs">Intelecto y aprendizaje.</text>
  </grid-item>
  <grid-item>
    <AsyncImage query="16 bit pixel art fantasy RPG rogue adventurer character sprite" aspectRatio="5:4"/>
    **Pícaro**

    <text color="secondary" size="xs">Concentración y exploración.</text>
  </grid-item>
  <grid-item>
    <AsyncImage query="16 bit pixel art fantasy RPG priest healer character sprite" aspectRatio="5:4"/>
    **Sacerdote**

    <text color="secondary" size="xs">Sabiduría y equilibrio.</text>
  </grid-item>
</grid>

Las clases serán inicialmente una elección estética y de especialización, sin bloquear actividades ni impedir desarrollar otras habilidades.

## 4. Habilidades independientes

Cada actividad desarrollará una habilidad.

| Habilidad | Actividades |
|---|---|
| Vitalidad | Bicicleta, caminatas, ejercicios |
| Intelecto | Estudio, programación, inglés |
| Sabiduría | Libros y audiolibros |
| Disciplina | Tareas y objetivos |
| Creatividad | Dibujar, escribir, crear |
| Exploración | Salidas y experiencias nuevas |
| Concentración | Lectura, películas y juegos sin distracciones |

Cada habilidad tendrá:
- Nivel propio.
- Barra de experiencia.
- Historial.
- Bonificaciones visuales.
- Hitos de progresión.

## 5. Inventario y recompensas

<AsyncImage query="retro 16 bit pixel art RPG inventory equipment menu potions books swords armor game interface" aspectRatio="16:9" width="100%"/>

Implementar:
- Equipamiento.
- Objetos coleccionables.
- Libros.
- Reliquias.
- Medallas.
- Títulos.
- Objetos cosméticos.

Las recompensas se desbloquearán por misiones, logros y niveles.

El inventario será principalmente coleccionable y visual. No se necesitan microtransacciones ni compras.

## 6. Sistema de misiones

<AsyncImage query="16 bit pixel art RPG quest log interface medieval fantasy daily missions retro game" aspectRatio="16:9" width="100%"/>

Tres modalidades:

- Diarias: actividades pequeñas.
- Semanales: objetivos acumulativos.
- Especiales: completar libros, cursos, videojuegos o proyectos.

El usuario podrá crear misiones propias, definir condiciones y asignar recompensas.

## 7. Actividades y registro

El catálogo debe ser completamente personalizable.

Ejemplos:

| Actividad | Modalidad |
|---|---|
| Bicicleta | Tiempo |
| Caminar | Tiempo |
| Ejercicio | Tiempo o rutina |
| Leer | Tiempo o capítulos |
| Audiolibro | Tiempo o libro terminado |
| Inglés | Tiempo o lección |
| Película | Completar |
| Videojuego | Tiempo o completar |
| Cocinar | Completar |
| Aprender programación | Tiempo o proyecto |

Cada actividad tendrá una recompensa configurable, categoría y habilidad asociada.

---

# 8. Prompt maestro de desarrollo

Este es el documento que entregaría al agente de programación. Incluye arquitectura, comportamiento, base de datos, interfaz y criterios de aceptación.

<WritingBlock id="62842" variant="document"># RPG LIFE — DOCUMENTO MAESTRO DE DESARROLLO

## OBJETIVO

Desarrollar una aplicación Android nativa llamada RPG Life.

La aplicación debe transformar las actividades cotidianas del usuario en una experiencia RPG clásica de 16 bits.

El usuario tendrá un personaje que subirá de nivel, desarrollará habilidades, completará misiones, conseguirá logros y coleccionará objetos a medida que realiza actividades en su vida real.

El proyecto debe ser una aplicación completamente funcional, no una demostración ni una maqueta.

---

# 1. STACK TECNOLÓGICO

Utilizar:

- Kotlin.
- Android Studio.
- Jetpack Compose.
- Material 3.
- Room Database.
- DataStore.
- MVVM.
- Kotlin Coroutines y Flow.
- Navigation Compose.
- WorkManager cuando sea necesario.

Requisitos:

- Android nativo.
- Funcionamiento offline.
- Sin registro de usuario.
- Sin dependencia de servidores externos.
- Persistencia local.
- Compatible con diferentes tamaños de pantalla.
- Código modular y mantenible.
- Posibilidad de generar APK instalable.
- Exportación e importación de respaldos.

Utilizar versiones estables y compatibles de las dependencias al comenzar el proyecto.

# 2. IDENTIDAD VISUAL

Diseñar toda la aplicación con estética RPG retro de 16 bits.

Referencias visuales:

- JRPG clásicos.
- Videojuegos RPG de Super Nintendo.
- Interfaces de inventario de videojuegos clásicos.
- Pixel art de fantasía medieval.

Características:

- Fondos oscuros.
- Marcos decorativos pixelados.
- Tipografía legible de estilo retro.
- Iconografía pixel art.
- Barras de experiencia.
- Ventanas de diálogo.
- Animaciones cortas.
- Efectos visuales al subir de nivel.

No utilizar emojis como sustitutos permanentes de los gráficos del videojuego.

Crear o incorporar recursos gráficos originales para:
- Personajes.
- Clases.
- Objetos.
- Equipamiento.
- Habilidades.
- Insignias.
- Fondos.
- Iconos.

Los recursos gráficos deben tener un estilo coherente.

El diseño debe priorizar legibilidad y facilidad de uso.

# 3. SISTEMA DE PERSONAJE

Crear una entidad Character.

Propiedades:

- ID.
- Nombre.
- Clase.
- Nivel.
- XP actual del nivel.
- XP total acumulada.
- Fecha de creación.
- Apariencia.
- Título equipado.

El usuario podrá:

- Crear su personaje.
- Elegir un nombre.
- Elegir una clase.
- Seleccionar una apariencia disponible.
- Consultar su ficha.
- Cambiar elementos cosméticos desbloqueados.

Clases iniciales:

1. Guerrero.
2. Mago.
3. Pícaro.
4. Sacerdote.

Las clases no deben impedir realizar actividades de otras especialidades.

# 4. MOTOR DE EXPERIENCIA

Implementar un servicio independiente denominado ExperienceManager.

Regla:

XP necesaria para avanzar = nivel actual × 100.

El requisito es acumulativo por nivel, pero el progreso visible corresponde al nivel actual.

Ejemplo:

Nivel 1: 100 XP.
Nivel 2: 200 XP.
Nivel 3: 300 XP.
Nivel 4: 400 XP.

Cuando el personaje obtiene experiencia:

1. Registrar la experiencia.
2. Actualizar la experiencia total.
3. Actualizar el progreso del nivel.
4. Verificar si alcanza el siguiente nivel.
5. Subir automáticamente de nivel cuando corresponda.
6. Conservar cualquier excedente de experiencia.
7. Registrar cada subida de nivel.
8. Mostrar una animación de celebración.

Nivel máximo: 99.

Al llegar al nivel 99, continuar registrando XP total, pero no permitir subir de nivel.

IMPORTANTE:

La fórmula de progresión debe estar centralizada en ExperienceManager.

No modificar la fórmula desde otras partes del código.

Las recompensas adicionales nunca deben modificar los requisitos base.

Incluir pruebas unitarias para todos los casos de progresión.

# 5. SISTEMA DE HABILIDADES

Crear una entidad Skill.

Habilidades iniciales:

- Vitalidad.
- Intelecto.
- Sabiduría.
- Disciplina.
- Creatividad.
- Exploración.
- Concentración.

Cada habilidad tendrá:

- ID.
- Nombre.
- Descripción.
- Nivel.
- XP.
- XP necesaria para el siguiente nivel.
- Icono.
- Categoría.

Las actividades podrán desarrollar una o varias habilidades.

Crear SkillManager para centralizar su progresión.

La experiencia de las habilidades será independiente de la experiencia general.

# 6. SISTEMA DE ACTIVIDADES

Crear un catálogo de actividades.

Categorías:

- Actividad física.
- Aprendizaje.
- Lectura.
- Audiolibros.
- Entretenimiento.
- Creatividad.
- Desarrollo personal.
- Descanso.

Cada actividad tendrá:

- ID.
- Nombre.
- Descripción.
- Categoría.
- XP base.
- Habilidad relacionada.
- Modalidad de registro.
- Duración mínima opcional.
- Límite de recompensa configurable.
- Estado activo o inactivo.

Modalidades:

- Por tiempo.
- Por cantidad.
- Por páginas.
- Por capítulos.
- Por objetivo completado.

Permitir crear actividades personalizadas.

Incluir temporizador opcional.

El temporizador debe continuar correctamente ante cambios de pantalla y cierre de la aplicación. Calcular el tiempo usando marcas temporales, no depender exclusivamente de un contador en memoria.

El usuario también podrá registrar manualmente actividades realizadas sin tener la aplicación abierta.

# 7. REGLAS DE RECOMPENSAS

Cada actividad otorgará XP general y podrá otorgar XP a una habilidad.

Implementar recompensas independientes para:

- Completar una actividad.
- Alcanzar una duración determinada.
- Completar una misión.
- Terminar un libro.
- Terminar un curso.
- Completar un videojuego.
- Desbloquear un logro.

Evitar recompensar repetidamente una misma actividad de finalización única.

Implementar límites configurables para evitar registros duplicados o recompensas accidentales.

El sistema debe ser transparente: mostrar siempre cómo se calculó la recompensa.

No quitar XP por inactividad, descanso o días sin completar actividades.

# 8. MISIONES

Crear entidades Quest y QuestProgress.

Tipos:

- Diarias.
- Semanales.
- Especiales.
- Personalizadas.

Cada misión tendrá:

- Nombre.
- Descripción.
- Categoría.
- Tipo.
- Condiciones.
- Recompensa XP.
- Recompensa opcional.
- Fecha de inicio.
- Fecha de vencimiento.
- Estado.

Estados:

- Pendiente.
- En progreso.
- Completada.
- Archivada.

Permitir crear misiones propias.

Las misiones diarias y semanales deben renovarse utilizando la fecha local del dispositivo y evitar duplicaciones al cambiar de día.

No borrar el historial de misiones anteriores.

# 9. JEFES Y OBJETIVOS ESPECIALES

Implementar un sistema opcional de desafíos semanales denominado Jefes.

Ejemplos:

- Completar un libro.
- Finalizar un curso.
- Completar un proyecto.
- Cumplir un objetivo semanal de bicicleta.
- Terminar un videojuego.

El jefe será una representación visual del desafío.

Al completar el objetivo se desbloquearán recompensas especiales.

No utilizar penalizaciones por no completar los desafíos.

# 10. INVENTARIO

Crear InventoryManager.

Tipos de objetos:

- Equipamiento.
- Cosméticos.
- Coleccionables.
- Libros.
- Reliquias.
- Medallas.
- Títulos.

Cada objeto tendrá:

- ID.
- Nombre.
- Descripción.
- Tipo.
- Rareza.
- Imagen.
- Condición de desbloqueo.
- Estado de desbloqueo.
- Estado de equipado.

Crear una interfaz de inventario con cuadrícula de objetos.

Permitir equipar elementos cosméticos y títulos.

No implementar compras con dinero real.

# 11. LOGROS

Crear AchievementManager.

Ejemplos de logros:

PRIMEROS PASOS:
Completar la primera actividad.

LECTOR:
Terminar el primer libro.

EXPLORADOR:
Completar cinco actividades de exploración.

CICLISTA:
Completar diez sesiones de bicicleta.

APRENDIZ:
Completar diez sesiones de estudio.

DISCIPLINADO:
Completar una serie de misiones durante siete días.

COLECCIONISTA:
Desbloquear diez objetos.

VETERANO:
Alcanzar nivel 10.

Los logros deben tener condiciones verificables y desbloquearse automáticamente.

# 12. REGISTRO DE LIBROS Y PROYECTOS

Crear módulos especializados para:

LIBROS:
- Nombre.
- Autor.
- Fecha de inicio.
- Fecha de finalización.
- Número de páginas.
- Páginas leídas.
- Estado.
- Notas.

AUDIOLIBROS:
- Nombre.
- Duración total.
- Tiempo escuchado.
- Estado.
- Fecha de finalización.

VIDEOJUEGOS:
- Nombre.
- Plataforma.
- Fecha de inicio.
- Fecha de finalización.
- Estado.
- Notas.

CURSOS Y PROYECTOS:
- Nombre.
- Descripción.
- Progreso.
- Fecha de inicio.
- Estado.

Permitir vincular estos registros con actividades y misiones.

# 13. HISTORIAL Y ESTADÍSTICAS

Crear una pantalla de estadísticas.

Mostrar:

- XP diaria.
- XP semanal.
- XP mensual.
- Niveles alcanzados.
- Actividades completadas.
- Tiempo dedicado por categoría.
- Habilidades más desarrolladas.
- Misiones completadas.
- Logros desbloqueados.

Crear gráficos y calendario de actividad.

Permitir consultar cualquier registro anterior.

# 14. PANTALLAS PRINCIPALES

Implementar navegación inferior con cinco secciones:

1. Inicio.
2. Misiones.
3. Actividades.
4. Personaje.
5. Más.

En la sección Más incluir:

- Habilidades.
- Inventario.
- Logros.
- Historial.
- Estadísticas.
- Biblioteca.
- Configuración.

PANTALLA DE INICIO:

Mostrar:
- Personaje pixel art.
- Nombre y clase.
- Nivel.
- Barra de experiencia.
- XP actual.
- Resumen de habilidades.
- Misiones del día.
- Últimas actividades.
- Acceso rápido para registrar una actividad.

PANTALLA DE ACTIVIDADES:

Mostrar categorías y catálogo.

Permitir iniciar temporizador o registrar actividad manualmente.

PANTALLA DE MISIONES:

Mostrar progreso y recompensas.

PANTALLA DE PERSONAJE:

Mostrar sprite, equipamiento, estadísticas, clase y título.

# 15. NOTIFICACIONES

Permitir recordatorios configurables.

Las notificaciones deben ser discretas.

No generar notificaciones insistentes ni utilizar mecanismos que provoquen ansiedad.

No incentivar abrir la aplicación repetidamente.

# 16. PERSISTENCIA Y BASE DE DATOS

Utilizar Room.

Crear como mínimo las siguientes tablas:

- CharacterEntity.
- ActivityEntity.
- ActivityLogEntity.
- SkillEntity.
- SkillProgressEntity.
- QuestEntity.
- QuestProgressEntity.
- InventoryItemEntity.
- AchievementEntity.
- AchievementProgressEntity.
- BookEntity.
- AudiobookEntity.
- GameEntity.
- CourseEntity.
- ExperienceTransactionEntity.
- LevelHistoryEntity.

Establecer claves primarias y relaciones correctamente.

Implementar migraciones de base de datos.

Las transacciones de experiencia y registro de actividades deben ejecutarse de manera atómica para evitar inconsistencias.

# 17. ARQUITECTURA DEL PROYECTO

Organizar el proyecto por módulos o paquetes:

- data.
- database.
- domain.
- repositories.
- managers.
- ui.
- navigation.
- models.
- components.
- resources.
- utils.

Separar la lógica de negocio de la interfaz.

Crear repositorios para acceder a Room.

Utilizar ViewModels para gestionar el estado de cada pantalla.

No colocar toda la aplicación dentro de MainActivity.

# 18. RESPALDOS

Implementar:

- Exportación de progreso.
- Importación de progreso.
- Formato JSON versionado.
- Validación del archivo.
- Confirmación antes de sobrescribir datos.
- Copia de seguridad previa a la importación.

# 19. PRIVACIDAD Y USO

La aplicación debe funcionar offline y almacenar los datos localmente.

No recopilar información personal innecesaria.

No incluir publicidad, analítica invasiva ni seguimiento de actividad externa.

La aplicación no debe depender de servicios en la nube.

# 20. PRUEBAS

Crear pruebas unitarias para:

- Cálculo de XP.
- Subida de niveles.
- Conservación de excedentes.
- Nivel máximo.
- XP de habilidades.
- Recompensas.
- Misiones.
- Renovación diaria y semanal.
- Desbloqueo de logros.
- Prevención de registros duplicados.

Crear pruebas de persistencia para verificar que los datos sobreviven al cierre y reinicio de la aplicación.

Verificar funcionamiento offline.

# 21. ENTREGABLES

Entregar:

1. Proyecto Android Studio completo.
2. Código fuente Kotlin.
3. Base de datos Room.
4. Recursos gráficos.
5. Pruebas unitarias.
6. APK instalable.
7. Instrucciones de compilación.
8. Documentación de arquitectura.
9. Instrucciones de respaldo y restauración.

# 22. METODOLOGÍA DE DESARROLLO

Desarrollar por etapas.

ETAPA 1:
Crear proyecto, arquitectura, navegación y diseño visual.

ETAPA 2:
Implementar personaje, clases y sistema de experiencia.

ETAPA 3:
Implementar actividades, temporizador y registro.

ETAPA 4:
Implementar habilidades y misiones.

ETAPA 5:
Implementar inventario y logros.

ETAPA 6:
Implementar biblioteca, estadísticas e historial.

ETAPA 7:
Implementar respaldos y configuraciones.

ETAPA 8:
Pruebas, correcciones y generación del APK.

Al finalizar cada etapa:
- Compilar el proyecto.
- Corregir errores.
- Ejecutar pruebas.
- Verificar persistencia.
- Documentar lo implementado.

No dejar funcionalidades simuladas o botones sin acción.

No reemplazar funcionalidades pendientes con datos ficticios.

Si una característica todavía no está implementada, indicarlo claramente.

## CRITERIO FINAL DE ACEPTACIÓN

RPG Life estará terminado cuando el usuario pueda instalar la aplicación, crear su personaje, elegir una clase, registrar actividades reales, recibir XP, subir de nivel, desarrollar habilidades, completar misiones, desbloquear logros y conservar todo su progreso sin conexión a Internet.

La prioridad es construir un RPG personal funcional, visualmente atractivo, estable y fácil de utilizar.</WritingBlock>

---

# 9. Orden recomendado para construirlo

No recomiendo pedirle a una IA que genere todo el proyecto en una única respuesta. Es preferible que trabaje por etapas, compile y compruebe cada módulo.

<list connector="solid" marker="number" gap={2}>
  <list-item>
    **Fundación del proyecto**

    Android Studio, Kotlin, navegación, Room y diseño retro.
    <badge color="success">Primera prioridad</badge>
  </list-item>
  <list-item>
    **Personaje y experiencia**

    Creación del personaje, clases, niveles y cálculo de XP.
  </list-item>
  <list-item>
    **Actividades y habilidades**

    Registro manual, temporizador, categorías y progresión de habilidades.
  </list-item>
  <list-item>
    **Misiones y recompensas**

    Misiones diarias, semanales, especiales y logros.
  </list-item>
  <list-item>
    **Inventario y colecciones**

    Objetos, equipamiento, títulos y recompensas visuales.
  </list-item>
  <list-item>
    **Estadísticas y publicación**

    Historial, gráficos, respaldos, pruebas y APK.
  </list-item>
</list>

## 10. Una característica que considero fundamental

Quiero destacar algo: **el modo concentración**.

<AsyncImage query="retro pixel art 16 bit fantasy RPG forest peaceful campfire cozy pixel art scene" aspectRatio="16:9" width="100%"/>

La aplicación debería permitir iniciar una actividad, por ejemplo, leer durante 30 minutos.

1. Seleccionas la actividad.
2. Inicias el temporizador.
3. Apartas el teléfono.
4. Realizas la actividad en el mundo real.
5. Regresas y registras el resultado.
6. Recibes tu experiencia.

La aplicación debería tener una interfaz mínima durante este proceso, sin obligarte a mirar la pantalla.

---

**Mi recomendación técnica:** desarrolla el proyecto con Android Studio, Kotlin y Jetpack Compose, utilizando Claude Code u OpenCode como agente de programación. Pídele que implemente una etapa a la vez y que no avance si el proyecto no compila.

El resultado que buscamos no es un contador de hábitos con apariencia de videojuego: es un RPG en el que tu personaje representa tu propio progreso y donde cada libro terminado, paseo en bicicleta, aprendizaje o proyecto completado se convierte en una aventura.

---

If you want, I can:

- Especificar modo concentración
- Describir interfaz principal
- Detallar flujo de creación de personaje