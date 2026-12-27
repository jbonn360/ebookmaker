# Lightsail deployment

Use a Linux instance with Docker Engine and the Docker Compose plugin installed.
The 2 GB bundle is a starting point for light use. Monitor memory during PDF
processing and resize if needed.

1. Create a Lightsail Linux instance in a nearby region. Attach a static IP.
   Allow inbound TCP 80 and 443 in the Lightsail firewall. Restrict SSH (22)
   to your IP where possible. Do not open 3306 or 8080.
2. Point the domain's DNS A record to the static IP. Wait for DNS to resolve.
3. Clone the repository on the instance and install Docker and Compose using
   https://docs.docker.com/engine/install/ubuntu/ if using Ubuntu.
4. From the repository root, copy deployment/lightsail/.env.example to
   deployment/lightsail/.env. Set DOMAIN to your hostname and set two distinct
   random passwords. Keep this file private and out of Git.
5. Run the following from the repository root.

```sh
docker compose -f deployment/lightsail/compose.yaml up -d --build
docker compose -f deployment/lightsail/compose.yaml ps
docker compose -f deployment/lightsail/compose.yaml logs -f app caddy
```

Caddy obtains a certificate once DNS points to the instance and ports 80/443
are reachable. MariaDB is only reachable on the Compose network. Flyway runs
on app startup. Feedback, newsletter and donation integrations are disabled in
this initial configuration.

Back up the database to a separate location before relying on it. Do not run
`docker compose down -v` unless you intend to delete the database and Caddy
state. Set an AWS billing budget and monitor instance memory and CPU.

To deploy a new revision, pull the changes and repeat the up command. Back up
before schema changes. The first build needs internet access to Maven Central
and the container registry. Check your AWS account's active billing and
Lightsail charges before provisioning.
