# Trabajo Práctico Integrador - Programación 3 (Backend)

**Alumna:** Astrid Ayelen Añazco 

**Institución:** Universidad Tecnológica Nacional (UTN)  

**Materia:** Programación III


## 📝 Descripción del Proyecto

Este proyecto consiste en el desarrollo del Backend para un sistema de gestión de e-commerce. Está construido en **Java** 
y utiliza **JPA (Hibernate)** como framework ORM para la persistencia de datos.

La aplicación se ejecuta a través de una interfaz de consola interactiva que permite administrar y persistir Entidades 
del negocio (Usuarios, Categorías, Productos y Pedidos), cumpliendo con las 21 Historias de Usuario (HU) solicitadas en 
los requerimientos del trabajo práctico.

## 🛠️ Tecnologías y Herramientas

* **Lenguaje:** Java (JDK 24)
* **Gestor de dependencias:** Gradle
* **ORM:** JPA (Hibernate)
* **Base de Datos:** H2 Database (Base de datos relacional embebida)

## 📂 Estructura del Proyecto

El código fuente está organizado utilizando el patrón de diseño de Repositorios para separar la lógica de acceso a datos
de la interfaz de consola:

```text
backend/
├── src/main/java/com/tp/jpa/
│   ├── model/               # Entidades JPA (Usuario, Producto, Pedido, etc.)
│   │   └── enums/           # Enumerados (Rol, Estado, FormaPago)
│   ├── repository/          # Clases encargadas de las consultas JPQL y manejo de DB
│   ├── util/                # Configuración del EntityManager (JPAUtil)
│   └── Main.java            # Punto de entrada y menús de consola interactivos
├── src/main/resources/META-INF/
│   └── persistence.xml      # Archivo de configuración de JPA e Hibernate
├── data/                    # Carpeta generada automáticamente con la base de datos local
└── build.gradle             # Archivo de configuración de dependencias (JPA, Hibernate, H2)
```

## Instalación y Ejecución
No es necesario instalar ningún motor de base de datos externo (como MySQL o PostgreSQL), ya que el proyecto utiliza H2 
Database en modo archivo local.

Pasos para ejecutar:
Clonar o descomprimir el proyecto: Asegúrese de estar posicionado en el directorio raíz del proyecto (backend/).

Sincronizar dependencias: Abra el proyecto en su IDE de preferencia (IntelliJ IDEA, Eclipse, etc.) y recargue el 
proyecto de Gradle para descargar las dependencias de Hibernate y H2.

Ejecutar la aplicación: Ejecute el método main ubicado en la clase com.tp.jpa.Main

Base de Datos automática: Al ejecutarse por primera vez, Hibernate leerá el persistence.xml (configurado en modo update)
y creará automáticamente la estructura de tablas y el archivo de base de datos en la ruta ./data/jpa_db.

## ⚙️ Características Principales
El sistema de consola está dividido en 5 submenús principales:

* Gestión de Usuarios: Alta, baja lógica, modificación y listados (con validaciones mediante Expresiones Regulares).

* Gestión de Categorías: ABM completo y listado de categorías activas.

* Gestión de Productos: ABM completo vinculando cada producto a su categoría correspondiente.

* Gestión de Pedidos: 

  * Generación de pedidos mediante transacciones atómicas seguras.

  * Gestión de stock dinámico en memoria durante la compra.

  * Cambios de estado y consultas mediante Querys JPQL optimizadas.

* Reportes: Cálculo del total facturado y reportes de productos/pedidos filtrados.

## ⚠️ Notas Técnicas y Consideraciones
Prevención de Errores Lazy: Se implementaron consultas JOIN en JPQL específicas y aperturas controladas del 
EntityManager para evitar la excepción LazyInitializationException sin romper el diseño estructural de las relaciones.

Validaciones Seguras: Todo el input de la consola (Scanner) se encuentra validado para evitar caídas del sistema por 
desbordamientos o tipos de datos incorrectos.