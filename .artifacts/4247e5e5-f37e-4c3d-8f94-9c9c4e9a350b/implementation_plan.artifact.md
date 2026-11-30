# Plan de Implementación: Nuevas Características Profesionales para "Madera"

Este plan detalla la adición de 4 características clave para transformar la aplicación en una enciclopedia técnica y herramienta de construcción real.

## User Review Required

> [!IMPORTANT]
> Por favor revisa los componentes propuestos y confirma si estás de acuerdo con la estructura de navegación y las pantallas nuevas.

## Proposed Changes

### 1. Navegación y Modelos (`Screen.kt`, `Madera.kt`)
- Actualizar `Screen.kt` para incluir rutas para:
  - `MaderaDetail` (detalle técnico por madera)
  - `Calculadora` (calculadora de materiales y pies madereros)
  - `Cotizaciones` (lista de favoritos y cotización con exportación a WhatsApp)
  - `Proveedores` (directorio de aserraderos con llamadas y mapas)
- Ampliar el modelo `Madera` o crear un modelo extendido con datos técnicos (densidad, dureza, durabilidad, origen, precio referencial).

### 2. Pantallas Nuevas (`ui/screens/`)
- **[NEW]** `MaderaDetailScreen.kt`: Ficha técnica completa (densidad, dureza, resistencia a humedad, usos, origen, precio).
- **[NEW]** `CalculadoraScreen.kt`: Calculadora de volumen, pies madereros, costo estimado y merma del 10%.
- **[NEW]** `CotizacionScreen.kt`: Gestión de favoritos/cotización y botón para compartir por WhatsApp via Intent.
- **[NEW]** `ProveedoresScreen.kt`: Directorio de aserraderos con intents nativos de llamada telefónica y mapas.

### 3. Integración en el Catálogo (`CatalogoScreen.kt` / `AppNavigation.kt`)
- Añadir botones de acceso rápido en la barra superior o menú del catálogo hacia la Calculadora, Cotización y Proveedores.
- Permitir abrir el detalle técnico al hacer clic en una tarjeta de madera.

## Verification Plan

### Automated Tests
- Ejecutar pruebas unitarias existentes (`gradle_build app:testDebugUnitTest`).

### Manual Verification
- Probar la navegación entre el catálogo, la ficha de detalle, la calculadora de materiales, la lista de cotización (compartir) y el directorio de proveedores.
