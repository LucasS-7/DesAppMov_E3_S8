# Luigi's Pizza - Aplicando Android UI

App Android hecha con Kotlin, Jetpack Compose y Material 3.

La app permite registrar pedidos, ver clientes y ver el estado de los repartidores.

## Cómo ejecutarla

1. Abrir Android Studio y elegir File > Open.
2. Seleccionar la carpeta PizzeriaApp.
3. Esperar a que termine la sincronización de Gradle.
4. Elegir un emulador con Android 12 (API 31) o superior.
5. Presionar Run.

## Componentes de Android

* Activities: `MainActivity`, `FormularioPedidoActivity`, `PedidosActivity`, `ClientesActivity` y `RepartidoresActivity`. Se navega entre ellas con intents explícitos.
* Service: `SeguimientoPedidoService` es un servicio en primer plano. Cuando un pedido pasa a "En camino" envía una notificación y, a los 15 segundos, avisa que el pedido llegó.
* Content Provider: `PedidosProvider` entrega los pedidos a otras apps y exige el permiso `com.example.pizzeriaapp.permission.LEER\_PEDIDOS`. `PedidosFileProvider` comparte el archivo CSV.
* Broadcast Receiver: `ConectividadReceiver` escucha los cambios de red y avisa cuando hay Wi-Fi.
* Intent implícito: el botón "Compartir" de cada pedido abre el selector de apps.
* Intent filter: `PedidosActivity` se abre con enlaces `luigispizza://pedido/1`.

## Cómo probar

* Pedidos: Nuevo pedido > llenar el formulario > Confirmar. Luego Ver pedidos.
* Servicio: en Ver pedidos, presionar "Actualizar" en un pedido en preparación. Aparece la notificación "va en camino" y a los 15 segundos "ha llegado". Se puede mandar la app a segundo plano mientras tanto.
* Broadcast Receiver: en la pantalla principal presionar "Probar receptor de red", o apagar y encender el Wi-Fi del emulador.
* Content Provider: en Ver pedidos, presionar "Exportar CSV".
* Enlace externo: con la app instalada, ejecutar en la terminal `adb shell am start -a android.intent.action.VIEW -d "luigispizza://pedido/1"`.
* Pruebas unitarias: clic derecho en `ValidacionesTest` y Run.

## Estructura

* `model`: clases de datos y `repository/RepositorioPizzeria` (los datos viven en memoria).
* `viewmodel`: `PizzeriaViewModel` con LiveData.
* `view`: pantallas hechas con Compose.
* `util`: validaciones, notificaciones y funciones para compartir.

