# TAD Repositorio de muestras

Clase que lo implementa: `RepositorioEnlazado` (lista enlazada). Interfaz: `Estructuras.Repositorio`.

## 1. TAD informal

El repositorio guarda las muestras del dataset. Cada muestra tiene un ID, un texto y sus etiquetas. Lo que tiene que cumplir es lo siguiente:

- No puede haber dos muestras con el mismo ID.
- Las muestras se guardan en el orden en que se insertan.
- Puede estar vacío.

Operaciones:

- `insertar(m)`: agrega la muestra al final si su ID no existe todavía. Devuelve `true` si la agregó y `false` si ya había una con ese ID.
- `buscar(id)`: devuelve la muestra con ese ID, o `null` si no está. No cambia nada del repositorio.
- `eliminar(id)`: quita la muestra con ese ID y devuelve `true`. Si no existe, devuelve `false`. Las demás muestras siguen en el mismo orden.
- `cantidad()`: devuelve cuántas muestras hay.
- `recorrer()`: devuelve un arreglo nuevo con las muestras en orden de inserción. Si alguien modifica ese arreglo, el repositorio no cambia.
- `estaVacio()`: devuelve `true` si no hay muestras.

Los IDs se comparan por valor (`equals`). La clase `Muestra` ya le quita los espacios del inicio y del final al ID cuando se crea.

## 2. TAD formal

El estado del repositorio es una secuencia de muestras:

```
R = <m1, m2, ..., mn>      con n >= 0
```

Notación que uso:

- `ids(R)` es el conjunto de los IDs de las muestras de R.
- `R ++ <m>` es R con m agregada al final.
- `R \ mi` es R sin mi, y el resto queda en el mismo orden.
- `R'` es el estado después de la operación.

Invariante: en R no hay dos muestras con el mismo ID.

**crear()**
- Pre: ninguna.
- Post: `R' = <>`, o sea `cantidad() = 0`.

**insertar(m)**
- Pre: `m != null`.
- Post, si `m.id` no está en `ids(R)`: `R' = R ++ <m>`, la cantidad sube en uno y devuelve `true`.
- Post, si `m.id` ya está en `ids(R)`: `R' = R` y devuelve `false`.

**buscar(id)**
- Pre: `id != null`.
- Post: si existe una `mi` con `mi.id = id`, devuelve `mi`. Si no existe, devuelve `null`. En los dos casos `R' = R`.

**eliminar(id)**
- Pre: `id != null`.
- Post, si existe `mi` con `mi.id = id`: `R' = R \ mi`, la cantidad baja en uno y devuelve `true`.
- Post, si no existe: `R' = R` y devuelve `false`.
- Funciona igual si `mi` es la primera, una del medio o la última.

**cantidad()**
- Pre: ninguna.
- Post: devuelve n, el largo de R. No cambia R.

**recorrer()**
- Pre: ninguna.
- Post: devuelve un arreglo nuevo A de largo n donde `A[i] = m(i+1)`. No cambia R. Si R está vacía, A tiene largo 0.

**estaVacio()**
- Pre: ninguna.
- Post: devuelve `true` si y solo si n = 0. No cambia R.

### Casos límite

- Repositorio recién creado: `cantidad() = 0`, `estaVacio() = true` y `recorrer()` devuelve un arreglo vacío.
- `buscar` y `eliminar` en un repositorio vacío: devuelven `null` y `false`.
- `insertar` con un ID repetido: devuelve `false` y se queda la muestra que ya estaba.
- `eliminar` el primero, uno del medio y el último: el resto conserva su orden.
- `insertar` después de dejarlo vacío: se comporta como uno nuevo.

## 3. Cómo se relaciona con la implementación

`RepositorioEnlazado` guarda la secuencia R en una lista enlazada con un puntero al primer nodo y otro al último:

```
primero -> [m1] -> [m2] -> ... -> [mn] -> null
                                   ^
                                 ultimo
```

Lo que tiene que cumplirse siempre en la lista:

1. `cantidad` es igual a la cantidad de nodos que se alcanzan desde `primero`.
2. `primero` y `ultimo` son `null` solo cuando la cantidad es 0.
3. `ultimo` es el último nodo y su `siguiente` es `null`.
4. No hay dos nodos con el mismo ID.

Cómo lo consigue el código:

- `insertar` recorre la lista para ver si el ID ya existe. Si no existe, enlaza el nodo nuevo después de `ultimo` y actualiza `ultimo`.
- `eliminar` va guardando el nodo anterior para poder saltarse el que se borra. Si se borra el primero, se actualiza `primero`. Si se borra el último, se actualiza `ultimo`.
- `recorrer` copia las muestras a un arreglo nuevo, así que desde afuera no se tocan los nodos.
