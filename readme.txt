ACADEMIA IMPULSO PYME — SISTEMA DE GESTION DE INSCRIPCIONES
===========================================================

Integrantes:
  - Cristóbal Gómez
  - Matías Franco

Descripción:
  Aplicación de escritorio JavaFX + JDBC (MySQL 8) para registrar
  participantes e inscripciones de cursos y talleres, controlar su avance
  de estado y calcular automáticamente el arancel a pagar.

Requisitos de ejecución:
  1. Ejecutar el script scripts/impulso_pyme_mysql.sql en MySQL 8 (puerto 3308,
     usuario root, clave vacía, según ConexionBD.java).
  2. Ejecutar la aplicación desde cl.duoc.impulsopyme.Launcher o con:
       mvn javafx:run

Reglas implementadas:
  - C1: Inscripción base + InscripcionCurso (módulos 1..12, Presencial/Online/Hibrido)
        e InscripcionTaller (nivel Basico/Intermedio/Avanzado, materiales Si/No).
  - C2/C3: Cálculo polimórfico de arancel y resumen de cobro mediante interfaz Facturable.
  - C4: Entidad Participante (RUT único, nombre completo, correo y teléfono de 9 dígitos).
  - C5: Código único e inmutable con formato INS-XXXX.
  - C6: Progresión estricta Pendiente -> Confirmada -> En curso -> Finalizada.
  - R2: Máximo 3 inscripciones por participante.
  - R3: Capacidad máxima activa (estado != Finalizada) de 15 Cursos y 10 Talleres.

ESTRUCTURA DEL PROYECTO
-----------------------
cl.duoc.impulsopyme
  Launcher, App              Inicio de la aplicación JavaFX.
  model/                     Entidades de dominio, herencia e interfaz Facturable.
  conexion/                  Configuración centralizada de conexión JDBC (MySQL).
  dao/                       Interfaces DAO, implementaciones JDBC y PersistenciaException.
  controller/                Controlador JavaFX de la ventana principal y validaciones de negocio.
resources/cl/duoc/impulsopyme/view
  main-view.fxml             Interfaz gráfica principal.
scripts/
  impulso_pyme_mysql.sql     Script de creación de base de datos MySQL 8.
