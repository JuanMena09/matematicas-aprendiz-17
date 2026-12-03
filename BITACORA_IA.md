# Bitácora de uso de IA

## 1. Reglas del contrato del servicio (con mis palabras)

### Regla de tres
- Recibe los valores a, b, c y el tipo de operación.
- La regla directa utiliza x = (b * c) / a.
- La regla inversa utiliza x = (a * b) / c.
- El resultado se redondea a cuatro decimales utilizando HALF_UP.
- Los errores posibles son TIPO_INVALIDO, DIVISION_POR_CERO y SOLICITUD_INVALIDA.

### Reparto proporcional
- Recibe un total entero entre 0 y 10^12.
- Recibe entre 1 y 50 partes, todas mayores que cero.
- Calcula la proporción correspondiente a cada participante.
- Los sobrantes se distribuyen por mayor residuo.
- En caso de empate, tiene prioridad la parte que aparece primero.
- La suma de los montos debe ser igual al total.
- Los errores posibles son PARTE_INVALIDA, FUERA_DE_RANGO y SOLICITUD_INVALIDA.

## 2. Reglas del contrato del simulador (con mis palabras)

- El simulador funciona en el puerto 8081.
- Recibe entre 1 y 50 títulos no vacíos.
- El inicio es opcional y, si no se envía, comienza en 1.
- Para cada título consulta el servicio de números romanos del aprendiz 18.
- Envía el número correspondiente mediante POST /api/romanos/a-romano.
- Construye la etiqueta con el formato Capítulo ROMANO: Título.
- La dirección del proveedor se configura mediante proveedor.url.
- Las llamadas al proveedor tienen un tiempo máximo de espera de 2 segundos.
- HTTP 200 indica una simulación exitosa.
- HTTP 400 indica una solicitud inválida y no debe llamar al proveedor.
- HTTP 422 indica que el proveedor rechazó los datos.
- HTTP 503 indica que el proveedor no responde, tarda demasiado o devuelve un error 5xx.

## 3. Prompts usados

Herramienta utilizada: ChatGPT.

Se utilizaron solicitudes conversacionales para desarrollar los proyectos por bloques.

Tareas solicitadas:
- Crear el servicio REST de proporciones con Java 17 y Spring Boot.
- Implementar regla de tres directa e inversa.
- Implementar reparto proporcional por mayor residuo.
- Crear pruebas automatizadas con JUnit 5 y MockMvc.
- Construir el simulador de capítulos utilizando RestClient.
- Configurar el tiempo de espera del proveedor en 2 segundos.
- Crear pruebas independientes del servicio real del compañero.
- Construir un proveedor simulado para probar la integración local.

Se aceptaron las propuestas que respetaban los contratos y sus ejemplos.

La bitácora de prompts debe complementarse con los prompts formales de seis partes exigidos por la actividad, pues durante el desarrollo se utilizaron principalmente solicitudes conversacionales.

## 4. Errores o excesos de la IA y cómo los detecté

- IntelliJ creó inicialmente el simulador con Gradle. Se identificó que la actividad exige Maven y se configuró el proyecto con Maven.
- Algunos archivos Java quedaron codificados con BOM. Maven detectó caracteres ilegales y se corrigió la codificación UTF-8 sin BOM.
- PowerShell mostró incorrectamente algunas tildes. Se comprobó que la respuesta original estaba correctamente codificada en UTF-8.
- La nota NT-17 del contrato propone agregar un campo de compatibilidad y distribuir los sobrantes de una manera diferente. Se descartó porque contradice las reglas y el esquema formal del contrato.
- La nota NT-18 propone aceptar números romanos no canónicos y agregar un campo adicional. Se descartó porque contradice las reglas generales del servicio del compañero.
- La nota NT-18-S propone devolver HTTP 200 cuando el proveedor falla. Se descartó porque contradice las respuestas HTTP 422 y 503 establecidas en el contrato.

## 5. Pruebas: qué error introduje a propósito y qué prueba lo detectó

Las pruebas automatizadas del servicio de proporciones y del simulador se ejecutaron con Maven y finalizaron correctamente.

Prueba de mutación realizada en la regla de tres: se cambió temporalmente HALF_UP por DOWN. La prueba reglaDeTresRedondeaCuatroDecimales detectó el error porque esperaba 0.6667 y recibió 0.6666. Después se restauró el código original y se ejecutaron nuevamente todas las pruebas, obteniendo BUILD SUCCESS.

## 6. Integración con el compañero

Fecha de las pruebas locales: 2 de diciembre de 2026.

Se creó un proveedor simulado del servicio de números romanos en el puerto 8090.

El simulador se ejecutó en el puerto 8081 apuntando al proveedor simulado.

Resultados:
- Integración local exitosa: se generaron correctamente los capítulos III y IV.
- Error HTTP 400: solicitud inválida.
- Error HTTP 503: proveedor no disponible.
- Las pruebas automatizadas también verificaron las respuestas HTTP 422 y 503.

Pendiente:
- Conectarse al servicio real del aprendiz 18.
- Registrar la dirección IP utilizada.
- Guardar una captura de la integración exitosa con el compañero.

## 7. Reflexión: ¿qué haría distinto la próxima vez?

Primero revisaría todos los contratos y sus reglas antes de crear los proyectos. También configuraría Maven, Java y Git desde el comienzo para evitar problemas de configuración.

Dividiría el desarrollo en funcionalidades pequeñas, escribiría pruebas para cada regla y revisaría las propuestas de IA antes de aceptarlas.

Aprendí que las pruebas permiten encontrar errores y que respetar el contrato es fundamental para integrar servicios desarrollados por diferentes personas.


### Segunda prueba de mutación: simulador

Se modificó temporalmente el inicio predeterminado de los capítulos de 1 a 0.

La prueba inicioPredeterminado detectó el error porque esperaba el número 1 y recibió el número 0.

Se restauró el código original y se ejecutaron nuevamente todas las pruebas del simulador, obteniendo BUILD SUCCESS.

Resultado: mutación detectada correctamente.