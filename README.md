# Moto_XCMP_XNL_master
XCMP/XNL develop
Sending data through the radio wave.
Model Nmber ID 01
ESN transcation ID 03
SN Number ID 02
TextUpdate ID 14
Immediate Location Request ID 00 00 00 01
PowerLevel ID 05
May 25, 2019 connection establish
Fed 24, 2024 Adding mvn into porject  
Can be build and clean with the maven in Java 8  
## Build the Java app
### Prerequisites
- JDK 8 (per the Maven compiler settings)
- Maven 3+

### Build
```bash
mvn clean package
```

### Run (JavaFX)
```bash
mvn javafx:run
```
## Go-based interface
A lightweight Go web interface now mirrors the MotoTRBO XCMP controls for a fully Go-based UI experience.

### Run the Go UI
```bash
cd go-app
go run ./
```
Then open http://localhost:8080 in a browser.
