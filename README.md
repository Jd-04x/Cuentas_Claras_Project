# Cuentas Claras

**Reparte gastos entre amigos sin peleas y sin que nadie pierda un peso.**

Cuentas Claras es una aplicación de escritorio hecha en Java con interfaz gráfica **Swing**. Registras quién pagó qué y entre quiénes se divide cada gasto, y la app te dice cuánto le toca a cada uno y **quién le paga a quién para quedar a mano, con la menor cantidad de pagos posible**.

> **Estado del proyecto:** en desarrollo (versión 1.0 en construcción). Las casillas de la sección [Funcionalidades](#funcionalidades) muestran lo que ya está listo.

---

## El problema

En un apartamento compartido, un paseo o un parche de amigos, uno paga la gasolina, otro el hotel, otro la comida... y al final nadie sabe cuánto debe ni a quién. Hacer las cuentas a mano termina en discusiones, errores y pagos de más.

## La solución

Con Cuentas Claras:

1. Creas un grupo con las personas.
2. Registras cada gasto: quién pagó, cuánto y entre quiénes se reparte.
3. La app calcula el **saldo** de cada persona.
4. Te dice cuántos pagos hacen falta para dejar todo saldado.

## Un ejemplo

Cuatro amigos hacen un paseo (los nombres son ficticios):

| Gasto    | Monto   | Pagó  | Se divide entre    |
|----------|---------|-------|--------------------|
| Gasolina | 80.000  | José  | Los 4              |
| Hotel    | 240.000 | Ana   | Los 4              |
| Comida   | 100.000 | Luis  | Los 4              |
| Cerveza  | 36.000  | Marta | José, Luis y Marta |

**Saldos finales** (lo que pagó cada uno menos lo que le tocaba):

| Persona | Saldo    | Significado     |
|---------|----------|-----------------|
| Ana     | +135.000 | Le deben        |
| José    | -37.000  | Debe            |
| Luis    | -17.000  | Debe            |
| Marta   | -81.000  | Debe            |

**Pagos para dejar todo saldado:**

- Marta le paga 81.000 a Ana
- José le paga 37.000 a Ana
- Luis le paga 17.000 a Ana

Si cada quien le pagara a cada quien por cada gasto, serían **11 deudas**. Con Cuentas Claras quedan en **3 pagos**.

## Cómo funciona por dentro

La idea cabe en una frase:

> **Saldo de una persona = lo que pagó − lo que le tocaba pagar.**

- Si el saldo es **positivo**, le deben plata.
- Si es **negativo**, debe plata.
- La suma de todos los saldos **siempre da 0**: lo que unos deben es exactamente lo que a otros les deben.

### Cómo se reparte sin perder un peso

Cuando un gasto no se divide exacto, sobran pesos. Por ejemplo, 100.000 entre 3 personas da 33.333 a cada una y sobra 1. En este proyecto el peso sobrante se le asigna a la **primera persona de la lista de participantes**, de modo que las partes siempre suman el total exacto (33.334 + 33.333 + 33.333 = 100.000).

### Cómo se calculan los pagos

Se usa un **algoritmo voraz**:

1. Se separan las personas que deben de las que tienen plata a favor.
2. Se toma a la que más debe y a la que más le deben.
3. La deudora paga lo que pueda (el menor de los dos montos).
4. Se repite hasta que todos queden en cero.

Cada paso deja al menos a una persona en cero, así que el resultado tiene **como máximo n − 1 pagos** (n es el número de personas). Ten en cuenta que este método da **pocos pagos, pero no siempre el mínimo absoluto**: encontrar el mínimo exacto es un problema mucho más difícil. Si dos personas empatan, se desempata por orden alfabético para que el resultado siempre sea el mismo.

## Funcionalidades

- [x] Crear un grupo con sus participantes (mínimo 2, sin nombres repetidos)
- [x] Registrar un gasto: descripción, monto, quién pagó y entre quiénes se divide
- [x] Dividir en partes iguales
- [x] Dividir por porcentajes
- [x] Dividir por montos fijos
- [x] Ver el saldo de cada persona
- [x] Calcular los pagos para saldar las cuentas
- [x] Ver el historial de gastos
- [x] Editar o eliminar un gasto (todo se recalcula)
- [x] Guardar y cargar el grupo desde un archivo

*(Marca con una `x` cada casilla a medida que la termines.)*

## Tecnologías

- **Java 25** (configurado en `pom.xml`)
- **Java Swing** para la interfaz gráfica de escritorio
- **Maven** para construir el proyecto
- **JUnit 5** para las pruebas automáticas

## Estructura del proyecto

El código sigue el patrón **MVC** (Modelo, Vista, Controlador). La lógica del negocio está completamente separada de Swing, lo que permite probarla sin abrir ventanas y cambiar la interfaz en el futuro sin tocar los cálculos.

```text
src/
  main/java/
    model/          Lógica del dominio: Dinero, Persona, Grupo, Gasto, estrategias de división, SaldoParticipante, Transferencia y LiquidadorDeudas
    persistence/    RepositorioGrupoJson y JsonUtil para guardar y cargar grupos en formato JSON (UTF-8)
    view/           Interfaz Vista, tema visual y paneles Swing (VistaSwing, PanelGrupo, PanelGasto, PanelHistorial, PanelLiquidacion, TemaVisual)
    controller/     ControladorPrincipal (conecta las acciones del usuario en Swing con el dominio, persistencia y recálculo)
    Main.java       Punto de entrada (arranca la aplicación Swing)
  test/java/
    model/          Pruebas unitarias JUnit 5 del dominio (RF-01 a RF-09)
    persistence/    Pruebas unitarias JUnit 5 de serialización, carga y validación JSON (RF-10)
    controller/     Pruebas integrales del flujo MVC con los paneles Swing y persistencia JSON
```

## Cómo ejecutarlo

Necesitas tener instalados **Java 25** (o ajustar `maven.compiler.source`/`target` en `pom.xml` a tu JDK, p. ej. 21) y **Maven**.

```bash
# 1. Clonar el repositorio
git clone git@github.com:TU-USUARIO/NOMBRE-DEL-REPOSITORIO.git
cd NOMBRE-DEL-REPOSITORIO

# 2. Correr las pruebas
mvn test

# 3. Compilar y ejecutar la aplicación Swing
mvn compile
java -cp target/classes Main
```

## Pruebas

El proyecto se desarrolla con pruebas desde el inicio. Estos son los casos que se verifican:

| Prueba | Qué valida |
|--------|------------|
| Dos personas, un almuerzo | El reparto y el saldo más simple |
| 100.000 entre 3 | Que el peso sobrante se reparte y las partes suman el total exacto |
| El paseo de cuatro amigos | Saldos y pagos del ejemplo de arriba |
| Dos personas con dinero a favor | Que el algoritmo empareja bien deudores y acreedores |
| Entradas inválidas | Montos en cero, negativos o con decimales, nombres repetidos con mayúsculas/espacios extra, personas fuera del grupo |

Para ejecutarlas: `mvn test`

## Decisiones de diseño

- **El dinero se maneja en pesos enteros**, nunca con `double`, para evitar errores de redondeo.
- **Los saldos no se guardan**: se calculan siempre a partir de los gastos, así editar o borrar un gasto nunca deja datos inconsistentes.
- **Cada forma de dividir un gasto es una estrategia intercambiable** (patrón Strategy), lo que permite agregar nuevas formas sin modificar el resto del código.
- **Vista desacoplada con Swing**: la interfaz se comunica con el controlador mediante una interfaz `Vista` y componentes Swing, manteniendo `model` libre de dependencias de `javax.swing`.

## Próximos pasos

- [ ] Guardar los datos en una base de datos (PostgreSQL)
- [ ] Convertir la lógica en una API con Spring Boot
- [ ] Crear una versión web para usarla desde el celular
- [ ] Marcar los pagos como realizados en la interfaz gráfica

## Aviso

Este es un proyecto educativo. Las personas y los montos de los ejemplos son ficticios.

## Autor

**José** — estudiante de Ingeniería de Sistemas en la UFPS.
GitHub: [@Jd-04x](https://github.com/Jd-04x)
