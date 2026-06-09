# PuntoVenta POS — Documentación del Proyecto

## Visión General

Aplicación Android nativa de Punto de Venta (POS) con temática cyberpunk/glassmorphism.
Incluye una app complementaria de lista de compras sincronizada en tiempo real vía Firebase.

Tecnologías: Kotlin, Jetpack Compose, Room, Firebase (Firestore + Auth), Stitch (diseño UI)

---

## Estructura del Proyecto

```
PuntoVenta/
├── app/                          # Módulo principal POS
│   ├── build.gradle.kts         # AGP 8.7.3, Kotlin 2.1.0, Compose BOM 2024.12.01
│   ├── google-services.json     # Firebase config (API key: AIzaSyCPU8YU971kHu3z8A894N2EoWWKWtGxOh8)
│   └── src/main/java/com/puntoventa/
│       ├── MainActivity.kt      # Entry point, slide-in cart panel
│       ├── PuntoVentaApp.kt     # Application class (DB + Firebase + Repository init)
│       ├── data/
│       │   ├── model/           # 7 modelos: Category, Product, Subproduct, Sale, Expense, Inventory, ShoppingItem
│       │   ├── local/           # Room: PuntoVentaDatabase + PosDao
│       │   ├── remote/          # FirebaseService (shopping list CRUD)
│       │   └── repository/      # PosRepository (unifica Room + Firebase)
│       └── ui/
│           ├── theme/           # Color.kt (neon palette), Theme.kt, Animations.kt
│           ├── components/      # NeonButton, ProductCard, BottomNavBar, AnimatedBackground, GlassCard
│           ├── navigation/      # AppNavHost + NavRoutes (12 rutas)
│           └── screens/         # 9 pantallas (ver sección abajo)
│
├── shoppinglist/                 # Módulo app complementaria
│   ├── build.gradle.kts
│   ├── google-services.json
│   └── src/main/java/com/puntoventa/shopping/
│       ├── ShoppingActivity.kt  # UI completa inline (405 líneas)
│       ├── data/model/          # ShoppingItem data class
│       └── data/remote/         # ShoppingFirebaseService (Firestore listener)
│
├── DESIGN.md                     # Especificación de diseño para Stitch
├── DOCUMENTACION.md              # Este archivo
├── SETUP_FIREBASE.ps1            # Script de setup automatizado
├── firestore.rules               # Reglas de seguridad Firestore
├── settings.gradle.kts           # Incluye :app y :shoppinglist
└── build.gradle.kts              # Root build
```

---

## Pantallas (App Principal)

| Ruta | Archivo | Descripción |
|------|---------|-------------|
| `main_menu` | `MainMenuScreen.kt` | Logo neon, reloj, grid 2x2 de categorías (o DB-driven) |
| `submenu/{categoryId}` | `SubmenuScreen.kt` | Chips de subcategorías, grid de productos 3 columnas, cart bar inferior |
| `cart` | `CartScreen.kt` | Carrito lateral con CartManager singleton, +/-, resumen de totales |
| `checkout` | `CheckoutScreen.kt` | Resumen de orden, guarda Sale + SaleItems en Room |
| `product_detail/{productId}` | `ProductDetailScreen.kt` | Detalle de producto, selector de cantidad, agregar al carrito |
| `settings` | `SettingsScreen.kt` | Menú de configuración con 4 opciones |
| `menu_config` | `MenuConfigScreen.kt` | CRUD de categorías y productos, expandible |
| `product_config/{productId}` | `ProductConfigScreen.kt` | Formulario completo de producto (844 líneas) |
| `inventory` | `InventoryScreen.kt` | Búsqueda, código de colores (rojo/amarillo/verde), add stock dialog |
| `reports` | `ReportsScreen.kt` | Ingresos diarios/mensuales, gastos, profit neto |
| `expenses` | `ExpensesScreen.kt` | CRUD de gastos con categorías |

---

## Modelos de Datos (Room)

### Category
- `id`, `name`, `icon`, `colorHex`, `displayOrder`, `parentCategoryId`, `isActive`

### Product
- `id`, `name`, `description`, `emoji`, `price`, `cost`, `purchasePercentage`, `extraPercentage`, `imageUrl`, `categoryId`, `stock`, `minStock`, `hasSubproducts`, `isActive`, `sortOrder`

### Subproduct / SubproductOption
- Subproduct: `id`, `productId`, `name`, `isRequired`, `maxSelections`, `displayOrder`
- Option: `id`, `subproductId`, `name`, `priceModifier`, `isDefault`, `displayOrder`

### Sale / SaleItem
- Sale: `id`, `total`, `subtotal`, `totalCost`, `timestamp`, `paymentMethod`, `isCompleted`
- SaleItem: `id`, `saleId`, `productId`, `productName`, `quantity`, `unitPrice`, `unitCost`, `subproductSelections`, `totalPrice`, `totalCost`

### Expense
- `id`, `description`, `amount`, `category` (enum: SUPPLIES, RENT, SALARY, UTILITIES, MAINTENANCE, OTHER), `date`, `isRecurring`, `note`

### InventoryMovement
- `id`, `productId`, `quantity`, `type` (INCOMING, OUTGOING, ADJUSTMENT), `timestamp`, `note`

---

## CartManager (Singleton)

- `mutableStateMapOf<String, CartItem>()` → reactive
- `addItem(product, quantity)`, `removeItem(id)`, `updateQuantity(id, qty)`, `clear()`
- Computed: `totalItems`, `subtotal`, `totalPurchasePercentage`, `totalExtraPercentage`, `grandTotal`

---

## Tap Detection (SubmenuScreen)

Doble tap detection via `detectTapGestures(onDoubleTap)`:
- Single tap → `CartManager.addItem(product, 1)`
- Double tap → `CartManager.addItem(product, 2)` (se llama desde `onProductDoubleTap` en `ProductCardGrid`)
- También hay lógica legacy con coroutine Job + delay 300ms en `handleProductTap()`

---

## Firebase

- **Proyecto**: `puntoventapos` (ID numérico: 855071870450)
- **API Key**: `AIzaSyCPU8YU971kHu3z8A894N2EoWWKWtGxOh8`
- **Apps registradas**: `com.puntoventa` (POS), `com.puntoventa.shopping`
- **Firestore**: Colección `shopping_list` para la lista de compras
- **PENDIENTE**: Habilitar Firestore API en GCP console, crear base de datos en Modo Nativo, región us-central1
- URL: https://console.firebase.google.com/project/puntoventapos/firestore

---

## Stitch (Diseño UI)

- **Proyecto ID**: `3509635752344518975`
- **Tipo**: PROJECT_DESIGN
- **Design System**: "Cyber-Kinetic Terminal" (glassmorphism, neon accents, Space Grotesk/Hanken Grotesk/JetBrains Mono)
- **Screens generadas**: 2 (Main Menu + Logo Cyberpunk)
- **PENDIENTE**: Generar más screens desde stitch.withgoogle.com (submenús, carrito, checkout, configuración)
- El archivo `DESIGN.md` describe el estilo completo (cristal transparente, colores, tipografía, animaciones)

---

## Temas Pendientes

1. **Firestore**: Habilitar API en GCP, crear DB en Firestore → ejecutar `SETUP_FIREBASE.ps1`
2. **Stitch**: Generar screens restantes desde la web UI (stitch.withgoogle.com)
3. **Compilar**: Abrir en Android Studio, sync Gradle, run en dispositivo
4. **Google-services.json**: Ya está configurado con API key real en ambos módulos
5. **Shopping List**: La app complementaria necesita Firestore para funcionar

---

## Convenios de Código

- Sin comentarios en el código (por preferencia del dueño del proyecto)
- Theme unificado vía `PuntoVentaTheme` en `Theme.kt`
- Colores definidos en `Color.kt` con prefijo `Cyber*`
- Animaciones en `Animations.kt` (`neonGlowAnimation()`, `pulseAnimation()`)
- CartManager es singleton accesible desde cualquier screen
- Repository pattern: `PosRepository` inyecta `PosDao` + `FirebaseService`
- 38 archivos Kotlin en total (app: 32, shoppinglist: 6)
