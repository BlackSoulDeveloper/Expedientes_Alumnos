Validador de expedientes de alumnos (Java / IntelliJ IDEA)

## Proyecto
Programa de consola para capturar expedientes de alumnos, validar sus datos y almacenar los aceptados en un arreglo con capacidad máxima de 100. La matrícula debe ser única dentro de la sesión. Los datos solo viven en memoria durante la ejecución; el programa no usa base de datos ni guarda archivos.

## Abrir y ejecutar en IntelliJ IDEA
1. Abra IntelliJ IDEA y cree un proyecto **Java** con un JDK instalado (JDK 8 o posterior).
2. Copie `ValidadorExpedientesAlumnos.java` en la carpeta `src` del proyecto. Si IntelliJ pide agregar el archivo al proyecto, acepte.
3. Abra el archivo y seleccione **Run 'ValidadorExpedientesAlumnos.main()'** junto al método `main` (o clic derecho sobre el archivo y seleccione Run).
4. Escriba cada expediente en la consola de ejecución, una línea por alumno. Escriba `FIN` para cerrar y ver el resumen.

También se puede compilar desde una terminal ubicada en la carpeta del archivo: `javac ValidadorExpedientesAlumnos.java`; ejecutar con `java ValidadorExpedientesAlumnos`.

## Formato de entrada
`matrícula;nombre;AAAA-MM-DD;edad;promedio;activo;nivel`

Ejemplo: `A-1042;Ana López;2008-04-12;18;9.25;true;S`

- Matrícula: 4 a 20 letras, números o guiones; única durante la sesión.
- Nombre: texto de hasta 80 caracteres.
- Fecha: fecha válida con formato ISO `AAAA-MM-DD`, no futura.
- Edad: entero de 3 a 100 años inclusive.
- Promedio: número de 0 a 10 inclusive. Use punto decimal.
- Activo: `true` o `false`.
- Nivel: `P` (primaria), `S` (secundaria) o `U` (universidad).

## Tipos primitivos y estructuras
Los tamaños de los primitivos son los establecidos por Java. Los tamaños exactos de objetos y arreglos varían por JVM, arquitectura, cabeceras y alineación; por ello no se presenta una cifra fija para ellos.

| Tipo/estructura | Uso en el programa | Rango/precisión | Memoria/tamaño |
|---|---|---|---|
| `int` | Edad y contador de expedientes | −2,147,483,648 a 2,147,483,647 | 32 bits (4 bytes) |
| `double` | Promedio | IEEE 754 binario64; aprox. 15–16 dígitos decimales significativos | 64 bits (8 bytes) |
| `boolean` | Estado activo | `true` o `false` | Tamaño de almacenamiento depende de JVM; no fijado por la JLS |
| `char` | Nivel escolar P/S/U | Unidad UTF-16: 0 a 65,535 | 16 bits (2 bytes) |
| `String` | Matrícula y nombre | Secuencia de caracteres; matrícula 4–20 y nombre hasta 80 | Objeto de tamaño variable |
| `LocalDate` | Fecha de nacimiento | Fecha de calendario; no incluye hora ni zona horaria | Objeto; tamaño depende de JVM |
| `ExpedienteAlumno` | Entidad que agrupa los atributos del alumno | Contiene datos relacionados y validados | Objeto; tamaño depende de JVM |
| `ExpedienteAlumno[]` | Colección de expedientes | 100 posiciones (índices 0–99) | Arreglo de referencias más cabecera/alineación |

Los primitivos son adecuados para valores simples con rango conocido. La clase `ExpedienteAlumno` modela la entidad completa y agrupa campos de distintos tipos. El arreglo permite organizar registros en memoria y recorrerlos por índice.

## Reglas y flujo
1. Inicializa un arreglo de 100 expedientes y un contador en cero.
2. Lee líneas hasta recibir `FIN`, fin de entrada o alcanzar 100 expedientes válidos.
3. Divide cada línea en siete campos y rechaza los campos faltantes.
4. Verifica formato de matrícula, longitud del nombre, fecha, edad, promedio, estado y nivel.
5. Rechaza una matrícula ya registrada. Si todo es válido, crea un objeto y lo guarda en la siguiente posición libre.
6. Muestra el motivo de rechazo o confirma el expediente aceptado.
7. Al terminar, imprime el total y el listado de expedientes válidos.

La validación procesa siete campos por línea y siempre finaliza; la revisión de duplicados compara como máximo 100 matrículas. El ciclo de captura tiene una condición clara de terminación. Entrada: líneas de texto en el formato indicado. Salida: confirmación/error por línea y resumen al final.

## Casos de prueba
| Entrada | Resultado esperado |
|---|---|
| `A-1042;Ana López;2008-04-12;18;9.25;true;S` | Válido; se almacena el expediente |
| `B2044;Luis Pérez;2010-01-31;15;8.0;false;P` | Válido |
| `A-1042;Otra Persona;2007-02-03;19;7.5;true;U` (después del primero) | Inválido; matrícula duplicada |
| `X1;Ana López;2008-04-12;18;9.25;true;S` | Inválido; matrícula demasiado corta |
| `A-1043;;2008-04-12;18;9.25;true;S` | Inválido; falta el nombre |
| `A-1043;Ana;2008-02-30;18;9.25;true;S` | Inválido; fecha no válida |
| `A-1043;Ana;2030-01-01;18;9.25;true;S` | Inválido; fecha futura (si la fecha actual es anterior) |
| `A-1043;Ana;2008-04-12;2;9.25;true;S` | Inválido; edad fuera de rango |
| `A-1043;Ana;2008-04-12;18;10.5;true;S` | Inválido; promedio fuera de rango |
| `A-1043;Ana;2008-04-12;18;9.25;sí;S` | Inválido; estado debe ser true/false |
| `A-1043;Ana;2008-04-12;18;9.25;true;X` | Inválido; nivel no permitido |

## Resultados esperados al ejecutarlo
Para cada línea correcta aparece `VÁLIDO` y sus datos. Las líneas incorrectas muestran `INVÁLIDO` y el motivo. Al escribir `FIN`, aparece el resumen y el listado de los expedientes aceptados. Los datos no persisten después de cerrar el programa.
