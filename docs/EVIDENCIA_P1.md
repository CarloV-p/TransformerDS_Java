# Evidencia de la corrida (P1)

Fecha: 6 de diciembre de 2026
Rama: `master`, con las siete estructuras del equipo ya integradas.
Entorno: Apache NetBeans IDE 31, Maven, Java 17.

Las salidas se corrieron desde NetBeans con Run Project, usando como argumentos del programa `utp.transformerds.app.Main` lo que se indica en cada sección.

## 1. Verificación de las siete estructuras

Argumentos: `verificar`

```
[OK] repo
[OK] cola
[OK] pila
[OK] abb
[OK] avl
[OK] arreglo
[OK] matriz
Estructuras aprobadas: 7/7
```

Las dos estructuras de P1 son `repo` (RepositorioEnlazado) y `arreglo` (ArregloEtiquetas). Ambas pasan las pruebas de contrato.

## 2. Demo con las estructuras del equipo

Argumentos: `demo --ds alumno`

```
Estructuras: implementaciones del equipo.
[OK] repo
[OK] cola
[OK] pila
[OK] abb
[OK] avl
[OK] arreglo
[OK] matriz
Estructuras aprobadas: 7/7
Ajuste fino | train 960 | valid 191 | clases 6 | lote 16 | tasa 0.00150000 | semilla 42
Inicial, cabeza nueva | valid macro-F1 0.0804 | pérdida 2.7819
 1/14 | train loss 1.4442 | valid loss 0.8059 | valid macro-F1 0.7551
 2/14 | train loss 0.6193 | valid loss 0.4325 | valid macro-F1 0.8599
 3/14 | train loss 0.3266 | valid loss 0.3236 | valid macro-F1 0.8842
 4/14 | train loss 0.1977 | valid loss 0.2829 | valid macro-F1 0.9125
 5/14 | train loss 0.1284 | valid loss 0.2406 | valid macro-F1 0.9378
 6/14 | train loss 0.0849 | valid loss 0.2410 | valid macro-F1 0.9328
 7/14 | train loss 0.0597 | valid loss 0.2367 | valid macro-F1 0.9264
 8/14 | train loss 0.0474 | valid loss 0.2319 | valid macro-F1 0.9531
 9/14 | train loss 0.0315 | valid loss 0.2270 | valid macro-F1 0.9429
10/14 | train loss 0.0229 | valid loss 0.2581 | valid macro-F1 0.9223
11/14 | train loss 0.0144 | valid loss 0.2483 | valid macro-F1 0.9375
12/14 | train loss 0.0115 | valid loss 0.2458 | valid macro-F1 0.9372
13/14 | train loss 0.0079 | valid loss 0.2392 | valid macro-F1 0.9531
14/14 | train loss 0.0065 | valid loss 0.2523 | valid macro-F1 0.9532
Época elegida 14 | cambio L2 de pesos del encoder 8.377649
Modelo ajustado: ...\TransformerDS_Java\resultados\modelo.tds
TEST | 280 casos | exactitud 91.79% | macro-F1 0.9167 | pérdida 0.3173
Evaluación: ...\TransformerDS_Java\resultados

Cola antes de procesar | Pendientes 3 | historial 0 | ABB 0 (altura 0) | AVL 0 (altura 0)
#1 pon una alarma para mañana a las siete -> alarm_set
  alarm_set          0.9998
  play_music         0.0001
  email_sendemail    0.0000
#2 qué temperatura hará mañana en madrid -> weather_query
  weather_query      0.9979
  alarm_set          0.0012
  calendar_set       0.0006
#3 pon una canción de mi lista de música -> play_music
  play_music         0.9998
  alarm_set          0.0001
  calendar_set       0.0000

Último resultado en la pila
#3 pon una canción de mi lista de música -> play_music
  play_music         0.9998
  alarm_set          0.0001
  calendar_set       0.0000

Búsqueda del ID 2 por ABB y AVL
#2 qué temperatura hará mañana en madrid -> weather_query
  weather_query      0.9979
  alarm_set          0.0012
  calendar_set       0.0006
Eliminación del ID 2 en ambos índices: true
Estado final | Pendientes 0 | historial 3 | ABB 2 (altura 2) | AVL 2 (altura 2)
```

En la consola de NetBeans las tildes y la ñ salían como un símbolo raro. Es un tema de codificación de la consola, el programa las escribe bien, y aquí las dejé corregidas al copiar.

## 3. Qué se ve en la salida

- **Cola:** entran tres solicitudes y quedan 3 pendientes antes de procesar. Al final quedan 0 pendientes.
- **Pila:** guarda los resultados procesados. Al final tiene 3 y su cima es el resultado de la solicitud #3.
- **ABB y AVL:** se indexan los resultados por ID. Se busca el ID 2 en ambos, se elimina de los dos y quedan con 2 nodos y altura 2.
- **Repositorio (P1):** al leer los CSV, cada partición (train 960, valid 191 y test 280) se carga en un `RepositorioEnlazado`. Si una muestra repetida llegara a insertarse, `insertar` devolvería `false` y la carga se detendría.
- **Resultado en el conjunto de prueba:** 280 casos, exactitud 91.79 % y macro-F1 0.9167.
