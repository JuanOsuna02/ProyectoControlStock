# 📚 EXPLICACIÓN COMPLETA DEL PROYECTO
## Sistema de Control de Stock con Pedidos y WhatsApp

¡Hola! Este documento te explica TODO el proyecto de forma sencilla.
Está pensado para que entiendas cómo funciona cada parte, incluso si recién empezás a programar.

---

## 📋 ÍNDICE
1. [¿Qué es este proyecto?](#1-qué-es-este-proyecto)
2. [Tecnologías utilizadas](#2-tecnologías-utilizadas)
3. [Estructura del proyecto](#3-estructura-del-proyecto)
4. [¿Cómo funciona la aplicación?](#4-cómo-funciona-la-aplicación)
5. [Explicación del Backend (Java/Spring Boot)](#5-explicación-del-backend)
6. [Explicación del Frontend (React/TypeScript)](#6-explicación-del-frontend)
7. [Base de datos](#7-base-de-datos)
8. [Integración con WhatsApp](#8-integración-con-whatsapp)
9. [WebSocket - Tiempo real](#9-websocket---tiempo-real)
10. [Cómo ejecutar el proyecto](#10-cómo-ejecutar-el-proyecto)
11. [Glosario de términos](#11-glosario-de-términos)

---

## 1. ¿QUÉ ES ESTE PROYECTO?

Es una aplicación web para manejar una **tienda online** que permite:

✅ **Gestionar productos** - Agregar, editar, ver stock  
✅ **Recibir pedidos** - Los clientes pueden hacer pedidos  
✅ **Control de stock** - Se descuenta automáticamente al vender  
✅ **Notificaciones WhatsApp** - Recibís los pedidos en tu celular  
✅ **Tiempo real** - Ves los cambios al instante sin recargar la página  

### Flujo de un pedido:

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   CLIENTE   │────▶│   FRONTEND  │────▶│   BACKEND   │────▶│  WHATSAPP   │
│ (navegador) │     │   (React)   │     │(Spring Boot)│     │  (Twilio)   │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
      │                    │                   │                   │
      │  1. Elige         │  2. Envía        │  3. Guarda        │
      │     productos     │     pedido       │     en BD         │
      │                   │     (JSON)       │                   │
      │                   │                  │  4. Envía ────────▶
      │                   │                  │     mensaje       │
      │                   │◀─────────────────│                   │
      │                   │  5. Notifica     │                   │
      │◀──────────────────│     (WebSocket)  │                   │
      │  6. Ve el pedido  │                  │                   │
      │     confirmado    │                  │                   │
```

---

## 2. TECNOLOGÍAS UTILIZADAS

### Backend (el "cerebro" del servidor)
| Tecnología | ¿Qué es? | ¿Para qué la usamos? |
|------------|----------|----------------------|
| **Java 17** | Lenguaje de programación | Escribir toda la lógica del servidor |
| **Spring Boot** | Framework de Java | Facilita crear APIs, conectar BD, etc. |
| **Spring Data JPA** | Librería | Conectar con base de datos fácilmente |
| **H2 Database** | Base de datos | Guardar productos, pedidos (desarrollo) |
| **PostgreSQL** | Base de datos | Guardar datos (producción) |
| **Twilio SDK** | Librería | Enviar mensajes por WhatsApp |
| **Maven** | Gestor de dependencias | Descargar librerías automáticamente |

### Frontend (lo que ve el usuario)
| Tecnología | ¿Qué es? | ¿Para qué la usamos? |
|------------|----------|----------------------|
| **React 18** | Librería de JavaScript | Crear la interfaz de usuario |
| **TypeScript** | JavaScript con tipos | Menos errores, mejor autocompletado |
| **Vite** | Herramienta de desarrollo | Servidor de desarrollo rápido |
| **Tailwind CSS** | Framework de estilos | Diseño bonito y rápido |
| **SockJS** | Librería | Conectar con WebSocket |

---

## 3. ESTRUCTURA DEL PROYECTO

```
ProyectoControlStock/
│
├── 📁 backend/                    # Todo el código del servidor
│   │
│   ├── 📄 pom.xml                 # Configuración de Maven (dependencias)
│   │
│   └── 📁 src/main/
│       │
│       ├── 📁 java/com/stock/     # Código Java
│       │   │
│       │   ├── 📄 ControlStockApplication.java  # Punto de entrada
│       │   │
│       │   ├── 📁 model/          # ENTIDADES (tablas de BD)
│       │   │   ├── Producto.java      # Tabla productos
│       │   │   ├── Pedido.java        # Tabla pedidos
│       │   │   └── ItemPedido.java    # Tabla items_pedido
│       │   │
│       │   ├── 📁 repository/     # REPOSITORIOS (acceso a BD)
│       │   │   ├── ProductoRepository.java
│       │   │   └── PedidoRepository.java
│       │   │
│       │   ├── 📁 service/        # SERVICIOS (lógica de negocio)
│       │   │   ├── ProductoService.java
│       │   │   ├── PedidoService.java
│       │   │   ├── WhatsAppService.java
│       │   │   └── WebSocketService.java
│       │   │
│       │   ├── 📁 controller/     # CONTROLADORES (endpoints API)
│       │   │   ├── ProductoController.java
│       │   │   └── PedidoController.java
│       │   │
│       │   ├── 📁 config/         # CONFIGURACIONES
│       │   │   ├── WebSocketConfig.java
│       │   │   └── CorsConfig.java
│       │   │
│       │   └── 📁 dto/            # OBJETOS DE TRANSFERENCIA
│       │       └── CrearPedidoRequest.java
│       │
│       └── 📁 resources/
│           └── 📄 application.properties  # Configuración de la app
│
├── 📁 frontend/                   # Todo el código del cliente
│   │
│   ├── 📄 package.json            # Dependencias de Node.js
│   ├── 📄 vite.config.ts          # Configuración de Vite
│   ├── 📄 tailwind.config.js      # Configuración de estilos
│   │
│   └── 📁 src/
│       ├── 📄 App.tsx             # Componente principal
│       ├── 📄 main.tsx            # Punto de entrada
│       │
│       ├── 📁 components/         # Componentes reutilizables
│       ├── 📁 pages/              # Páginas de la app
│       ├── 📁 services/           # Llamadas a la API
│       └── 📁 types/              # Tipos de TypeScript
│
└── 📄 EXPLICACION_PROYECTO.md     # Este archivo :)
```

---

## 4. ¿CÓMO FUNCIONA LA APLICACIÓN?

### Arquitectura en capas

La aplicación sigue un patrón de **capas**, donde cada capa tiene una responsabilidad:

```
┌─────────────────────────────────────────────────────────────────┐
│                         FRONTEND (React)                        │
│                     Lo que ve el usuario                        │
└─────────────────────────────────┬───────────────────────────────┘
                                  │ HTTP Requests (JSON)
                                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                    CONTROLLER (Controladores)                    │
│              Recibe peticiones HTTP, valida datos               │
│         Ejemplo: ProductoController, PedidoController           │
└─────────────────────────────────┬───────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                      SERVICE (Servicios)                        │
│                   Lógica de negocio                             │
│    "Si el stock es suficiente, crear pedido y enviar WhatsApp" │
└─────────────────────────────────┬───────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                   REPOSITORY (Repositorios)                     │
│              Acceso a base de datos (CRUD)                      │
│              findAll(), save(), deleteById()                    │
└─────────────────────────────────┬───────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                      DATABASE (Base de datos)                   │
│                   H2 (desarrollo) / PostgreSQL                  │
└─────────────────────────────────────────────────────────────────┘
```

### ¿Qué es cada capa?

1. **Frontend**: La interfaz que ve el usuario. Botones, formularios, lista de productos.

2. **Controller**: Recibe las peticiones HTTP del frontend.
   - `GET /api/productos` → "Dame todos los productos"
   - `POST /api/pedidos` → "Creá este pedido"

3. **Service**: Contiene la lógica del negocio.
   - "Antes de crear el pedido, verificá que haya stock"
   - "Después de crear el pedido, enviá WhatsApp"

4. **Repository**: Habla con la base de datos.
   - `productoRepository.findAll()` → SELECT * FROM productos
   - `pedidoRepository.save(pedido)` → INSERT INTO pedidos...

5. **Database**: Donde se guardan los datos permanentemente.

---

## 5. EXPLICACIÓN DEL BACKEND

### 5.1 El archivo `pom.xml`

Es como la "lista de compras" del proyecto. Le dice a Maven qué librerías descargar.

```xml
<!-- Ejemplo simplificado -->
<dependencies>
    <!-- Para crear APIs REST -->
    <dependency>spring-boot-starter-web</dependency>
    
    <!-- Para conectar con base de datos -->
    <dependency>spring-boot-starter-data-jpa</dependency>
    
    <!-- Para enviar WhatsApp -->
    <dependency>twilio</dependency>
</dependencies>
```

### 5.2 Las Entidades (Model)

Son clases Java que representan **tablas** en la base de datos.

```java
// Producto.java
@Entity                          // "Soy una tabla"
@Table(name = "productos")       // "Me llamo 'productos'"
public class Producto {
    @Id                          // "Este es mi identificador único"
    private Long id;
    
    private String nombre;       // Columna "nombre"
    private BigDecimal precio;   // Columna "precio"
    private Integer stock;       // Columna "stock"
}
```

Esto crea automáticamente esta tabla:
```
+----+----------+--------+-------+
| id | nombre   | precio | stock |
+----+----------+--------+-------+
| 1  | Remera   | 5000   | 25    |
| 2  | Pantalón | 12000  | 10    |
+----+----------+--------+-------+
```

### 5.3 Los Repositorios (Repository)

Son interfaces que Spring implementa automáticamente. ¡No escribís código SQL!

```java
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    
    // Spring crea esto AUTOMÁTICAMENTE:
    // - findAll()        → SELECT * FROM productos
    // - findById(id)     → SELECT * FROM productos WHERE id = ?
    // - save(producto)   → INSERT/UPDATE productos
    // - deleteById(id)   → DELETE FROM productos WHERE id = ?
    
    // Podés agregar métodos personalizados:
    List<Producto> findByNombre(String nombre);
    // Spring lo convierte a: SELECT * FROM productos WHERE nombre = ?
}
```

### 5.4 Los Servicios (Service)

Contienen la **lógica de negocio**. Las reglas de tu aplicación.

```java
@Service
public class PedidoService {
    
    public Pedido crearPedido(Pedido pedido) {
        // 1. Verificar stock
        for (ItemPedido item : pedido.getItems()) {
            if (producto.getStock() < item.getCantidad()) {
                throw new RuntimeException("No hay stock suficiente");
            }
        }
        
        // 2. Guardar pedido
        Pedido guardado = pedidoRepository.save(pedido);
        
        // 3. Reducir stock
        for (ItemPedido item : pedido.getItems()) {
            productoService.reducirStock(item.getProductoId(), item.getCantidad());
        }
        
        // 4. Enviar WhatsApp
        whatsAppService.enviarPedido(guardado);
        
        // 5. Notificar por WebSocket
        webSocketService.notificarNuevoPedido(guardado);
        
        return guardado;
    }
}
```

### 5.5 Los Controladores (Controller)

Definen los **endpoints** de la API. Son las URLs que el frontend puede llamar.

```java
@RestController                    // "Soy un controlador REST"
@RequestMapping("/api/productos")  // "Mis URLs empiezan con /api/productos"
public class ProductoController {
    
    // GET http://localhost:8080/api/productos
    @GetMapping
    public List<Producto> obtenerTodos() {
        return productoService.obtenerTodos();
    }
    
    // GET http://localhost:8080/api/productos/5
    @GetMapping("/{id}")
    public Producto obtenerPorId(@PathVariable Long id) {
        return productoService.obtenerPorId(id);
    }
    
    // POST http://localhost:8080/api/productos
    // Body: { "nombre": "Remera", "precio": 5000, "stock": 25 }
    @PostMapping
    public Producto crear(@RequestBody Producto producto) {
        return productoService.crear(producto);
    }
}
```

### 5.6 Flujo completo de una petición

```
1. Frontend hace: POST /api/pedidos con JSON del pedido
                         │
                         ▼
2. PedidoController.crearPedido() recibe la petición
                         │
                         ▼
3. PedidoService.crearPedido() ejecuta la lógica:
   - Valida stock
   - Guarda en BD
   - Reduce stock
   - Envía WhatsApp
   - Notifica WebSocket
                         │
                         ▼
4. PedidoRepository.save() guarda en la base de datos
                         │
                         ▼
5. Respuesta JSON vuelve al frontend
```

---

## 6. EXPLICACIÓN DEL FRONTEND

### 6.1 ¿Qué es React?

React es una librería para crear interfaces de usuario con **componentes**.

Un componente es como un "bloque de LEGO" reutilizable:

```tsx
// Componente ProductoCard
function ProductoCard({ producto }) {
    return (
        <div className="card">
            <img src={producto.imagenUrl} />
            <h3>{producto.nombre}</h3>
            <p>${producto.precio}</p>
            <button>Agregar al carrito</button>
        </div>
    );
}

// Lo usás así:
<ProductoCard producto={remera} />
<ProductoCard producto={pantalon} />
<ProductoCard producto={zapatillas} />
```

### 6.2 ¿Qué es TypeScript?

Es JavaScript pero con **tipos**. Te avisa errores ANTES de ejecutar.

```typescript
// JavaScript (sin tipos)
function sumar(a, b) {
    return a + b;
}
sumar("hola", 5);  // "hola5" - ¡Concatenó en vez de sumar!

// TypeScript (con tipos)
function sumar(a: number, b: number): number {
    return a + b;
}
sumar("hola", 5);  // ❌ ERROR: "hola" no es un número
```

### 6.3 Llamando a la API

```typescript
// services/api.ts

// Obtener todos los productos
async function obtenerProductos(): Promise<Producto[]> {
    const response = await fetch('http://localhost:8080/api/productos');
    return response.json();
}

// Crear un pedido
async function crearPedido(pedido: CrearPedidoRequest): Promise<Pedido> {
    const response = await fetch('http://localhost:8080/api/pedidos', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(pedido)
    });
    return response.json();
}
```

---

## 7. BASE DE DATOS

### 7.1 Tablas del sistema

```
┌─────────────────────────────────────────────────────────────────┐
│                        PRODUCTOS                                │
├─────────┬──────────────┬──────────┬─────────┬─────────┬────────┤
│ id (PK) │ nombre       │ precio   │ stock   │ activo  │ imagen │
├─────────┼──────────────┼──────────┼─────────┼─────────┼────────┤
│ 1       │ Remera       │ 5000.00  │ 25      │ true    │ url... │
│ 2       │ Pantalón     │ 12000.00 │ 10      │ true    │ url... │
└─────────┴──────────────┴──────────┴─────────┴─────────┴────────┘

┌─────────────────────────────────────────────────────────────────┐
│                         PEDIDOS                                 │
├─────────┬─────────────────┬────────────┬──────────┬────────────┤
│ id (PK) │ nombre_cliente  │ telefono   │ estado   │ fecha      │
├─────────┼─────────────────┼────────────┼──────────┼────────────┤
│ 1       │ Juan Pérez      │ +54911...  │ PENDIENTE│ 2025-11-25 │
│ 2       │ María García    │ +54911...  │ ENVIADO  │ 2025-11-24 │
└─────────┴─────────────────┴────────────┴──────────┴────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                      ITEMS_PEDIDO                               │
├─────────┬────────────┬─────────────┬──────────┬─────────────────┤
│ id (PK) │ pedido_id  │ producto_id │ cantidad │ precio_unitario │
│         │ (FK)       │ (FK)        │          │                 │
├─────────┼────────────┼─────────────┼──────────┼─────────────────┤
│ 1       │ 1          │ 1           │ 2        │ 5000.00         │
│ 2       │ 1          │ 2           │ 1        │ 12000.00        │
│ 3       │ 2          │ 1           │ 3        │ 5000.00         │
└─────────┴────────────┴─────────────┴──────────┴─────────────────┘
```

### 7.2 Relaciones

```
PRODUCTOS ◄───────────────── ITEMS_PEDIDO ─────────────────► PEDIDOS
    │                              │                              │
    │   Un producto puede          │   Cada item pertenece        │
    │   estar en muchos items      │   a UN pedido                │
    │                              │                              │
    └──────────── ONE ─────────────┴───────────── MANY ───────────┘
```

---

## 8. INTEGRACIÓN CON WHATSAPP

### ¿Cómo funciona Twilio?

1. **Creás cuenta en Twilio** (gratis para probar)
2. **Activás el Sandbox de WhatsApp** (número de prueba)
3. **Tu app envía mensajes** usando el SDK de Twilio

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│   TU APP     │────▶│    TWILIO    │────▶│  WHATSAPP    │
│ (Spring Boot)│     │  (servidor)  │     │  (tu celu)   │
└──────────────┘     └──────────────┘     └──────────────┘
```

### Ejemplo de mensaje

```
🛒 *NUEVO PEDIDO*

📋 Pedido #1
👤 Cliente: Juan Pérez
📞 Teléfono: +5491123456789
📍 Dirección: Av. Corrientes 1234

━━━━━━━━━━━━━━━━━━━━

*PRODUCTOS:*

• Remera x2 - $10.000,00
• Pantalón x1 - $12.000,00

━━━━━━━━━━━━━━━━━━━━
💰 *TOTAL: $22.000,00*
━━━━━━━━━━━━━━━━━━━━

Estado: PENDIENTE
```

---

## 9. WEBSOCKET - TIEMPO REAL

### ¿Qué es WebSocket?

Es una conexión **permanente** entre el navegador y el servidor.

```
HTTP Normal:
Browser: "¿Hay pedidos nuevos?" ──► Server: "No"
Browser: "¿Hay pedidos nuevos?" ──► Server: "No"
Browser: "¿Hay pedidos nuevos?" ──► Server: "¡Sí, uno nuevo!"
(Pregunta cada 5 segundos... ineficiente)

WebSocket:
Browser: "Avisame si hay novedades" ──► Server: "OK, te aviso"
         ... (conexión abierta) ...
Server: "¡Nuevo pedido!" ──► Browser: "¡Genial, lo muestro!"
(El server avisa cuando hay algo, eficiente)
```

### ¿Para qué lo usamos?

1. **Nuevo pedido**: Todos los admin ven el pedido al instante
2. **Cambio de estado**: El cliente ve que su pedido está "Enviado"
3. **Stock actualizado**: Todos ven el stock real sin recargar

---

## 10. CÓMO EJECUTAR EL PROYECTO

### Requisitos previos

1. **Java 17** o superior
   - Descargá de: https://adoptium.net/
   - Verificá: `java -version`

2. **Maven** (gestor de dependencias de Java)
   - Descargá de: https://maven.apache.org/download.cgi
   - Verificá: `mvn -version`

3. **Node.js 18** o superior (para el frontend)
   - Descargá de: https://nodejs.org/
   - Verificá: `node -version`

### Pasos para ejecutar

```bash
# 1. Clonar o descargar el proyecto
cd C:\ProyectoControlStock

# 2. Ejecutar el BACKEND
cd backend
mvn spring-boot:run
# Esperá a ver: "Started ControlStockApplication"
# El backend corre en: http://localhost:8080

# 3. En OTRA terminal, ejecutar el FRONTEND
cd frontend
npm install          # Solo la primera vez
npm run dev
# El frontend corre en: http://localhost:5173

# 4. Abrí el navegador en: http://localhost:5173
```

### Probar la API (sin frontend)

Podés usar herramientas como **Postman** o **curl**:

```bash
# Obtener productos
curl http://localhost:8080/api/productos

# Crear producto
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Remera","precio":5000,"stock":25}'
```

---

## 11. GLOSARIO DE TÉRMINOS

| Término | Significado |
|---------|-------------|
| **API** | Application Programming Interface. Conjunto de endpoints que permiten comunicarse con el servidor |
| **REST** | Estilo de arquitectura para APIs. Usa HTTP (GET, POST, PUT, DELETE) |
| **JSON** | JavaScript Object Notation. Formato de texto para enviar datos: `{"nombre": "Juan"}` |
| **Endpoint** | Una URL específica de la API. Ej: `GET /api/productos` |
| **JPA** | Java Persistence API. Estándar para trabajar con bases de datos en Java |
| **ORM** | Object-Relational Mapping. Convierte objetos Java en tablas de BD |
| **DTO** | Data Transfer Object. Objeto para transferir datos entre capas |
| **Anotación** | En Java, las `@Algo` que pones encima de clases/métodos. Agregan comportamiento |
| **Bean** | Un objeto que Spring crea y administra automáticamente |
| **Inyección de dependencias** | Spring conecta automáticamente las clases entre sí |
| **CORS** | Cross-Origin Resource Sharing. Permite que el frontend (puerto 5173) hable con el backend (puerto 8080) |
| **WebSocket** | Protocolo para comunicación bidireccional en tiempo real |
| **STOMP** | Protocolo sobre WebSocket para enviar mensajes estructurados |

---

## ¿PREGUNTAS?

Si tenés dudas sobre alguna parte del proyecto, preguntame.
Cada concepto puede explicarse más en detalle.

¡Éxitos con el proyecto! 🚀

