# Étude REST / SOAP / GraphQL / gRPC

## Installation (Docker Desktop requis)
    docker compose up --build -d
- Client React : http://localhost:3000
- REST : http://localhost:8080/api/reservations
- SOAP : http://localhost:8080/ws (POST text/xml, pas de WSDL ; exemple d'enveloppe dans k6/test.js)
- GraphQL : http://localhost:4000
- gRPC : localhost:9090 (fichier api-java/src/main/proto/reservation.proto)

## Tests
    docker compose run --rm -e PROTO=grpc -e VUS=100 -e SIZE=10 k6
    bash run-tests.sh        # tous les scénarios (Git Bash sous Windows)
Specs de l'énoncé (machine avec au moins 4 vCPU / 8 Go pour Docker) : créer un fichier `.env` avec `CPUS=4` et `MEM=8g`.
Remise à zéro de la base : `docker compose down -v`.

## Limites pour le rapport
- REST, SOAP et gRPC partagent une seule application Java ; GraphQL tourne sur Node.
  L'écart GraphQL mesure donc aussi la différence entre Node et la JVM.
- Prévoir un échauffement de la JVM avant de mesurer.
- Non inclus : JWT/OAuth2, TLS, Prometheus/Grafana, Jaeger, ELK, Kubernetes, JMeter/Locust/Gatling, CI/CD.

    ## ScreenShots
  <img width="309" height="507" alt="image" src="https://github.com/user-attachments/assets/94afe6df-7cf2-4987-93dd-638d2d4013e9" />

