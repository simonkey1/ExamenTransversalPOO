ACADEMIA IMPULSO PYME — SISTEMA DE GESTION DE INSCRIPCIONES
===========================================================

Integrantes:
  - Cristóbal Gómez
  - Matías Franco

Descripción:
  Aplicación de escritorio JavaFX + JDBC (MySQL 8) para registrar
  participantes e inscripciones de cursos y talleres, controlar su avance
  de estado y calcular automáticamente el arancel a pagar.

Ejecución:
  Clase cl.duoc.impulsopyme.Launcher (o mvn javafx:run).

ESTRUCTURA DEL PROYECTO
-----------------------
cl.duoc.impulsopyme
  Launcher, App              Inicio de la aplicación JavaFX.
  model/                     Entidades de dominio, herencia e interfaz Facturable.
  conexion/                  Configuración centralizada de conexión JDBC (MySQL).
  dao/                       Interfaces DAO, implementaciones JDBC y PersistenciaException.
  service/                   Reglas de negocio (unicidad, límites R2/R3, estados).
  controller/                Controlador JavaFX de la ventana principal.
resources/cl/duoc/impulsopyme/view
  main-view.fxml             Interfaz gráfica principal.
scripts/
  impulso_pyme_mysql.sql     Script de creación de base de datos MySQL 8.
