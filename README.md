# Java Virtual Threads Demo

A minimal Spring Boot project demonstrating Java virtual threads (Project Loom) with GraalVM native image compilation support.

## Requirements

- JDK 23 or 25 (LTS)
- Maven 3.8+
- GraalVM (for native image compilation)

## Features

- Spring Boot 3.3.5 with virtual threads enabled
- REST API endpoints demonstrating virtual threads
- Comparison between virtual threads and platform threads
- GraalVM native image support

## API Endpoints

### 1. Hello Endpoint
```bash
curl http://localhost:8080/api/hello
```
Returns a greeting with current thread information.

### 2. Thread Info
```bash
curl http://localhost:8080/api/thread-info
```
Returns detailed information about the current thread (name, whether it's virtual, thread ID).

### 3. Simulate Work
```bash
curl "http://localhost:8080/api/simulate-work?delayMs=100"
```
Simulates blocking work with a configurable delay. Shows thread information and actual duration.

### 4. Compare Threads
```bash
curl "http://localhost:8080/api/compare-threads?taskCount=100"
```
Compares performance between virtual threads and platform threads by running multiple concurrent tasks.

## Building and Running

### Run with Maven
```bash
mvn spring-boot:run
```

### Build JAR
```bash
mvn clean package
java -jar target/virtual-threads-demo-1.0.0.jar
```

### Build Native Image with GraalVM
```bash
mvn -Pnative native:compile
./target/virtual-threads-demo
```

## Virtual Threads Configuration

Virtual threads are enabled in two ways:

1. **Spring Boot Configuration** (`application.properties`):
```properties
spring.threads.virtual.enabled=true
```

2. **Tomcat Customization** (in `VirtualThreadsApplication.java`):
```java
@Bean
public TomcatProtocolHandlerCustomizer<?> protocolHandlerVirtualThreadExecutorCustomizer() {
    return protocolHandler -> {
        protocolHandler.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
    };
}
```

## Learning Resources

- [JEP 444: Virtual Threads](https://openjdk.org/jeps/444)
- [Spring Boot Virtual Threads Support](https://spring.io/blog/2022/10/11/embracing-virtual-threads)
- [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/)

## Project Structure

```
.
├── pom.xml
├── README.md
└── src
    └── main
        ├── java
        │   └── com
        │       └── example
        │           └── virtualthreads
        │               ├── VirtualThreadsApplication.java
        │               └── VirtualThreadsController.java
        └── resources
            └── application.properties
```

## Notes

- Virtual threads are lightweight threads that dramatically reduce the cost of creating and blocking threads
- This project requires no external services or databases
- The comparison endpoint demonstrates the performance benefits of virtual threads for I/O-bound workloads
