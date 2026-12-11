# Taller mecánico

Aplicación Java para gestionar los clientes de un taller y sus citas.

## Qué hace

- **FicherosService**: lee `clientes.json` (H1) y genera la agenda de un día (H2).
- **JdbcService**: importa los clientes (H3), registra citas (H4) y calcula la facturación (H5).
- **HibernateService**: guarda clientes con sus citas (H6), muestra la ficha completa (H7), mueve citas (H8) y lista las citas caras (H9).

## Arquitectura

La aplicación está separada en capas: `Main` llama a los servicios y cada servicio se encarga de sus datos.

```
Main
 ├── FicherosService   ──>  clientes.json y agendas
 ├── JdbcService       ──>  DataSourceFactory       ──>  MySQL
 └── HibernateService  ──>  SessionFactoryProvider  ──>  MySQL
```

### Paquetes

```
org.example
 ├── Main
 ├── SessionFactoryProvider
 ├── data
 │    └── DataSourceFactory
 ├── models
 │    ├── ClienteRecord, CitaRecord   (para leer el JSON)
 │    └── Cliente, Cita               (entidades de Hibernate)
 └── services
      ├── FicherosService
      ├── JdbcService
      └── HibernateService
```

### Relación entre entidades

Un cliente tiene muchas citas (`@OneToMany`) y cada cita es de un solo cliente (`@ManyToOne`).

Cada servicio gestiona su propia conexión: `JdbcService` usa un `DataSource` y `HibernateService` usa `hibernate.cfg.xml`.

## Qué hace falta

- Java 27
- Maven
- MySQL en `localhost:3307`, usuario `user` y contraseña `pwd`

## Cómo ejecutarlo

1. Ejecutar `taller_clientes.sql` para crear la base de datos vacía.
2. Poner las variables de entorno `USER=user;PASSWORD=pwd`.
3. Ejecutar la clase `org.example.Main`.

`Main` prueba las historias en orden y da por hecho que la base de datos está vacía.
