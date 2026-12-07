# BITACORA-IA.md · Sillón

Esta bitácora registra cómo utilicé herramientas de inteligencia artificial como apoyo durante el desarrollo de Sillón. Las herramientas no tomaron las decisiones del proyecto ni sustituyeron las pruebas. Yo revisé el PDF, compartí el código real, decidí qué cambios aceptar, integré las modificaciones, ejecuté la aplicación y comprobé los resultados en Postman, MySQL, Stripe CLI y Git.

| Número | Fase | Herramienta y modo | Para qué la usé | Qué revisé personalmente | Qué rechacé o corregí |
|---:|---|---|---|---|---|
| 1 | Fase 6 · Stripe | Microsoft 365 Copilot · Depuración guiada | Pedí ayuda para analizar el fallo de deserialización del webhook. | Revisé mi `WebhookService`, ejecuté Spring Boot, completé pagos de prueba y consulté las tablas de MySQL. | Rechacé continuar con Gson y adopté lectura selectiva con Jackson después de comprobar el resultado. |
| 2 | Fase 6 · Stripe | Microsoft 365 Copilot · Prueba guiada | Pedí una secuencia para comprobar la suscripción PRO, la compra de créditos y la cancelación. | Completé personalmente los Checkout, observé Stripe CLI y confirmé plan, suscripción y créditos en SQL. | Corregí una cancelación hecha sobre una suscripción anterior cuyo ID no coincidía con el almacenado. |
| 3 | Fase 6 · Seguridad | Microsoft 365 Copilot · Explicación técnica | Pedí una explicación sobre por qué el webhook no utiliza Bearer Token. | Revisé `SecurityConfig`, la cabecera `Stripe-Signature` y el comportamiento real del webhook. | Mantuve el webhook público para Stripe, pero las compras quedaron restringidas al rol DUENO. |
| 4 | Fase 7 · Motor de IA | Microsoft 365 Copilot · Diseño guiado | Solicité una propuesta de estructura porque todavía no había iniciado el paquete `ia`. | Revisé cada clase antes de crearla y confirmé después de cada cambio que Spring Boot siguiera arrancando. | No acepté agregar Spring AI ni SDK de proveedor porque el PDF exige llamadas HTTP con `RestClient`. |
| 5 | Fase 7 · Proveedores | Microsoft 365 Copilot · Implementación asistida | Pedí ejemplos para implementar Gemini con formato OpenAI y Claude como respaldo. | Integré las clases, revisé las propiedades y ejecuté la aplicación después de cada archivo. | Corregí los nombres JSON de tokens y mantuve las URLs configurables para el calificador. |
| 6 | Fase 7 · Créditos | Microsoft 365 Copilot · Revisión técnica | Pedí ayuda para implementar consumo seguro de créditos. | Revisé mi `SalonRepository`, integré la consulta y comprobé que el saldo no cambiara cuando ningún proveedor respondía. | Rechacé un descuento basado en leer y guardar por separado; utilicé una actualización atómica. |
| 7 | Fase 7 · Errores | Microsoft 365 Copilot · Revisión de contrato | Pedí comparar mi manejador global con el formato obligatorio. | Revisé las respuestas en Postman y confirmé `codigo`, `error`, `mensaje` y `fecha`. | Corregí el formato anterior, que solo devolvía `error`, y añadí los códigos 402, 502 y 503. |
| 8 | Fase 8 · Datos verificados | Microsoft 365 Copilot · Análisis de código | Compartí las clases de citas, servicios, salón, clientes y usuarios para identificar de dónde salía cada dato. | Verifiqué personalmente la estructura de mis entidades y decidí no modificar relaciones que ya funcionaban. | Corregí la suposición de que `Cita` tenía un servicio directo; los servicios se obtienen mediante `DetalleCita`. |
| 9 | Fase 8 · Salón | Microsoft 365 Copilot · Apoyo SQL | Pedí ayuda para añadir ciudad y dirección sin perder los datos existentes. | Ejecuté las consultas en MySQL y comprobé el resultado del salón de prueba. | Detecté que Popayán no venía del PDF y pedí mantener los datos de prueba de Medellín. |
| 10 | Fase 8 · Recordatorio | Microsoft 365 Copilot · Implementación asistida | Pedí una propuesta para preparar en Java los datos verificados y conectar el flujo de IA. | Integré el repositorio, DTO, servicio, endpoint y seguridad; después probé el flujo con una cita real. | No acepté avanzar hasta comprobar estado, salón, datos formateados y consumo de créditos. |
| 11 | Fase 8 · Prompt | Microsoft 365 Copilot · Revisión de redacción | Usé la herramienta para revisar claridad y estructura del prompt del recordatorio. | Comparé el contenido con el PDF y comprobé las variables `salon`, `cliente` y `datos`. | Conservé las reglas del PDF y exigí la clave exacta `mensaje`; no delegué reglas de negocio al modelo. |
| 12 | Fase 8 · Gemini | Microsoft 365 Copilot · Depuración guiada | Pedí ayuda para interpretar errores 503, timeout, modelo retirado y JSON truncado. | Revisé personalmente cada log, cambié una variable por vez y repetí las pruebas en Postman. | Corregí el nombre del archivo de secretos, actualicé el modelo, ajusté timeout y tokens, y eliminé el log temporal al terminar. |
| 13 | Fase 8 · Validación final | Microsoft 365 Copilot · Lista de comprobación | Pedí una lista para confirmar el recordatorio de extremo a extremo. | Comprobé personalmente respuesta 200, mensaje, factura, tokens, tiempo y créditos restantes. | Consideré terminada la fase únicamente después de verificar Postman y MySQL. |
| 14 | Git y seguridad | Microsoft 365 Copilot · Diagnóstico | Pedí ayuda para interpretar el bloqueo de GitHub Push Protection. | Revisé `git status`, `git grep`, el commit señalado y la salida del push. | Eliminé la clave de Stripe del archivo rastreado, corregí el commit con `--amend` y no utilicé el enlace para ignorar la protección. |
| 15 | Documentación | Microsoft 365 Copilot · Redacción asistida | Pedí apoyo para estructurar `SPEC.md`, `AGENTS.md` y esta bitácora conforme al PDF. | Revisé que los documentos representaran el proyecto y mis decisiones reales. | Corregí una primera versión de la bitácora porque atribuía demasiado trabajo a Copilot y no mostraba mi participación. |

## Criterio personal de aceptación

No acepté una recomendación solo porque la generó una IA. Para cada cambio:

1. Comparé la propuesta con el PDF.
2. Revisé si se ajustaba a mi código real.
3. Integré el cambio personalmente.
4. Ejecuté Spring Boot.
5. Probé en Postman, MySQL, Stripe CLI o Git según correspondía.
6. Corregí o rechacé lo que no coincidía con la guía.
7. Guardé en Git únicamente los pasos comprobados.