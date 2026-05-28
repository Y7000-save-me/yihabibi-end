# YaHabibi deploy samples

These files are examples for a single Spring Boot node behind Nginx.

1. Copy `yahabibi-server-0.0.1-SNAPSHOT.jar` to `/opt/yahabibi/yahabibi-server.jar`.
2. Copy `yahabibi.env.example` to `/opt/yahabibi/yahabibi.env` and fill real secrets.
3. Install `yahabibi.service` into `/etc/systemd/system/`.
4. Install `nginx-yahabibi.conf` into your Nginx site config, issue the TLS certificate paths used in the sample, and reload Nginx.
5. Run `systemctl daemon-reload`, `systemctl enable --now yahabibi`, and reload Nginx.
