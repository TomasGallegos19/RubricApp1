# RubricApp

Aplicación móvil para Android hecha en Kotlin para gestionar y registrar evaluaciones de alumnos de forma rápida. La hicimos como proyecto universitario para practicar desarrollo móvil con Jetpack Compose, persistencia local y conexión a un backend real en la nube.

## ¿Qué hace la app?

- **Registro e inicio de sesión:** permite crear cuentas (Docente o Instructor), iniciar sesión y editar los datos del perfil.
- **Gestión de evaluaciones (CRUD):** se pueden crear evaluaciones con nombre del alumno, calificación (validada entre 1.0 y 7.0) y comentarios, además de listarlas, editarlas y eliminarlas.
- **Sincronización con la nube y respaldo local:** los datos se guardan en un backend desplegado en Render con PostgreSQL (Neon) y también se respaldan localmente con Room.
- **API externa:** incluye consumo de una API externa de referencia para feriados.

## Cómo probarlo

1. Clona este repositorio:
   ```bash
   git clone [https://github.com/TomasGallegos19/RubricApp1.git](https://github.com/TomasGallegos19/RubricApp1.git)
