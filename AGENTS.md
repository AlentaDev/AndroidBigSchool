# Reglas del Proyecto AndroidBigSchool

Este documento define las reglas y convenciones a seguir para el desarrollo de la aplicación AndroidBigSchool.

## Estructura del Proyecto

- **Lenguaje:** El proyecto está escrito completamente en Kotlin.
- **UI:** La interfaz de usuario se construye con Jetpack Compose.
- **Paquete Principal:** El paquete raíz de la aplicación es `com.alentadev.androidbigscool`.

### Organización de Paquetes

Para mantener el código organizado, sigue la siguiente estructura de paquetes:

- `com.alentadev.androidbigscool.ui.screen`: Contiene las pantallas de la aplicación. Cada pantalla debe estar en su propio archivo.
- `com.alentadev.androidbigscool.ui.navigation`: Contiene el código relacionado con la navegación, como el `NavHost` y la definición de las rutas.
- `com.alentadev.androidbigscool.ui.theme`: Contiene los archivos relacionados con el tema de la aplicación, como `Color.kt`, `Theme.kt` y `Type.kt`.
- `com.alentadev.androidbigscool.ui.viewmodel`: Contiene los `ViewModel` de las pantallas que lo requieran.

## Jetpack Compose

- **Previews:** Toda función Composable debe tener una función de previsualización con la anotación `@Preview(showBackground = true)`.
- **Modifiers:** Las funciones Composable deben aceptar un `Modifier` como parámetro para permitir una mayor flexibilidad y reutilización.
- **Nomenclatura de Pantallas:** Las funciones Composable que representan una pantalla completa deben tener el sufijo `Screen` en su nombre.

## Theming

- **Colores:** Los colores de la aplicación se definen en `ui/theme/Color.kt`.
- **Tipografía:** Las fuentes y estilos de texto se definen en `ui/theme/Type.kt`.
- **Tema Principal:** El tema principal de la aplicación es `AndroidBigSchoolTheme` y debe aplicarse en la raíz de la interfaz de usuario.

## Gestión de Estado

- **Estado Simple:** Para elementos de UI simples, utiliza `remember` y `mutableStateOf`.
- **Estado Complejo:** Para pantallas con lógica de negocio, utiliza un `ViewModel` para gestionar el estado.

## Navegación

- **Componente de Navegación:** Utiliza el componente de Navegación de Jetpack para gestionar el flujo entre pantallas.
- **Gráfico de Navegación:** El gráfico de navegación debe definirse en el paquete `ui.navigation`.