
#  Arquitectura y Diseño del Microservicio de Productos (ArkaProduct)

**Proyecto:** ArkaProduct  
**Tipo:** Microservicio Spring Boot  
**Arquitectura:** Hexagonal / Clean Architecture  
**Lenguaje:** Java  
**Build System:** Gradle  
**Autor:** Equipo ArkaProduct  

---

## 🎯 Objetivo del Microservicio

El microservicio **ArkaProduct** es responsable de la **gestión integral del catálogo de productos** dentro del ecosistema Arka.  
Su objetivo es mantener actualizada la información de los productos, controlar el stock disponible, validar precios y servir como fuente de datos para los demás microservicios (como **Order**, **Cart**, y **Pay**).

Funciones principales:
- Registrar, actualizar y eliminar productos.  
- Consultar productos por ID, categoría o disponibilidad.  
- Mantener la integridad del stock en operaciones de venta o cancelación.  
- Notificar cambios relevantes a otros servicios mediante eventos.  

---

## 🧩 Arquitectura General

El microservicio **ArkaProduct** sigue el mismo estándar de **Clean Architecture**, asegurando independencia tecnológica y mantenibilidad:

```
┌──────────────────────────────────────────────┐
│                  Presentation                │
│          (Controllers / Web Layer)           │
├──────────────────────────────────────────────┤
│              Application Layer               │
│        (Use Cases / Business Logic)          │
├──────────────────────────────────────────────┤
│                Domain Layer                  │
│     (Entities / Models / Ports / Rules)      │
├──────────────────────────────────────────────┤
│             Infrastructure Layer             │
│ (Adapters / Persistence / External Clients)  │
└──────────────────────────────────────────────┘
```

Cada capa depende solo de la interna inmediata, lo que hace posible intercambiar bases de datos, frameworks o librerías sin afectar la lógica del dominio.

---

## 🧱 Estructura de Carpetas Principal

```
arkaproduct/
 ├── src/main/java/com/example/product/
 │   ├── application/
 │   │   ├── service/
 │   │   │   ├── ProductService.java
 │   │   │   └── StockService.java
 │   │   └── usecase/
 │   │       ├── CreateProductUseCase.java
 │   │       ├── UpdateStockUseCase.java
 │   │       └── FindProductUseCase.java
 │   ├── domain/
 │   │   ├── model/
 │   │   │   └── Product.java
 │   │   ├── enums/
 │   │   │   ├── ProductCategory.java
 │   │   │   └── ProductStatus.java
 │   │   └── ports/
 │   │       ├── in/
 │   │       │   ├── ManageProductPort.java
 │   │       │   └── StockPort.java
 │   │       └── out/
 │   │           ├── ProductRepositoryPort.java
 │   │           └── EventPublisherPort.java
 │   ├── infraestructure/
 │   │   ├── adapter/
 │   │   │   ├── web/controller/
 │   │   │   │   └── ProductController.java
 │   │   │   ├── persistence/
 │   │   │   │   ├── entity/ProductEntity.java
 │   │   │   │   └── repository/ProductJpaRepository.java
 │   │   │   └── event/ProductEventPublisher.java
 │   │   ├── dto/
 │   │   │   ├── ProductRequestDto.java
 │   │   │   ├── ProductResponseDto.java
 │   │   │   └── StockUpdateDto.java
 │   │   ├── config/
 │   │   │   ├── FeignConfig.java
 │   │   │   └── OpenApiConfig.java
 │   │   ├── mapper/
 │   │   │   └── ProductMapper.java
 │   │   └── exception/
 │   │       └── ProductExceptionHandler.java
 │   ├── config/
 │   │   └── SwaggerConfig.java
 │   └── ProductApplication.java
 └── resources/
     ├── application.yml
     └── messages.properties
```

---

## 🧠 Capa Domain

📍 **Ubicación:** `com.example.product.domain`

Contiene el **modelo de negocio puro** del microservicio.

**Elementos clave:**
- **Modelos:**  
  `Product` representa un producto con atributos como nombre, descripción, precio, categoría y stock.
- **Enums:**  
  `ProductCategory` (ELECTRONICS, FASHION, HOME, etc.)  
  `ProductStatus` (ACTIVE, OUT_OF_STOCK, DISCONTINUED)
- **Ports:**  
  - `in` → define las operaciones disponibles (crear, actualizar, buscar).  
  - `out` → define las dependencias externas como repositorio o eventos.

Esta capa no depende de frameworks, asegurando **testabilidad total**.

---

## ⚙️ Capa Application

📍 **Ubicación:** `com.example.product.application`

Encapsula la **lógica de aplicación y los casos de uso**.

**Casos de uso principales:**
- `CreateProductUseCase` → registra un nuevo producto en el sistema.  
- `FindProductUseCase` → obtiene productos por criterios o ID.  
- `UpdateStockUseCase` → ajusta el inventario según compras, devoluciones o cancelaciones.  

**Servicios principales:**
- `ProductService` → orquesta operaciones CRUD y validaciones.  
- `StockService` → maneja el control de existencias, bloqueos y alertas de bajo stock.  

La capa también gestiona validaciones de negocio y errores específicos.

---

## 🌐 Capa Infrastructure

📍 **Ubicación:** `com.example.product.infraestructure`

Se encarga de la comunicación externa y persistencia.

- **Controladores REST:**  
  - `POST /products` → crear producto.  
  - `GET /products` → listar todos.  
  - `GET /products/{id}` → obtener por ID.  
  - `PUT /products/{id}/stock` → actualizar stock.  

- **Persistencia (JPA):**  
  - `ProductEntity` mapea la entidad a base de datos.  
  - `ProductJpaRepository` realiza operaciones CRUD.  

- **Eventos:**  
  - `ProductEventPublisher` publica eventos de actualización de stock o creación de productos.

- **Configuración:**  
  - `FeignConfig` para clientes HTTP si se requiere.  
  - `OpenApiConfig` para documentación automática.  

- **Excepciones personalizadas:**  
  Manejo centralizado de errores mediante `ProductExceptionHandler`.

---

## 🧩 Diagrama de Interacción Simplificado

```
[Client / API Gateway]
          |
          v
 [ProductController] --> [ProductService]
          |                      |
          v                      v
 [ProductRepositoryPort]   [EventPublisherPort]
          |                      |
          v                      v
  [JPA Repository]        [ProductEventPublisher]
```

---

## 📊 Lógica Analítica y Operacional

El microservicio **ArkaProduct** realiza cálculos internos que apoyan decisiones de negocio:

- Seguimiento de productos más vendidos.  
- Identificación de productos con stock crítico.  
- Cálculo de rotación de inventario.  
- Generación de métricas enviadas a **ArkaAnalytics**.  

Estas operaciones se agrupan dentro del paquete `application.service.analytics`.

---

## ⚙️ Configuración Global

📍 **Ubicación:** `com.example.product.config`

- `application.yml`: configuración de puertos, base de datos, y rutas a otros microservicios.  
- `SwaggerConfig` y `OpenApiConfig`: documentación API.  
- `FeignConfig`: si el microservicio requiere consumir otros servicios.  

---

## 🚀 Beneficios de la Arquitectura

- **Desacoplamiento total** entre lógica y persistencia.  
- **Alta escalabilidad horizontal.**  
- **Manejo consistente de errores y validaciones.**  
- **Fácil integración con otros microservicios del ecosistema Arka.**  
- **Código claro, mantenible y testeable.**

---

## 🧾 Conclusión

El microservicio **ArkaProduct** es la **fuente maestra del catálogo de productos**, asegurando integridad en datos y sincronización con los servicios de órdenes, pagos y carrito.  
Su diseño modular basado en **Clean Architecture** garantiza flexibilidad, mantenibilidad y capacidad de evolución futura hacia analítica avanzada y gestión inteligente de inventarios.

---

  
