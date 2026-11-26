# Fortnite Wiki

App Android nativa, hecha con Kotlin y Jetpack Compose. Es una guía **no oficial** de Fortnite: muestra cosméticos, el mapa, las noticias y la tienda del día.

Los datos vienen de la API pública [fortnite-api.com](https://fortnite-api.com). La app no está afiliada a Epic Games.

## Pantallas

La app abre con una pantalla de bienvenida. Después tiene cuatro pestañas:

| Pestaña | Qué hace |
|---|---|
| **Taquilla** | Lista todos los cosméticos (más de 16 000). Busca por nombre y filtra por tipo (skins, mochilas, picos, planeadores, gestos y más) y por rareza. Al tocar un ítem se abre su detalle. |
| **Mapa** | Muestra el mapa oficial de la Isla de Batalla. Se acerca con dos dedos, de 1x a 5x, y se mueve con el dedo. |
| **Noticias** | Parches, eventos y temporadas. |
| **Tienda** | Rotación diaria de la tienda, con el precio en V-Bucks. Filtra por rareza. |

Detalles de uso:

- Si falla la red, cada pantalla muestra un mensaje de error y un botón **Reintentar**.
- El botón Atrás cierra el detalle de un ítem. Desde otra pestaña vuelve a la Taquilla.
- Los datos sobreviven al giro de pantalla: no se descargan otra vez.

## Tecnologías

- **Kotlin** 2.2 y **Jetpack Compose** con Material 3
- **Retrofit** 2.9 y **Gson** para la API
- **Coroutines** para las llamadas de red
- **Coil** 2.6 para cargar imágenes
- **ViewModel** de AndroidX para el estado de cada pantalla
- Android Gradle Plugin 9.3, `minSdk` 24 y `targetSdk` 37

## Arquitectura

Tres capas, en `app/src/main/java/com/example/fornitewiki/`:

```
data/      modelos y cliente Retrofit (Api, RetrofitClient)
domain/    repositorios y casos de uso (Cosméticos, Mapa, Noticias)
ui/        pantallas Compose, ViewModels, navegación, tema y componentes
```

Cada pantalla tiene su ViewModel con un estado de UI (cargando, datos o error). `MainActivity` crea los ViewModels y los pasa a `FortniteApp`, que controla la navegación entre pestañas.

La app usa estos endpoints de la API:

| Endpoint | Pantalla |
|---|---|
| `GET v2/cosmetics` | Taquilla |
| `GET v1/map` | Mapa |
| `GET v2/news` | Noticias |
| `GET v2/shop` | Tienda |

## Cómo ejecutarla

Necesitas Android Studio y un teléfono o emulador con Android 7.0 (API 24) o más nuevo. La app necesita internet.

1. Clona el repositorio.
2. Ábrelo en Android Studio y espera a que termine la sincronización de Gradle.
3. Ejecuta la configuración `app` en tu dispositivo.

También puedes compilar desde la terminal:

```bash
./gradlew installDebug
```

## Estado

Proyecto de aprendizaje. Hoy solo tiene una prueba de ejemplo (`ExampleUnitTest`); aún no hay pruebas de las pantallas ni de la capa de datos.
