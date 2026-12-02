# CuartoYa para Android

CuartoYa permite buscar y comparar alojamientos estudiantiles en Perú por ubicación y precio. El catálogo ficticio usa ubicaciones de Lima y precios en soles.

## Estructura

| Ejemplo del docente | CuartoYa |
| --- | --- |
| data/remote/api y data/remote/dto | Retrofit y DTO para habitaciones, usuarios y demás recursos |
| Repositorio de dominio y su implementación | HabitacionRepository y HabitacionRepositoryImpl |
| Un caso de uso por acción | GetHabitacionesUseCase, GuardarHabitacionUseCase y demás casos |
| Screen, ViewModel y UiState | InicioScreen, InicioViewModel e InicioUiState |
| NetworkModule y calificadores Hilt | NetworkModule y @CuartoYaRetrofit |
| presentation/common, event y navigation | Componentes, eventos y rutas de CuartoYa |

InicioScreen observa InicioUiState. InicioViewModel llama al caso de uso y el repositorio usa Retrofit para consultar la API y convertir el DTO a Habitacion. Los servicios comparten una instancia de Retrofit porque corresponden a la misma API.

## Ejecutar

1. Despliega la API y copia la salida **ApiBaseUrl**. [Guía de AWS](../CuartoYa-Backend/README.md).
2. Abre esta carpeta en Android Studio. Configura JDK 25 y Android SDK 37 si el IDE los solicita.
3. Agrega esta propiedad al archivo **.gradle/gradle.properties** de tu carpeta de usuario.

   ~~~properties
   CUARTOYA_API_BASE_URL=https://REEMPLAZAR.execute-api.us-east-1.amazonaws.com/dev/
   ~~~

   Puedes pasar **-PCUARTOYA_API_BASE_URL=...** a Gradle para un solo build. Usa la URL de tu stack, incluida la etapa.
4. Sincroniza Gradle, ejecuta CuartoYa y registra una cuenta de prueba. Si primero la registraste con las peticiones HTTP, usa esa misma cuenta.

El mapa interno usa OpenStreetMap. **Ver ruta** abre las indicaciones en Google Maps para la ubicación de la ficha.
