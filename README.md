# Kafka
## Para crear un topic en el contenedor
```bash
docker exec -it principal-kafka /opt/kafka/bin/kafka-topics.sh --create --topic principal-events --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```
## Para verificar qué topics existen en el contenedor
```bash
docker exec -it 09f824ab0ffc /opt/kafka/bin/kafka-topics.sh --list --bootstrap-server localhost:9092
```
# PostgreSQL
## Conectandonos al contenedor de PostgreSQL
```bah
docker exec -it principal-postgres  psql -U principal_user -d principal_seguimiento
```

# Realizando pruebas
## Enviando un paquete
```bash
curl -i -X POST http://localhost:8090/api/v1/principales/receive -H "Content-Type: application/json" -d '{"principalId": "PACK-1300","sender":"Pepe","recipient":"Sofía","origen":"La Paz","destino":"Santa Cruz"}'
```
## Verificando que se publicó en el broker de Kafka
```bash
docker exec -it principal-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic principal-events --from-beginning --formatter-property print.key=true --formatter-property key.separator=" | "
```
## Consumer group
```bahs
docker exec -it principal-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group seguimiento-service-group
```
## Cambiando el estado de un paquete (status)
```bash
curl -i -X POST http://localhost:8090/api/v1/principales/PACK-1300/status -H "Content-Type: application/json" -d '{"status": "CLASIFICADO","ubicacion": "Centro de clasificación de La Paz"}'
```
Podemos ejecutar el comando anterior cambiando el status a EN_TRANSITO, ENVIADO.
## Consultando el historial de un paquete
```bash
curl -i http://localhost:8091/api/v1/seguimiento/historial/PACK-1300
```
## Consultando el estado actual de un paquete
```bash
curl -i http://localhost:8091/api/v1/seguimiento/PACK-1300
```

## Realizando una consulta en la base de datos para verificar el estado actual y el historial
```bash
docker exec -it principal-postgres  psql -U principal_user -d principal_seguimiento
```
```sql
SELECT * FROM principal;
SELECT evento_id, principal_id, tipo_evento, status, ubicacion, fecha_suceso FROM principal_event ORDER BY fecha_suceso;
\q
```
## Consulta para verificar el estdo actual de un paquete
```bash
SELECT evento_id, principal_id, tipo_evento, status FROM principal_event WHERE principal_id = 'PACK-1300';
```
