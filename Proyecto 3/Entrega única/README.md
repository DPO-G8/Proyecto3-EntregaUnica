# Club Deportivo Séneca - Proyecto 3

Aplicación de consola en Java para administrar el club: socios, tienda, cafetería, reservas, equipos, competencias y torneos internos. 

## Como ejecutarlo

Para cada tipo de usuario existe una propia consola. Cada una es una clase "main" en el paquete "consola":

Para entrar a la consola del socio se usa la clase "MainSocio".
Para entrar a la consola del empleado se usa la clase "MainEmpleado".
Para entrar a la consola del administrador se usa la clase "MainAdministrador".

En Eclipse se tiene que hacer clic derecho sobre la respectiva clase -> Run As -> Java Application

Cada consola pedira el login y contraseña con 3 intentos. Si entra con un usuario que no corresponde a esa determinada consola, esta le indicará que consola debe usar. 

## Usuarios de prueba existentes

| Login | Contraseña | Tipo | Consola |
|---|---|---|---|
| admin | 1234 | Administrador | MainAdministrador |
| entrenador1, entrenador2, entrenador3 | 1 | Entrenador | MainEmpleado (con opción de equipos, sesiones y partidos) |
| fisio1 | 1 | Fisioterapeuta | MainEmpleado |
| empleado1 | 1 | Empleado | MainEmpleado |
| ana, beto, cami | 123 | Socio | MainSocio |
| jugador1 a jugador8 | 1 | Socio | MainSocio |

## Datos

-"datos/" es la carpeta donde se carga y guarda toda la información del programa.
-"datos_prueba/" contiene un conjunto de datos de prueba que sirven para probar el funcionamiento del programa. 

## Pruebas

Las pruebas implementadas para JUnit estan en la carpeta "test/pruebas". Para correr estas mismas es necesario hacer clic derecho sobre la carpeta->run as -> JUnitTest.Cada prueba tiene en su nombre la historia que cumple y el caso de aceptación de la misma. Las pruebas se apoyan de carpetas temporales para evitar modificar los datos del programa.  
