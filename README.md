# Liga Austral E-Sports

Aplicación de escritorio para gestionar la inscripción de competidores en los torneos de **Liga Austral E-Sports**, una liga ficticia de videojuegos del sur de Chile. Permite registrar jugadores y equipos, asociarlos a la organización que representan, seguir su estado en el torneo y calcular su costo de inscripción.

Proyecto de la Evaluación Final Transversal de **DSY1102 Programación Orientada a Objetos** (Duoc UC).

## Integrantes

| Nombre | GitHub |
| --- | --- |
| Carlos Muñoz | [@CarlosMun0z](https://github.com/CarlosMun0z) |
| Camilo Valenzuela | [@Haldra1](https://github.com/Haldra1) |

## Estado del proyecto

- [x] Ficha de propuesta
- [ ] Caso aprobado por el docente
- [ ] Variante sorteada: Regla R___ | Interfaz I___
- [ ] Modelo
- [ ] Base de datos y acceso a datos
- [ ] Vistas y controladores
- [ ] Pruebas y defensa

## Caso de negocio

| Concepto | Definición |
| --- | --- |
| Elemento principal | Competidor, de tipo **Jugador** o **Equipo** |
| Entidad relacionada | Organización (club o academia); una organización tiene varios competidores |
| Identificador | Código `JUG-0000` (jugador) o `EQP-0000` (equipo), único y no editable |
| Estados | Inscrito → Confirmado → En competencia → Finalizado |
| Valor calculado | Costo de inscripción, con una regla distinta para cada tipo |

## Tecnologías

- Java 21 (JDK 21)
- JavaFX 21 (FXML y CSS)
- MySQL 8 (Laragon) con JDBC (`mysql-connector-j`)
- Maven

## Estructura del proyecto

Organizada según el patrón Modelo-Vista-Controlador, con acceso a datos mediante el patrón DAO:

```
src/main/java/cl/duoc/ligaaustral/
├── model/         Clases del negocio (Competidor, Jugador, Equipo, Organizacion)
├── dao/           Interfaces DAO, implementaciones MySQL y excepción de persistencia
├── conexion/      Datos de conexión a la base de datos
├── controller/    Controladores de las vistas
├── App.java       Carga la ventana principal
└── Launcher.java  Punto de entrada
src/main/resources/cl/duoc/ligaaustral/view/
├── *.fxml         Vistas
└── styles.css     Hoja de estilos de la aplicación
scripts/           Script SQL de creación de la base de datos
```

## Cómo ejecutar

1. Inicia MySQL en Laragon.
2. Ejecuta completo el script de `scripts/` en HeidiSQL. Crea la base de datos con datos de ejemplo ficticios.
3. Revisa usuario y clave en `conexion/ConexionBD.java` (por defecto `root`, sin clave).
4. Abre el proyecto en IntelliJ IDEA como proyecto Maven, recarga Maven y verifica que el SDK sea JDK 21.
5. Ejecuta la clase `Launcher`.

## Trabajo colaborativo

- Cada integrante trabaja en su propia rama y la integra a `main` con un pull request.
- Los commits describen el cambio en una línea, por ejemplo: `Agrega validación del código de competidor`.
