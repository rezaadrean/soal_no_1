# Soal no 1

Bangun layanan yang menerima data dari Kafka topic, melakukan manipulasi data, dan menulisnya kembali ke Kafka atau menyimpannya ke database.

Menggunakan tech stack:
Programming Language: Java 17;
Framework: Quarkus;
Dataset: Bebas;
Database: Bebas;

## Cara Jalanin

1) `docker compose up -d`
2) `mvn quarkus:dev`

3) Kirim contoh event:
   
   `bash ./scripts/produce-sample.sh` -> jalanin pake git bash
   
4) Lihat hasil:
   - Jika `app.sink=KAFKA`: consumer

   - `bash ./scripts/consume-enriched.sh`-> jalanin pake git bash
     
   - Jika `app.sink=DB`: cek tabel
     
     `docker exec -it pg psql -U app -d appdb -c "select * from order_events"`
## Ubah Sink (mau pake kafka atau db)
`app.sink=DB   # atau KAFKA`-> ada di application.properties

## Endpoint Test
- `GET http://localhost:8080/ping` → "ok"

## Build
```bash
mvn clean package
java -jar target/quarkus-app/quarkus-run.jar
```
