# Licitaciones MP

Aplicación Android (Kotlin + Jetpack Compose) para **buscar y analizar licitaciones**
del portal público [www.mercadopublico.cl](https://www.mercadopublico.cl), usando la
API pública oficial de Mercado Público (ChileCompra).

## Funcionalidades

- **Buscar** licitaciones por fecha, por rango de fechas (día a día, hasta 31 días) o
  por código, con filtro opcional por estado y por palabra clave.
- **Ver el detalle** de una licitación: organismo comprador, fechas, ítems, montos y
  adjudicación (cuando existe).
- **Analizar** el conjunto de resultados de la última búsqueda o de tus favoritos:
  total de licitaciones, monto total/promedio, distribución por estado, top
  organismos compradores y por región.
- **Guardar favoritos** localmente en el dispositivo para compararlos y analizarlos
  más adelante sin depender de una búsqueda activa.
- **Ajustes**: configurar el *ticket* (clave de acceso) de la API pública.

## Requisito: ticket de la API de Mercado Público

La API pública de licitaciones exige un parámetro `ticket` asociado a tu RUT.
Se obtiene gratis en <https://api.mercadopublico.cl/modules/Participa.aspx>
("Solicitud de Ticket"): completas nombre, RUT y correo, y el ticket llega por email.
La app lo pide la primera vez en la pantalla **Ajustes** y lo guarda localmente
en el dispositivo (no se envía a ningún servidor propio).

## Cómo obtener el APK

Este proyecto no puede compilarse en el entorno donde fue generado el código
(no tiene acceso a los servidores de Google necesarios para el SDK de Android).
Para obtener el `.apk` real:

### Opción A — GitHub Actions (automático)

El repositorio incluye `.github/workflows/build-apk.yml`, que compila un APK de
depuración (`assembleDebug`) en cada push y lo deja disponible como *artifact*
descargable desde la pestaña **Actions** del repositorio en GitHub, dentro de la
ejecución correspondiente ("licitaciones-mp-debug").

### Opción B — Compilar localmente con Android Studio

1. Instala [Android Studio](https://developer.android.com/studio) (incluye el SDK
   de Android).
2. Abre este proyecto (`File > Open`) y deja que sincronice Gradle.
3. Ejecuta `Build > Build Bundle(s) / APK(s) > Build APK(s)`, o desde una terminal:

   ```bash
   ./gradlew assembleDebug
   ```

   El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

Para instalarlo en un dispositivo, habilita "Orígenes desconocidos" (o instala vía
`adb install app-debug.apk`).

## Arquitectura

- **UI**: Jetpack Compose + Material 3, navegación con `navigation-compose`.
- **Red**: OkHttp + kotlinx.serialization (sin Retrofit/Moshi, para minimizar
  dependencias y procesadores de anotaciones).
- **Persistencia local**: DataStore Preferences (ticket y favoritos en JSON); no se
  usa Room para mantener el build simple.
- **Sin Hilt/Dagger**: inyección de dependencias manual vía `AppContainer`.

## Límites conocidos de la API pública

- Sólo admite consultar **una fecha puntual** por llamada (`fecha=ddMMyyyy`); por eso
  la búsqueda "por rango" hace una llamada por día (máx. 31 días) y junta los
  resultados en el dispositivo.
- No existe un parámetro de búsqueda por nombre en el servicio; el filtro por
  palabra clave se aplica localmente sobre los resultados ya obtenidos.
- El portal web no permite construir un enlace directo a la ficha de una licitación
  a partir de su código (usa un parámetro `qs` cifrado), por eso el detalle ofrece
  copiar el código y abrir el buscador general del portal.
