# Environment Preflight Report (ENV_REPORT.md)

## System Information
- **Operating System**: Microsoft Windows NT 10.0.26200.0 (Windows 11)
- **CPU Architecture**: AMD64
- **Active Shell**: PowerShell 5.1.26100.9711

## Preflight Checks & Actions Table

| Item | Required? | Initial Status / Found Version | Action Taken | Final Status / Version |
| :--- | :--- | :--- | :--- | :--- |
| **1. JDK 17+** | **Yes** (Mandatory) | Java 8 (`1.8.0_492`) & `javac` 1.8.0_492 (Insufficient) | Installed `EclipseAdoptium.Temurin.17.JDK` via `winget`; updated system `JAVA_HOME` and `PATH` | **PASSED**: OpenJDK `17.0.20.1`, `javac 17.0.20.1`, `JAVA_HOME: C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot\` |
| **2. Maven / Wrapper** | **Yes** (Wrapper required) | Global `mvn` missing, wrapper missing | Generated Maven wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.jar`) | **PASSED**: Maven Wrapper 3.3.2 with Maven 3.9.6 |
| **3. HTTP Client** | **Yes** | `curl 8.21.0 (Windows)` | None needed; already present | **PASSED**: `curl 8.21.0` |
| **4. Python 3** | Optional (for smoke.sh) | `Python 3.11.15` | None needed; already present | **PASSED**: `Python 3.11.15` |
| **5. Git** | Optional | `git version 2.54.0.windows.1` | None needed; already present | **PASSED**: `git 2.54.0` |
| **6. Docker** | Optional (for Docker verify) | `docker missing`, WSL not installed | Evaluated per Phase 0 rules: Docker Desktop requires WSL 2 / virtualization and a system reboot. Per instructions, Docker is marked not available to avoid loop. | **NOT AVAILABLE**: Manual action required by user if Docker testing desired (run `wsl --install`, reboot machine, install Docker Desktop) |
| **7. Network** | **Yes** | `repo.maven.apache.org:443` reachable | Tested TCP connection to port 443 | **PASSED**: Reachable (`TcpTestSucceeded : True`) |
| **8. Ports 8080 & 8081** | **Yes** | Both ports 8080 and 8081 free | Verified via `Get-NetTCPConnection` | **PASSED**: Both ports 8080 & 8081 are free |
| **9. Disk Space** | **Yes** (>= 2 GB) | Drive C: 37.7 GB free, Drive D: 173.1 GB free | Verified via `Get-PSDrive` | **PASSED**: Plenty of space (> 200 GB combined) |

## Summary
The mandatory JDK 17+ environment is fully installed and verified. Maven wrapper is provisioned. Network, ports, disk space, and HTTP clients are verified. Docker is marked "NOT AVAILABLE" due to missing WSL subsystem and reboot requirements; core build and verification will proceed using the native Spring Boot test and verification harness.
