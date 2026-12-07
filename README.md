# TransformerDS · Proyecto final en Java

**Secuencia de comandos de compilación, pruebas y experimentación
Ejecutar desde la raíz del proyecto (carpeta que contiene Compilar.java, transformer-ds.jar, src/, data/ y modelo/). Requiere JDK 17 o superior.

```text
# 1. Comprobar la versión de Java
java -version

# 2. Compilar las clases del proyecto y reconstruir el JAR
java Compilar.java

# 3. Verificar las siete estructuras implementadas
java -jar transformer-ds.jar verificar

# 4. Ejecutar la demostración integrada con las estructuras del equipo
java -jar transformer-ds.jar demo --ds alumno

# 5. Ejecutar el barrido de hiperparámetros (27 configuraciones × 8 semillas).
#    El programa usa train y valid; no evalúa el conjunto test.
java Barrido.java 8 100

# 6. Ejecutar el experimento final con 30 semillas (42 a 71).
#    Esta línea corresponde a la configuración mejor posicionada en el ranking:
#    tasa 0.003, lote 8, máximo 20 épocas.
java Final.java --tasa 0.003 --lote 8 --epocas 20 --semilla0 42 --n 30 --prefijo ajustado_s

# 7. Consolidar métricas de las corridas ajustado_s42 ... ajustado_s71
java Resumen.java resultados ajustado_s

# 8. Sumar las matrices de confusión de las corridas del prefijo ajustado_s
java SumarMatrices.java resultados ajustado_s

# 9. (Opcional) Comparar dos experimentos resumidos, emparejando semillas comunes.
#    Primero se indica el CSV base y luego el CSV del experimento nuevo.
java Comparar.java resultados/resumen_base.csv resultados/resumen_ajustado_s.csv
```

Referencias del diseño [Attention Is All You Need](https://arxiv.org/abs/1706.03762) · [BERT y modelado de lenguaje enmascarado](https://arxiv.org/abs/1810.04805).
