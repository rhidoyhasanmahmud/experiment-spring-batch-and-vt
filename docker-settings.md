
# Oracle Setup

```json
docker pull gvenzl/oracle-free:23-slim

docker run -d \
--name oracle-db \
-p 1521:1521 \
-e ORACLE_PASSWORD=oracle \
gvenzl/oracle-free:23-slim

docker rm -f oracle-db
docker run -d \
--name oracle-db \
-p 1521:1521 \
-e ORACLE_PASSWORD=oracle \
gvenzl/oracle-free:23-slim


docker start oracle-db
```