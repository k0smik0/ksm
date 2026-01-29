# Changelog

All notable changes to the KSM (Kafka Streams Mandelbrot) project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [1.1-SNAPSHOT] - 2026-01-28

### Added

#### 🎨 UI Enhancements and Rendering Features
- **Multiple Color Palettes**: Added support for multiple rendering palettes with two initial options:
  - **Multicolor Gradient** (`SPECTRUM_INTERPOLATION`): Smooth color transitions across the spectrum
  - **Wave-based Rainbow** (`PHASE_SHIFTED_SINE_WAVES`): Dynamic phase-shifted sine wave color generation
- **Enriched User Interface**: Completely redesigned web interface with comprehensive Mandelbrot configuration controls:
  - **Focus Point Controls**: Real and imaginary coordinate inputs for precise positioning
  - **Zoom Configuration**: Magnification control with asymmetric viewport support
  - **Custom Viewport**: Independent left span, right span, and vertical span controls for asymmetric zoom
  - **Iteration Control**: Configurable max iterations / escape threshold parameter
  - **Palette Selector**: Dropdown menu for easy palette switching
  - **Resolution Controls**: Adjustable width and height for custom rendering sizes
  - **Real-time Feedback**: Live rendering preview with automatic updates every 500ms
  - **Performance Metrics**: Enhanced info table showing session ID, thread count, generation/calculation time, rendering time, and total time
- **Interactive Configuration Form**: Clean, organized form layout with labeled inputs and immediate visual feedback

#### Monitoring and Observability
- **Grafana Support**: Added Grafana configuration file (`containers/grafana.ini`) for comprehensive monitoring dashboards
- **Prometheus Integration**: Added Prometheus configuration (`containers/prometheus.yaml`) for metrics collection
- **JMX Monitoring**: Added JMX exporter configuration for Kafka monitoring (`containers/jmx-kafka.yaml`)
- **Docker Compose Template**: New template file for integrated stack with Kafka, KafkaUI, Prometheus, and Grafana (`docker-compose--kafka_kraft-kafkaui-prometheus-grafana.yaml.template`)

#### Code Architecture Improvements
- **AbstractKSMApplication**: New abstract base class for common application setup across all KSM services
- **KSMException**: New custom exception class for standardized error handling
- **GeneratorServiceImpl**: New implementation class separating service interface from implementation in ksm-generator
- **Startup Script**: Added `ksm-start.sh` shell script for simplified application startup

#### Refactoring
- **AbstractKSMStreamsConfigurer**: Renamed from `KSMStreamsConfigurer` to better represent its abstract nature (74% similarity retained)

### Changed

#### Dependency Updates
- **Spring Boot**: Downgraded from `3.5.9` to `3.5.6` for stability
- **Kafka**: Maintained at `4.0.0`
- **Lombok**: Now explicitly versioned at `1.18.32` (added to properties)
- **Jolokia Core**: Added version management at `1.7.2`
- **Maven Compiler Plugin**: Added version management at `3.11.0`

#### Configuration Changes
- **Service Ports**: 
  - ksm-provider: Changed from `8761` to `9989`
  - ksm-renderer: Changed from `8080` to `8083`
- **Configuration Files**: Updated `application.yml` files across all services (ksm-calculator, ksm-generator, ksm-provider, ksm-renderer)
- **Cloud Config**: Modified `application-common.yaml` in ksm-provider

#### Code Improvements
- **Service Layer Refactoring**: Generator service now follows interface-implementation pattern
- **Application Classes**: Updated all main application classes (KsmCalculatorApplication, KsmGeneratorApplication, KsmProviderApplication, KsmRendererApplication)
- **Stream Configurers**: Updated stream configuration classes across all modules
- **Common Configuration**: Enhanced `KSMConfiguration` and `Constants` in ksm-common module
- **POM Files**: Updated all module pom.xml files with better dependency management

#### Documentation
- **README.md**: Updated service ports and minor formatting improvements

### Removed
- **BigDecimalUtil**: Removed unused utility class from ksm-calculator (`ksm-calculator/src/main/java/net/iubris/ksm/calculator/color/BigDecimalUtil.java`)
- **Docker Compose File**: Removed obsolete `docker-compose-kafka_bitnami_kraft-kafkaui.yaml`
- **Cloud Config**: Removed `application-ksm.yml` from ksm-provider cloud config (consolidated into other config files)

### Fixed
- Port conflicts resolved by changing ksm-provider to port 9989
- Configuration standardization across all services

---

## [1.0-SNAPSHOT]

### Features
- Microservices-based Mandelbrot fractal generation using Kafka Streams
- Spring Cloud service discovery with Eureka
- Centralized configuration via Spring Cloud Config Server
- Four core services: ksm-provider, ksm-generator, ksm-calculator, ksm-renderer
- Session tracking with unique session IDs
- Log4j2 structured logging
- Spring Boot Admin monitoring
- Docker Compose support for containerized deployment
- Kafka topics for event-driven processing
- Proper encapsulation using Lombok
- Health checks and metrics endpoints

### Components
- **ksm-provider**: Service registry (Eureka), configuration server, and admin server
- **ksm-generator**: Generates Mandelbrot data points
- **ksm-calculator**: Calculates iterations using Kafka Streams
- **ksm-renderer**: Renders fractal images with timing metrics
- **ksm-common**: Shared DTOs and utilities

### Technology Stack
- Java 21
- Spring Boot 3.5.9
- Spring Cloud 2025.0.0
- Apache Kafka 4.0.0
- Lombok 1.18.32
- Log4j2
- Maven

---

## Summary of Changes from 1.0-SNAPSHOT to 1.1-SNAPSHOT

**Statistics**: 34 files changed, 2,028 insertions(+), 911 deletions(-)

**Key Improvements**:
1. 🎨 **Enhanced User Experience**: Multiple color palettes (Multicolor Gradient & Wave-based Rainbow) with enriched interactive UI featuring comprehensive Mandelbrot configuration controls
2. **Comprehensive Monitoring Stack**: Added Grafana + Prometheus + JMX for full observability
3. **Improved Code Architecture**: Abstract base classes and better separation of concerns
4. **Better Service Interface Pattern**: Generator service now follows interface/implementation pattern
5. **Enhanced Dependency Version Management**: Standardized Spring Boot version across all modules (3.5.6)
6. **Code Cleanup**: Removed unused code and obsolete configuration files
7. **Development Experience**: Added startup automation script and resolved port conflicts
8. **Flexible Rendering**: Asymmetric viewport support with customizable spans and magnification
