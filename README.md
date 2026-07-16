# UTN GolMundial 2026 — Frontend Público (JSF)

Frontend público del proyecto **UTN GolMundial 2026**. Implementado con **JSF
(Jakarta Faces) + PrimeFaces**, pensado para desplegarse sobre **WildFly en
Linux**, consumiendo dos APIs REST (Servicio de Estadísticas y Servicio
UTNGolCoin) vía JSON.

Cubre los requisitos funcionales del frontend público del SRS: RF04-RF09,
RF13-RF22 y RF26 (calendario, posiciones, estadísticas, predicciones 1X2,
billetera, ranking, e invitados sin registro).

## 1. Estado actual: modo simulado (mock)

Como las APIs (Servicio de Estadísticas y Servicio UTNGolCoin) todavía no
están desplegadas, el frontend arranca en **modo mock**
(`api.modoMock = true` en `web.xml`): toda la data (48 selecciones, 12
grupos, 104 partidos, billeteras, predicciones, ranking) es simulada en
memoria por `MockDataGenerator` y las clases `*ApiClientMock`, con la
**misma forma** que devolverá la API real.

Esto permite programar, navegar y demostrar el frontend completo sin
depender de que el backend esté listo.

### Cómo conectar la API real

Cuando el Servicio de Estadísticas y el Servicio UTNGolCoin estén
desplegados, **no hay que tocar ningún Managed Bean ni vista**. Solo:

1. En `src/main/webapp/WEB-INF/web.xml`, cambiar:
   ```xml
   <context-param>
       <param-name>api.modoMock</param-name>
       <param-value>false</param-value>
   </context-param>
   <context-param>
       <param-name>api.estadisticas.baseUrl</param-name>
       <param-value>http://<host-real>:<puerto>/estadisticas-api/api</param-value>
   </context-param>
   <context-param>
       <param-name>api.golcoin.baseUrl</param-name>
       <param-value>http://<host-real>:<puerto>/golcoin-api/api</param-value>
   </context-param>
   ```
   O, sin recompilar, exportar variables de entorno antes de arrancar WildFly:
   ```bash
   export API_MODO_MOCK=false
   export API_ESTADISTICAS_URL=http://localhost:8081/estadisticas-api/api
   export API_GOLCOIN_URL=http://localhost:8082/golcoin-api/api
   ```
2. Verificar que los endpoints coincidan con los definidos en
   `EstadisticasApiClientRest` y `UtnGolCoinApiClientRest` (o ajustarlos ahí
   si el equipo de backend definió otras rutas).
3. Autenticación: el frontend guarda el JWT devuelto por
   `/auth/login` en `SesionUsuario`. Falta agregar el header
   `Authorization: Bearer <token>` en las llamadas protegidas de
   `EstadisticasApiClientRest` / `UtnGolCoinApiClientRest` una vez que el
   backend confirme el esquema de seguridad (JAX-RS filter / `SecurityContext`).

## 2. Estructura del proyecto

```
src/main/java/ec/edu/utn/golmundial/publico/
 ├── model/     Entidades del dominio (Partido, Seleccion, Grupo, Prediccion, Billetera...)
 ├── dto/       Objetos de request/response hacia las APIs (login, registro, predicción)
 ├── service/   Interfaces EstadisticasApiClient y UtnGolCoinApiClient
 │   └── impl/  Implementaciones *Mock (simulada) y *Rest (real, vía Jakarta REST Client)
 ├── config/    ApiConfig (resuelve URLs) y ApiClientProducer (CDI: elige Mock o Rest)
 ├── bean/      Managed Beans JSF (@Named) por pantalla: Autenticacion, Calendario,
 │              Posiciones, Estadisticas, Predicciones, Billetera, Ranking, SesionUsuario
 └── util/      MockDataGenerator (datos simulados del torneo)

src/main/webapp/
 ├── WEB-INF/templates/layout.xhtml   Plantilla con navegación y tema mundialista
 ├── resources/css/mundial-theme.css  Tema visual (verde cancha + dorado)
 ├── index.xhtml, login.xhtml, registro.xhtml
 ├── calendario.xhtml, posiciones.xhtml, estadisticas.xhtml
 ├── predicciones.xhtml, billetera.xhtml, ranking.xhtml
 └── error.xhtml
```

## 3. Compilar y empaquetar (Linux)

Requisitos: JDK 17+ (probado con JDK 25) y Maven 3.9+.

```bash
mvn clean package
```

Esto genera `target/golmundial-publico.war`.

> **Nota sobre JDK 25:** el proyecto compila con `--release 17` (nivel de
> bytecode 17) aunque uses el JDK 25 instalado, porque es lo mínimo que pide
> Jakarta EE 10. Ya está configurado con Lombok `1.18.42+` (primera versión
> con soporte completo de JDK 25) y con `<proc>full</proc>` en el
> `maven-compiler-plugin`, porque desde JDK 23 `javac` dejó de ejecutar
> annotation processors (como Lombok) por defecto. Si usás un JDK 25 más
> nuevo que 1.18.42 y ves errores de Lombok, subí la versión en
> `<lombok.version>` del `pom.xml`.

## 4. Desplegar en WildFly (Linux)

```bash
# 1. Descargar y descomprimir WildFly (si no está instalado)
wget https://github.com/wildfly/wildfly/releases/download/30.0.1.Final/wildfly-30.0.1.Final.tar.gz
tar xzf wildfly-30.0.1.Final.tar.gz
export WILDFLY_HOME=$(pwd)/wildfly-30.0.1.Final

# 2. Copiar el WAR generado
cp target/golmundial-publico.war $WILDFLY_HOME/standalone/deployments/

# 3. Arrancar el servidor
$WILDFLY_HOME/bin/standalone.sh -b 0.0.0.0
```

> **Si vas a ejecutar el servidor con JDK 25:** usá WildFly **39 o 40**
> (2026) en vez de la 30.0.1 — son las primeras versiones que el equipo de
> WildFly probó y confirmó que "corren bien" sobre Java SE 25. Descargalas
> desde https://www.wildfly.org/downloads/ y apuntá `JAVA_HOME` al JDK 25
> antes de arrancar:
> ```bash
> export JAVA_HOME=/ruta/a/tu/jdk-25
> export PATH=$JAVA_HOME/bin:$PATH
> $WILDFLY_HOME/bin/standalone.sh -b 0.0.0.0
> ```
> Con WildFly 30 sobre JDK 25 el servidor probablemente arranque igual (Java
> es compatible hacia adelante en la mayoría de los casos), pero no es una
> combinación certificada por el proyecto WildFly.

La aplicación queda disponible en:
`http://<ip-del-servidor>:8080/golmundial-publico/`

Para producción, cambiar en `web.xml`:
```xml
<context-param>
    <param-name>jakarta.faces.PROJECT_STAGE</param-name>
    <param-value>Production</param-value>
</context-param>
```

## 5. Notas de arquitectura

* Ningún bean accede a base de datos: **todo** pasa por `EstadisticasApiClient`
  / `UtnGolCoinApiClient` (regla de arquitectura #5 del SRS: comunicación
  exclusivamente vía REST/JSON, ningún frontend accede directo a datos).
* Los managed beans son `@ViewScoped` (viven mientras el usuario está en esa
  página) salvo `SesionUsuario`, que es `@SessionScoped` para mantener el
  login mientras dura la sesión del usuario.
* Un usuario sin sesión se trata como **invitado** (RF26): puede ver
  calendario, posiciones y estadísticas, pero las páginas de predicciones y
  billetera lo redirigen a registrarse / iniciar sesión.
