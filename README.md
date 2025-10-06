# Kafka Metrics Collector (Spring Boot)

Projeto Collector para coletar métricas de produtores Kafka distribuídos e exibir dashboard simples em Thymeleaf + Chart.js.

## Características
- Faz polling nos endpoints configurados (8 instâncias: 192.168.10.1..8)
- Mantém série temporal em memória (últimos ~300 pontos)
- Exibe dashboard com:
  - Latência média ao longo do tempo (linha)
  - Contadores de sucesso/erro (linha)
  - Lista de instâncias com opção de ver detalhes (últimos pontos)
- Poll padrão: 5s (configurável em `application.properties`)

## Como usar
1. Java 8 + Maven
2. Ajuste `src/main/resources/application.properties` se necessário
3. Rodar: `mvn spring-boot:run` ou empacotar com `mvn package`

Endpoints:
- Dashboard: `http://localhost:9000/`
- API snapshot (JSON): `http://localhost:9000/api/snapshot`

Observações:
- Este projeto é uma base leve. Em produção, considere:
  - Persistência (InfluxDB, Timescale, etc)
  - Autenticação entre produtor ↔ collector
  - Tratamento avançado de falhas e retries
  - Rate limiting e backoff para polling
