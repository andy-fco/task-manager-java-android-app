# Task Manager – Aplicación Android

Task Manager es una aplicación Android desarrollada con **Java** en **Android Studio**, diseñada para ayudar a los usuarios a gestionar sus tareas de manera eficiente. Los usuarios pueden registrarse, iniciar sesión, crear, ver, editar y eliminar tareas, asignar prioridades y marcarlas como completadas.

La app utiliza **Firebase** para la autenticación y el almacenamiento de tareas, proporcionando una solución de base de datos en tiempo real y no relacional.

Este proyecto es un **proyecto académico completamente funcional**.

---

## Tipo de Aplicación

- Aplicación móvil Android
- Desarrollada en Java con Android Studio
- Firebase para autenticación y almacenamiento de tareas
- SDK mínimo: 24
- SDK objetivo: 34
- Interfaz responsiva con RecyclerView y Material Components

---

## Arquitectura y Estructura

La aplicación está organizada de manera sencilla, siguiendo prácticas comunes en Android:

- **Modelo**: Clases de datos que representan tareas y usuarios
- **Vista y Lógica**: Activities y Fragments manejan tanto la interfaz como la interacción con Firebase
- **Patrón Adapter**: Adaptadores de RecyclerView para mostrar las listas de tareas

---

## Autenticación y Autorización

- Registro e inicio de sesión vía Firebase Authentication
- Cada usuario gestiona sus propias tareas
- No se requieren credenciales externas (los usuarios pueden crear una cuenta nueva en la app)

### Cuenta de Demo

- Simplemente crea una nueva cuenta para probar la app

---

## Funcionalidades Principales

### Funcionalidades para el Usuario

- Registrarse e iniciar sesión
- Crear nuevas tareas
- Ver lista de tareas
- Editar tareas existentes
- Eliminar tareas
- Asignar prioridad a las tareas
- Marcar tareas como completadas
- Editar y mantener el perfil

---

## Tecnologías Utilizadas

- Java
- Android Studio
- Firebase Authentication & Realtime Database
- RecyclerView, patrón Adapter
- Material Components para Android

---

## Contexto y Estado del Proyecto

- Proyecto académico completamente funcional
- Diseñado pensando en mantenibilidad y escalabilidad

---

## Idioma

- Versión en inglés disponible en [README.md](README.md)
- Versión en español (este archivo)
