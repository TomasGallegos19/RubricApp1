## Video extendido
https://drive.google.com/drive/folders/1o_Xb6LB6qqwbqIlgTGA5z_x-l7CV7r2h?usp=sharing

## APK
https://drive.google.com/drive/folders/1U5Eh-92fdy3DWrA2mjG76jKqDUMmjJwl?usp=sharing

# RubricApp

Aplicación móvil para Android hecha en Kotlin para gestionar y registrar evaluaciones de alumnos de forma rápida. La hicimos como proyecto universitario para practicar desarrollo móvil con Jetpack Compose, persistencia local y conexión a un backend real en la nube.

## ¿Qué hace la app?

- **Registro e inicio de sesión:** permite crear cuentas (Docente o Instructor), iniciar sesión y editar los datos del perfil.
- **Gestión de evaluaciones (CRUD):** se pueden crear evaluaciones con nombre del alumno, calificación (validada entre 1.0 y 7.0) y comentarios, además de listarlas, editarlas y eliminarlas.
- **Sincronización con la nube y respaldo local:** los datos se guardan en un backend desplegado en Render con PostgreSQL (Neon) y también se respaldan localmente con Room.
- **API externa:** incluye consumo de una API externa de referencia para feriados.

## Integrantes
- Tomás Gallegos
- Cristóbal Zurita

## Endpoints utilizados
- **Microservicio propio (Render):** `https://rubricapp-backend.onrender.com/api/v1/evaluaciones` (`GET`, `POST`, `PUT`, `DELETE`) y `/api/health`
- **API externa (Nager.Date):** `https://date.nager.at/api/v3/PublicHolidays/{anio}/CL` (feriados de Chile en español)

## APK firmado y llave (.jks)
- El ejecutable firmado (`app-release.apk`) se genera desde Android Studio con la llave `rubricapp-key.jks` en modo `release` (`isMinifyEnabled = false`).
<img width="917" height="470" alt="image" src="https://github.com/user-attachments/assets/f70f2ef1-4f61-417e-8872-95beaed82bab" />


1. Clona este repositorio:
   ```bash
   git clone [https://github.com/TomasGallegos19/RubricApp1.git]
