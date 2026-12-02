# Desplegar y probar la API de CuartoYa

La plantilla SAM configura API Gateway, Lambda, las diez tablas DynamoDB y un bucket S3 privado para fotos. La salida **ApiBaseUrl** entrega la URL de la etapa **dev**.

## 1. Conectar tu cuenta

Necesitas [AWS CLI v2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html), [AWS SAM CLI](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/install-sam-cli.html) y Node.js 22 o posterior.

Inicia sesión con el método de tu cuenta. Para AWS Academy, inicia el laboratorio y carga las credenciales temporales de **AWS Details** en el entorno de tu terminal. Incluye **AWS_ACCESS_KEY_ID**, **AWS_SECRET_ACCESS_KEY** y **AWS_SESSION_TOKEN**. Usa la región habilitada en tu laboratorio.

~~~powershell
aws sts get-caller-identity
sam --version
~~~

Si el laboratorio exige un rol de Lambda existente, identifica su ARN en IAM o en una Lambda que puedas administrar. Pásalo como **ExecutionRoleArn**. Consulta los permisos de ejecución en **RolLambda** dentro de la plantilla.

## 2. Desplegar

Abre PowerShell en esta carpeta. Ajusta la región y el ARN si corresponde. El despliegue puede consumir créditos.

~~~powershell
$region = 'us-east-1'
$stack = 'cuartoya-dev'
$executionRoleArn = ''
$sessionSecret = node -p "require('node:crypto').randomBytes(32).toString('hex')"

sam build
if ($LASTEXITCODE -ne 0) { throw 'No se pudo construir la API.' }

$params = @("SessionSecret=$sessionSecret")
if ($executionRoleArn) { $params += "ExecutionRoleArn=$executionRoleArn" }

sam deploy --stack-name $stack --region $region --resolve-s3 --capabilities CAPABILITY_IAM --confirm-changeset --parameter-overrides $params
if ($LASTEXITCODE -ne 0) { throw 'Revisa los eventos del stack en CloudFormation.' }

aws cloudformation describe-stacks --stack-name $stack --region $region --query 'Stacks[0].Outputs[].{Clave:OutputKey,Valor:OutputValue}' --output table
~~~

Guarda el secreto en un lugar privado para futuros despliegues. Cambiarlo invalida las sesiones. Si ya tienes un bucket de artefactos autorizado, puedes usar **--s3-bucket NOMBRE_DEL_BUCKET** en lugar de **--resolve-s3**. Ante **AccessDenied**, abre **Events** en CloudFormation para ver qué acción rechazó el laboratorio. [Guía de despliegue de AWS SAM](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/using-sam-cli-deploy.html).

## 3. Cargar datos y probar los endpoints

En la consola de Lambda, abre la función indicada en **LambdaName**. Ejecuta este evento desde **Test**. Puedes repetirlo si la carga se interrumpe.

~~~json
{"accion":"seed"}
~~~

Copia [pruebas.http](pruebas.http) como **pruebas.local.http** y cambia **base** por **ApiBaseUrl** sin la barra final. Ejecuta las peticiones una por una en un cliente HTTP compatible o copia el método, la URL, los encabezados y el JSON a Postman. Al registrarte o iniciar sesión, copia **data.token** y **data.id** a las variables correspondientes. El token dura 24 horas.

| Prueba | Resultado esperado |
| --- | --- |
| GET /health | 200 con estado ok |
| GET /habitaciones | 200 con cuatro anuncios tras cargar la demo |
| GET /habitaciones?precio_max=700 | Anuncios disponibles de hasta S/ 700 |
| Registro e inicio de sesión | 201 y 200, respectivamente, con ID y token |
| Publicación y edición propias | 201 al crear y 200 al consultar o editar |
| Guardar y consultar favoritos | El anuncio figura en la lista de la cuenta |
| Publicar sin token o editar el anuncio de otra cuenta | 401 y 403, respectivamente |
| POST /imagenes con un JPEG en base64 y token | 201 y data.url_imagen para abrir la foto |
| Mensajes, visitas y reseñas con una segunda cuenta | El arrendador ve el mensaje y puede confirmar la visita |

Para la prueba de fotos puedes copiar el resultado de **[Convert]::ToBase64String([IO.File]::ReadAllBytes('C:/ruta/foto.jpg'))** a **jpegBase64**. Usa un JPEG de prueba de hasta 3 MB.

Para diagnosticar fallos de la función, revisa CloudWatch Logs en **/aws/lambda/cuartoya-dev-api** si usaste el nombre de stack del ejemplo. Copia después **ApiBaseUrl** a **CUARTOYA_API_BASE_URL** y recompila. [Configuración de Android Studio](../CuartoYa/README.md).

## Pruebas locales

Usa **npm ci** y **npm test**. Las pruebas usan credenciales ficticias. Para incluir persistencia, inicia DynamoDB Local en memoria y apunta al puerto en que se está ejecutando. [DynamoDB Local](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBLocal.DownloadingAndRunning.html).

~~~powershell
$env:DYNAMODB_ENDPOINT = 'http://127.0.0.1:8000'
npm test
Remove-Item Env:DYNAMODB_ENDPOINT
~~~

**peru.geojson** contiene un límite aproximado para validar coordenadas dentro de Perú. [Datos de Natural Earth v5.1.2](https://github.com/nvkelso/natural-earth-vector/blob/v5.1.2/geojson/ne_50m_admin_0_countries.geojson).
