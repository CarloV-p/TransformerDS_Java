# TransformerDS

## Comandos utilizados (en orden)

Todos los comandos se ejecutan desde la **raíz del repositorio** (la carpeta que contiene `transformer-ds.jar`). Requisito: JDK 17 o superior. Las clases Java de apoyo (`Compilar`, `Resumen`, `Barrido`, `Final`, `Comparar`, `SumarMatrices`) se ejecutan directamente con `java Archivo.java`, sin compilar antes y sin dependencias externas.

### 1. Preparación y compilación
| # | Comando | Para qué sirve |
|---|---|---|
| 1 | `java -version` | Comprueba que hay JDK 17 o superior. |
| 2 | `java -jar transformer-ds.jar ayuda` | Lista los comandos del motor y sus opciones (`--epocas`, `--lote`, `--tasa`, `--semilla`, `--ds`). |
| 3 | `java Compilar.java` | Reconstruye `transformer-ds.jar` con el código fuente. **Debe repetirse cada vez que se cambia una clase de `alumno/`**. |

### 2. Verificación de las estructuras de datos
| # | Comando | Para qué sirve |
|---|---|---|
| 4 | `java -jar transformer-ds.jar verificar` | Ejecuta las siete pruebas de contrato (repo, cola, pila, abb, avl, arreglo, matriz). Resultado final: **7/7 aprobadas**. |
| 5 | `java -jar transformer-ds.jar verificar --solo abb` | Prueba una sola estructura (también `repo`, `cola`, `pila`, `avl`, `arreglo`, `matriz`). |

### 3. Demo con las estructuras del equipo
| # | Comando | Para qué sirve |
|---|---|---|
| 6 | `java -jar transformer-ds.jar demo --ds alumno` | Pipeline completo con nuestras estructuras. Resultado: exactitud 91.79 % y macro-F1 0.9167 (280 casos, semilla 42), igual a la referencia. |

### 4. Entrenamiento y evaluación con 30 semillas (configuración por defecto)
| # | Comando | Para qué sirve |
|---|---|---|
| 7 | `powershell -ExecutionPolicy Bypass -File .\entrenar_noche.ps1 -MaxCorridas 1` | Prueba de una sola corrida. |
| 8 | `powershell -ExecutionPolicy Bypass -File .\entrenar_noche.ps1 -MaxCorridas 30 -HorasMax 1` | Repite, para las semillas 42 a 71, estos dos pasos: `java -jar transformer-ds.jar entrenar --semilla S --ds alumno --salida resultados\semilla_S` y `java -jar transformer-ds.jar evaluar --modelo resultados\semilla_S\modelo.tds --ds alumno --salida resultados\semilla_S`. |
| 9 | `java Resumen.java resultados semilla_` | Resume las 30 corridas: macro-F1 0.910 ± 0.012 y exactitud 0.910 ± 0.013. Guarda `resultados\resumen_semilla.csv`. |

### 5. Barrido de hiperparámetros (solo entrenamiento y validación, sin abrir `test`)
| # | Comando | Para qué sirve |
|---|---|---|
| 10 | `java Barrido.java` | Prueba 27 combinaciones de tasa (0.0005, 0.0015, 0.003), lote (8, 16, 32) y épocas (8, 14, 20), con 8 semillas cada una (216 corridas). Guarda `resultados\barrido_ranking.csv`. Mejor configuración: tasa 0.003, lote 8, 20 épocas. |

### 6. Evaluación final de la configuración elegida
| # | Comando | Para qué sirve |
|---|---|---|
| 11 | `java Final.java --tasa 0.003 --lote 8 --epocas 20` | Entrena y evalúa la configuración elegida con las mismas semillas 42 a 71 (única apertura de `test` con esta configuración). |
| 12 | `java Resumen.java resultados ajustado_s` | Resume la corrida: macro-F1 0.919 ± 0.010. Guarda `resultados\resumen_ajustado_s.csv`. |
| 13 | `java Comparar.java resultados\resumen_semilla.csv resultados\resumen_ajustado_s.csv` | Comparación pareada por semilla: mejora de +0.0087 en macro-F1 (IC 95 % [0.0036, 0.0138]); mejora en 23 de 30 semillas. |
| 14 | `java SumarMatrices.java resultados ajustado_s` | Suma las 30 matrices de confusión y muestra los errores más frecuentes por clase. Guarda `resultados\matriz_suma_ajustado_s.csv`. |

### 7. Demostración de inferencia (cola, pila, ABB y AVL)
| # | Comando | Para qué sirve |
|---|---|---|
| 15 | `java -jar transformer-ds.jar consola --ds alumno` | Abre la consola interactiva. Secuencia usada: `agregar ...` (tres veces), `procesar` (dos veces), `frente`, `ultimo`, `buscar 1`, `eliminar 1`, `orden`, `estado`, `salir`. |
| 16 | `java -jar transformer-ds.jar predecir --texto "pon una alarma para mañana a las siete"` | Clasifica una frase con el modelo guardado. |

### 8. Evidencias y control de versiones
| # | Comando | Para qué sirve |
|---|---|---|
| 17 | `mkdir evidencia` | Crea la carpeta de evidencias. |
| 18 | `java -jar transformer-ds.jar verificar > evidencia\verificar.txt` | Guarda la salida de las pruebas de contrato. |
| 19 | `java -jar transformer-ds.jar demo --ds alumno > evidencia\demo.txt` | Guarda la salida de la demo. |
| 20 | `git status` | Revisa qué archivos cambiaron. |
| 21 | `git add <archivos>` y `git commit -m "mensaje"` | Registra los cambios de cada integrante en commits propios. |
| 22 | `git push` | Sube los commits a GitHub. |

### Archivos de apoyo en la raíz
| Archivo | Función |
|---|---|
| `Compilar.java` | Reconstruye el JAR (provisto con el proyecto). |
| `entrenar_noche.ps1` | Ejecuta entrenar y evaluar para varias semillas. |
| `Resumen.java` | Calcula media y desviación de exactitud y macro-F1 de varias corridas. |
| `Barrido.java` | Compara combinaciones de hiperparámetros usando solo validación. |
| `Final.java` | Entrena y evalúa una configuración fija con muchas semillas. |
| `Comparar.java` | Comparación pareada entre dos corridas resumidas. |
| `SumarMatrices.java` | Suma matrices de confusión de varias corridas. |

> Reproducibilidad: con la misma semilla y los mismos datos el entrenamiento da siempre el mismo resultado. Las huellas SHA-256 de las particiones y del encoder base quedan registradas en cada `metrics.json`.

Referencias del diseño [Attention Is All You Need](https://arxiv.org/abs/1706.03762) · [BERT y modelado de lenguaje enmascarado](https://arxiv.org/abs/1810.04805).
