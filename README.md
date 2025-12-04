# 🏋️ Fitness Microservices Application - Complete Learning Notes

> **📚 Purpose**: These are comprehensive learning notes covering every aspect of building a production-grade microservices application from scratch. Use this as a study guide to understand microservices architecture, Spring Cloud ecosystem, React frontend, OAuth2 security, event-driven architecture, and more.

---

## 📋 Table of Contents

### Part 1: Fundamentals & Architecture
- [What Are Microservices?](#what-are-microservices)
- [Why Microservices Architecture?](#why-microservices-architecture)
- [Architecture Overview](#architecture-overview)
- [Design Patterns Used](#design-patterns-used)

### Part 2: Core Concepts & Technologies
- [Technology Stack Deep Dive](#technology-stack-deep-dive)
- [Service Discovery Pattern](#service-discovery-pattern)
- [API Gateway Pattern](#api-gateway-pattern)
- [Externalized Configuration](#externalized-configuration)
- [Event-Driven Architecture](#event-driven-architecture)
- [OAuth2 & JWT Security](#oauth2--jwt-security)

### Part 3: Backend Services Implementation
- [Eureka Service Discovery](#1-eureka-service-discovery-port-8761)
- [Config Server](#2-config-server-port-8808)
- [API Gateway Service](#3-api-gateway-port-9901)
- [User Service](#4-user-service-port-9091)
- [Activity Service](#5-activity-service-port-8081)
- [AI Service](#6-ai-service-port-8087)

### Part 4: Frontend Application
- [React Application Architecture](#7-frontend-application-port-5173)
- [State Management](#state-management-with-redux)
- [OAuth2 PKCE Flow](#oauth2-pkce-authentication-flow)
- [HTTP Client Configuration](#http-client-with-axios)

### Part 5: Data & Infrastructure
- [Database Design](#database-design--schemas)
- [Message Broker (Kafka)](#apache-kafka-event-streaming)
- [API Endpoints](#complete-api-reference)

### Part 6: Setup & Deployment
- [Local Environment Setup](#local-environment-setup)
- [Running the Application](#running-the-application)
- [Testing & Verification](#testing--verification)

---

## 🎯 What Are Microservices?

### Definition
**Microservices** is an architectural style where an application is built as a collection of small, autonomous services that:
- ✅ Run in their own process
- ✅ Communicate via lightweight protocols (HTTP/REST, messaging)
- ✅ Are independently deployable
- ✅ Are organized around business capabilities
- ✅ Can use different programming languages
- ✅ Can use different data storage technologies

### Traditional Monolith vs Microservices

#### **Monolithic Application**:
```
┌─────────────────────────────────────┐
│      Single Deployable Unit         │
│  ┌────────────────────────────────┐ │
│  │   Presentation Layer (UI)      │ │
│  ├────────────────────────────────┤ │
│  │   Business Logic Layer         │ │
│  │   - User Management            │ │
│  │   - Activity Tracking          │ │
│  │   - AI Recommendations         │ │
│  ├────────────────────────────────┤ │
│  │   Data Access Layer (DAO)      │ │
│  └────────────────────────────────┘ │
│              ↓                      │
│      Single Shared Database         │
└─────────────────────────────────────┘
```

**Problems with Monolith**:
- ❌ **Single Point of Failure**: One bug crashes entire app
- ❌ **Scaling Issues**: Must scale entire app, can't scale just AI module
- ❌ **Technology Lock-in**: Stuck with one tech stack
- ❌ **Development Bottlenecks**: Teams stepping on each other's toes
- ❌ **Deployment Risk**: Small change requires full redeployment
- ❌ **Long Build Times**: Large codebase takes forever to compile

#### **Microservices Architecture**:
```
┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
│   User   │  │ Activity │  │    AI    │  │ Gateway  │
│ Service  │  │ Service  │  │ Service  │  │ Service  │
│ (Java)   │  │ (Java)   │  │(Java+AI) │  │ (Java)   │
└────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘
     │             │             │             │
  ┌──┴──┐       ┌──┴──┐       ┌──┴──┐         │
  │ SQL │       │NoSQL│       │NoSQL│         │
  └─────┘       └─────┘       └─────┘         │
Independent databases              Service discovers others
```

**Benefits**:
- ✅ **Independent Deployment**: Deploy AI service without touching User service
- ✅ **Technology Freedom**: Use PostgreSQL for users, MongoDB for activities
- ✅ **Fault Isolation**: AI service crash doesn't affect activity tracking
- ✅ **Scalability**: Scale only the services that need it
- ✅ **Team Autonomy**: Different teams own different services
- ✅ **Faster Development**: Smaller codebases, faster builds

---

## 💡 Why Microservices Architecture?

### Real-World Scenarios from Our Application

#### Scenario 1: **Black Friday Traffic Spike**
```
Problem: 10x increase in activity tracking, but normal user registration

Monolith Solution: Scale entire application (10x cost)
Microservices Solution: Scale only Activity Service (2x cost)
```

#### Scenario 2: **AI Model Update**
```
Problem: Need to deploy new Gemini AI integration

Monolith: Deploy entire app, risk breaking everything
Microservices: Deploy only AI Service, zero risk to other features
```

#### Scenario 3: **Database Performance**
```
User Service needs: ACID transactions, complex joins → PostgreSQL
Activity Service needs: High writes, flexible schema → MongoDB
AI Service needs: Fast document storage → MongoDB

Monolith: Choose one database, compromise
Microservices: Use best database for each service
```

### Challenges We Solve

| Challenge | Without Microservices | Our Solution |
|-----------|----------------------|--------------|
| **Service Discovery** | Hardcoded IPs, config nightmare | ✅ Eureka Server |
| **Configuration Management** | Duplicate configs everywhere | ✅ Config Server |
| **Single Entry Point** | Clients call 10 different URLs | ✅ API Gateway |
| **Security** | Implement auth in each service | ✅ Gateway handles JWT |
| **Data Consistency** | Distributed transactions complex | ✅ Event-driven (Kafka) |
| **Monitoring** | What's running? What's down? | ✅ Eureka Dashboard |

---

## 🏗️ Architecture Overview

### Complete System Architecture

```
┌───────────────────────────────────────────────────────────────────────┐
│                        FRONTEND LAYER                                 │
│                     React SPA (Port: 5173)                            │
│                                                                       │
│  ┌─────────────┐  ┌──────────────┐  ┌───────────────┐              │
│  │ Activity    │  │  Activity    │  │   Activity    │              │
│  │ Form        │  │  List        │  │   Detail      │              │
│  └─────────────┘  └──────────────┘  └───────────────┘              │
│                                                                       │
│  Redux State: { user, token, userId }                                │
│  OAuth2 PKCE Flow with Keycloak                                      │
└─────────────────────────────┬─────────────────────────────────────────┘
                              │
                              │ HTTP REST + JWT Bearer Token
                              │
                              ▼
┌───────────────────────────────────────────────────────────────────────┐
│                    INFRASTRUCTURE LAYER                               │
│                                                                       │
│  ┌────────────────────────────────────────────────────────┐          │
│  │         API GATEWAY (Spring Cloud Gateway)             │          │
│  │                   Port: 9901                           │          │
│  │                                                        │          │
│  │  Responsibilities:                                     │          │
│  │  • Routes: /api/users/** → USER-SERVICE               │          │
│  │           /api/activities/** → ACTIVITY-SERVICE       │          │
│  │           /api/recommendations/** → AI-SERVICE        │          │
│  │  • OAuth2 Resource Server (JWT validation)            │          │
│  │  • Extracts user ID from JWT → X-User-ID header       │          │
│  │  • Load balancing via Eureka discovery                │          │
│  │  • CORS configuration                                 │          │
│  └────────────────────────────────────────────────────────┘          │
│                                                                       │
│  ┌───────────────────────┐  ┌──────────────────────────┐            │
│  │ EUREKA SERVER         │  │  CONFIG SERVER           │            │
│  │ Port: 8761            │  │  Port: 8808              │            │
│  │                       │  │                          │            │
│  │ • Service Registry    │  │ • Centralized Config     │            │
│  │ • Health Monitoring   │  │ • Native File System     │            │
│  │ • Load Balancing      │  │ • Per-service YAML       │            │
│  └───────────────────────┘  └──────────────────────────┘            │
│                                                                       │
│  ┌─────────────────────────────────────────────────────┐             │
│  │         KEYCLOAK (Identity Provider)                │             │
│  │                Port: 8181                           │             │
│  │                                                     │             │
│  │  Realm: fitness-app                                 │             │
│  │  Client: oauth2-pkce-client                         │             │
│  │  OAuth2 Flows: Authorization Code + PKCE           │             │
│  │  JWT Token Generation & Validation                 │             │
│  └─────────────────────────────────────────────────────┘             │
└───────────────────────────────────────────────────────────────────────┘
                              │
                              │ Service Discovery + Routing
                              ▼
┌───────────────────────────────────────────────────────────────────────┐
│                     BUSINESS SERVICES LAYER                           │
│                                                                       │
│  ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐   │
│  │  USER SERVICE    │  │ ACTIVITY SERVICE │  │   AI SERVICE     │   │
│  │   Port: 9091     │  │   Port: 8081     │  │   Port: 8087     │   │
│  │                  │  │                  │  │                  │   │
│  │  • Registration  │  │  • Track Activity│  │  • Gemini AI     │   │
│  │  • User Profile  │  │  • Get History   │  │  • Generate Rec  │   │
│  │  • Validation    │◄─┤  • Kafka Produce │  │  • Kafka Consume │   │
│  │                  │  │                  │  │                  │   │
│  │  Technologies:   │  │  Technologies:   │  │  Technologies:   │   │
│  │  • Spring Boot   │  │  • Spring Boot   │  │  • Spring Boot   │   │
│  │  • Spring Data   │  │  • Spring Data   │  │  • Spring Data   │   │
│  │    JPA           │  │    MongoDB       │  │    MongoDB       │   │
│  │  • Eureka Client │  │  • Kafka Producer│  │  • Kafka Consumer│   │
│  │                  │  │  • WebClient     │  │  • WebClient     │   │
│  │                  │  │  • Eureka Client │  │  • Eureka Client │   │
│  └────────┬─────────┘  └────────┬─────────┘  └────────┬─────────┘   │
│           │                     │                     │             │
│           ▼                     ▼                     ▼             │
│  ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐   │
│  │   PostgreSQL     │  │    MongoDB       │  │    MongoDB       │   │
│  │   Port: 5432     │  │   Port: 27017    │  │   Port: 27017    │   │
│  │                  │  │                  │  │                  │   │
│  │  DB: fitness-    │  │  DB: Activity    │  │  DB: aiservice   │   │
│  │      userservice │  │      Service     │  │      -db         │   │
│  │                  │  │                  │  │                  │   │
│  │  Table: users    │  │  Collection:     │  │  Collection:     │   │
│  │                  │  │  Activities      │  │  Recommendations │   │
│  └──────────────────┘  └──────────────────┘  └──────────────────┘   │
└───────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌───────────────────────────────────────────────────────────────────────┐
│                    MESSAGE BROKER LAYER                               │
│                                                                       │
│  ┌─────────────────────────────────────────────────────────┐         │
│  │         APACHE KAFKA (Event Streaming Platform)         │         │
│  │                   Port: 9092                            │         │
│  │                                                         │         │
│  │  Topic: activity-event                                  │         │
│  │                                                         │         │
│  │  Producer: Activity Service                             │         │
│  │  Consumer: AI Service (group: activity-processor-group) │         │
│  │                                                         │         │
│  │  Message Flow:                                          │         │
│  │  1. User tracks activity → Activity Service             │         │
│  │  2. Activity saved to MongoDB                           │         │
│  │  3. Event published to Kafka                            │         │
│  │  4. AI Service consumes event                           │         │
│  │  5. Calls Gemini AI for recommendation                  │         │
│  │  6. Saves recommendation to MongoDB                     │         │
│  └─────────────────────────────────────────────────────────┘         │
└───────────────────────────────────────────────────────────────────────┘
```

### Communication Patterns

#### 1. **Synchronous Communication** (Request-Response)
```
Frontend → Gateway → Service → Response
         (REST API)
```
**Use Cases**:
- User registration (need immediate response)
- Fetch activity list (client waits for data)
- Get user profile (blocking operation)

**Technology**: HTTP/REST with JSON

#### 2. **Asynchronous Communication** (Fire-and-Forget)
```
Activity Service → Kafka → AI Service
                (Event)
```
**Use Cases**:
- AI recommendation generation (can happen later)
- Analytics processing (non-blocking)
- Email notifications (eventual consistency)

**Technology**: Apache Kafka (Event Streaming)

#### 3. **Service-to-Service Communication** (Internal)
```
Activity Service → User Service (validate user)
                 (WebClient)
```
**Use Cases**:
- Validate user exists before saving activity
- Check permissions
- Fetch reference data

**Technology**: Spring WebClient with Eureka discovery

---

## 🛠️ Technology Stack Deep Dive

### Backend Technologies

#### 1. **Java 17** - Modern Java Features

**Why Java for Microservices?**
- ✅ Platform independence (Write once, run anywhere - JVM)
- ✅ Rich ecosystem (Spring, Hibernate, thousands of libraries)
- ✅ Strong typing (Catch errors at compile time)
- ✅ Enterprise-grade (Battle-tested in production)
- ✅ Excellent tooling (IntelliJ IDEA, Eclipse)

**Java 17 Features We Use**:

```java
// 1. Records (Immutable Data Classes)
public record ActivityRequest(
    String userId,
    ActivityType type,
    Integer duration,
    Integer caloriesBurn
) {}

// Instead of 50 lines of boilerplate code!

// 2. var keyword (Type Inference)
var userList = userRepository.findAll();  // Compiler infers List<User>
var response = restTemplate.getForObject(url, String.class);

// 3. Text Blocks (Multi-line Strings)
String json = """
    {
        "name": "John",
        "age": 30
    }
    """;

// 4. Stream API (Functional Programming)
List<String> activeUsers = users.stream()
    .filter(user -> user.isActive())
    .map(User::getEmail)
    .collect(Collectors.toList());

// 5. Optional (Null Safety)
Optional<User> user = userRepository.findById(id);
user.ifPresent(u -> System.out.println(u.getName()));
String email = user.map(User::getEmail).orElse("unknown");
```

#### 2. **Spring Boot 3.x** - Application Framework

**What is Spring Boot?**
Spring Boot is an opinionated framework that makes it easy to create production-ready Spring applications with minimal configuration.

**Core Concepts**:

**a) Dependency Injection (DI) / Inversion of Control (IoC)**
```java
// Without DI (Tight Coupling)
public class ActivityService {
    private ActivityRepository repo = new ActivityRepository();  // ❌ Hard to test
}

// With DI (Loose Coupling)
@Service
public class ActivityService {
    private final ActivityRepository repo;  // ✅ Easy to mock in tests
    
    @Autowired  // Optional with constructor injection
    public ActivityService(ActivityRepository repo) {
        this.repo = repo;
    }
}
```

**b) Auto-Configuration**
```java
// Just add dependency → Spring Boot auto-configures
// Add spring-boot-starter-data-jpa → DataSource, EntityManager configured
// Add spring-boot-starter-web → Tomcat, DispatcherServlet configured
```

**c) Embedded Server**
```java
// No need for external Tomcat
// Run: java -jar myapp.jar → Server starts!
```

**Key Annotations**:

```java
// Application Entry Point
@SpringBootApplication  // = @Configuration + @EnableAutoConfiguration + @ComponentScan
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}

// Layers
@RestController  // REST API endpoints (combines @Controller + @ResponseBody)
@Service         // Business logic layer
@Repository      // Data access layer
@Component       // Generic Spring-managed bean

// Mapping
@GetMapping("/users")           // HTTP GET
@PostMapping("/users")          // HTTP POST
@PutMapping("/users/{id}")      // HTTP PUT
@DeleteMapping("/users/{id}")   // HTTP DELETE

// Request Handling
@PathVariable String id         // URL parameter: /users/{id}
@RequestParam String name       // Query parameter: /users?name=John
@RequestBody User user          // Request body (JSON → Object)
@RequestHeader("X-User-ID")     // HTTP header

// Response
return ResponseEntity.ok(user);           // 200 OK
return ResponseEntity.created(uri).build(); // 201 Created
return ResponseEntity.notFound().build();   // 404 Not Found
```

#### 3. **Spring Cloud** - Microservices Toolkit

**What is Spring Cloud?**
A suite of tools for building and managing microservices.

**Components**:

| Component | Purpose | Port in Our App |
|-----------|---------|----------------|
| **Netflix Eureka** | Service Discovery | 8761 |
| **Spring Cloud Config** | Centralized Configuration | 8808 |
| **Spring Cloud Gateway** | API Gateway | 9901 |
| **Spring Cloud LoadBalancer** | Client-side Load Balancing | N/A |

**Eureka Service Discovery**:
```java
// Server Side
@EnableEurekaServer
@SpringBootApplication
public class EurekaServerApplication {
    // Runs service registry
}

// Client Side (Each Microservice)
@EnableEurekaClient  // or @EnableDiscoveryClient
@SpringBootApplication
public class UserServiceApplication {
    // Auto-registers with Eureka on startup
}

// Configuration
eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/  # Where to register
  instance:
    instance-id: ${spring.application.name}:${server.port}
```

**Spring Cloud Config**:
```java
// Config Server
@EnableConfigServer
@SpringBootApplication
public class ConfigServerApplication {}

// Client (Microservice)
spring:
  config:
    import: optional:configserver:http://localhost:8808
  application:
    name: user-service  # Looks for user-service.yml in config server
```

**Spring Cloud Gateway**:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://USER-SERVICE  # lb = load balanced via Eureka
          predicates:
            - Path=/api/users/**  # Route /api/users/** to USER-SERVICE
          filters:
            - StripPrefix=1       # Remove /api from path
```

#### 4. **Spring Security** - Security Framework

**OAuth2 Resource Server Configuration**:
```java
@Configuration
@EnableWebFluxSecurity  // For reactive (WebFlux)
public class SecurityConfig {
    
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .authorizeExchange()
                .pathMatchers("/api/users/register").permitAll()  // Public
                .anyExchange().authenticated()                     // Protected
            .and()
            .oauth2ResourceServer()
                .jwt();  // Validate JWT tokens
        
        return http.build();
    }
}
```

**JWT Token Flow**:
```
1. User logs in → Keycloak issues JWT token
2. Frontend stores token
3. Frontend sends: Authorization: Bearer <token>
4. Gateway validates token with Keycloak
5. Gateway extracts claims (userId, email, roles)
6. Gateway adds X-User-ID header
7. Downstream services use X-User-ID
```

**JWT Structure**:
```
Header.Payload.Signature

{
  "alg": "RS256",      // Algorithm
  "typ": "JWT"
}
.
{
  "sub": "user-123",   // Subject (user ID)
  "email": "john@example.com",
  "roles": ["USER"],
  "exp": 1640000000    // Expiration
}
.
<signature>
```

#### 5. **Spring Data JPA** (User Service)

**What is JPA?**
Java Persistence API - ORM (Object-Relational Mapping) specification.

**Entity Mapping**:
```java
@Entity                              // Maps to database table
@Table(name = "users")               // Table name (optional)
public class User {
    
    @Id                              // Primary key
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "first_name")     // Column name mapping
    private String firstName;
    
    @Enumerated(EnumType.STRING)     // Store enum as string
    private UserRole role;
    
    @CreationTimestamp               // Auto-set on insert
    private LocalDateTime createdAt;
    
    @UpdateTimestamp                 // Auto-update on save
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "user")    // Relationship
    private List<Activity> activities;
}
```

**Repository Pattern**:
```java
// Interface only - no implementation needed!
public interface UserRepository extends JpaRepository<User, String> {
    
    // Method name → SQL query (Spring Data magic)
    Optional<User> findByEmail(String email);
    // SELECT * FROM users WHERE email = ?
    
    List<User> findByRole(UserRole role);
    // SELECT * FROM users WHERE role = ?
    
    Boolean existsByEmail(String email);
    // SELECT COUNT(*) > 0 FROM users WHERE email = ?
    
    @Query("SELECT u FROM User u WHERE u.createdAt > :date")
    List<User> findRecentUsers(@Param("date") LocalDateTime date);
    // Custom JPQL query
}
```

**Service Layer**:
```java
@Service
@AllArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    
    public UserResponse register(RegisterRequest request) {
        // Check if email exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException();
        }
        
        // Create user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // Save (INSERT or UPDATE based on ID)
        User saved = userRepository.save(user);
        
        return mapToResponse(saved);
    }
}
```

#### 6. **Spring Data MongoDB** (Activity & AI Services)

**Why MongoDB for Activities?**
- ✅ Flexible schema (activities have different metrics)
- ✅ High write throughput (many activity logs)
- ✅ JSON-like documents (natural fit for REST API)
- ✅ Horizontal scaling (sharding)

**Document Mapping**:
```java
@Document(collection = "Activities")  // MongoDB collection
@Data
@Builder
public class Activity {
    
    @Id                               // MongoDB ObjectId
    private String id;
    
    private String userId;
    
    @Field("activity_type")           // Custom field name
    private ActivityType type;
    
    private Integer duration;
    private Integer caloriesBurn;
    
    @Field("metrics")                 // Embedded document
    private Map<String, Object> additionalMetrics;  // Flexible schema!
    
    @CreatedDate                      // Auto-populated by Spring Data
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

**Repository**:
```java
public interface ActivityRepository extends MongoRepository<Activity, String> {
    
    List<Activity> findByUserId(String userId);
    // db.Activities.find({ userId: "..." })
    
    List<Activity> findByTypeAndUserId(ActivityType type, String userId);
    // db.Activities.find({ type: "RUNNING", userId: "..." })
    
    @Query("{ 'userId': ?0, 'createdAt': { $gte: ?1 } }")
    List<Activity> findRecentActivities(String userId, LocalDateTime since);
    // Custom MongoDB query
}
```

**MongoDB vs SQL**:
```
SQL (PostgreSQL):
┌─────┬──────────┬──────────┬──────┐
│ id  │  email   │ password │ role │
├─────┼──────────┼──────────┼──────┤
│ 123 │ john@... │ hashed   │ USER │
└─────┴──────────┴──────────┴──────┘

MongoDB:
{
  "_id": ObjectId("507f1f77bcf86cd799439011"),
  "userId": "123",
  "type": "RUNNING",
  "duration": 30,
  "caloriesBurn": 250,
  "additionalMetrics": {
    "distance": 5.2,
    "pace": 6.0,
    "heartRate": [120, 135, 140, 138],  // Array!
    "route": {                          // Nested object!
      "start": { "lat": 40.7, "lng": -74.0 },
      "end": { "lat": 40.8, "lng": -74.1 }
    }
  },
  "createdAt": ISODate("2023-12-04T10:30:00Z")
}
```

#### 7. **Apache Kafka** - Event Streaming Platform

**What is Kafka?**
Distributed messaging system for building real-time data pipelines.

**Core Concepts**:

```
┌─────────────────────────────────────────────────────┐
│                  KAFKA CLUSTER                      │
│                                                     │
│  Topic: activity-event (3 partitions)              │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐         │
│  │ Part 0   │  │ Part 1   │  │ Part 2   │         │
│  │ [M1, M2] │  │ [M3, M4] │  │ [M5, M6] │         │
│  └──────────┘  └──────────┘  └──────────┘         │
│                                                     │
│  Producers                    Consumers             │
│  • Activity Service          • AI Service           │
│                              (group: activity-      │
│                               processor-group)      │
└─────────────────────────────────────────────────────┘
```

**Key Terms**:
- **Topic**: Category of messages (like a database table)
- **Partition**: Ordered, immutable sequence of messages
- **Producer**: Publishes messages to topic
- **Consumer**: Subscribes to topics and processes messages
- **Consumer Group**: Load balancing across multiple consumers
- **Offset**: Position in partition (like array index)

**Producer Configuration** (Activity Service):
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
```

```java
@Service
@AllArgsConstructor
public class ActivityService {
    private final KafkaTemplate<String, Activity> kafkaTemplate;
    
    @Value("${kafka.topic.name}")
    private String topicName;  // activity-event
    
    public ActivityResponse trackActivity(ActivityRequest request) {
        // 1. Save to MongoDB
        Activity saved = activityRepository.save(activity);
        
        // 2. Publish event to Kafka (asynchronous)
        kafkaTemplate.send(topicName, saved.getId(), saved);
        
        // 3. Return immediately (don't wait for AI processing)
        return mapToResponse(saved);
    }
}
```

**Consumer Configuration** (AI Service):
```yaml
spring:
  kafka:
    consumer:
      group-id: activity-processor-group
      key-deserializer: StringDeserializer
      value-deserializer: JsonDeserializer
      properties:
        spring.json.trusted.packages: "*"
        spring.json.value.default.type: com.fitness.aiservice.models.Activity
```

```java
@Service
@Slf4j
public class ActivityMessageListener {
    
    @Autowired
    private ActivityAIService aiService;
    
    @KafkaListener(
        topics = "${kafka.topic.name}",  // activity-event
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void processActivity(Activity activity) {
        log.info("Received activity: {}", activity.getId());
        
        // Process asynchronously
        aiService.generateRecommendation(activity);
    }
}
```

**Why Kafka over Direct API Call?**
```
Direct API Call (Synchronous):
User → Activity Service → AI Service (waits) → Response
Problem: If AI takes 10 seconds, user waits 10 seconds!

Kafka (Asynchronous):
User → Activity Service → Response (immediate)
              ↓
           Kafka
              ↓
         AI Service (processes in background)

Benefits:
✅ Fast response to user
✅ Decoupled services
✅ Retry logic built-in
✅ Message persistence (durability)
✅ Scalable (multiple AI service instances)
```

#### 8. **Keycloak** - Identity & Access Management

**What is Keycloak?**
Open-source IAM solution providing:
- User management
- Authentication (login)
- Authorization (permissions)
- OAuth2 / OpenID Connect provider
- Social login (Google, Facebook)
- Single Sign-On (SSO)

**Key Concepts**:

```
Keycloak Structure:
└── Realm: fitness-app
    ├── Clients
    │   └── oauth2-pkce-client (Frontend)
    ├── Users
    │   ├── john@example.com
    │   └── jane@example.com
    └── Roles
        ├── USER
        └── ADMIN
```

**OAuth2 Flow (Authorization Code + PKCE)**:
```
1. User clicks "Login"
   ↓
2. Frontend redirects to Keycloak
   URL: http://localhost:8181/realms/fitness-app/protocol/openid-connect/auth
   Parameters:
   - client_id=oauth2-pkce-client
   - response_type=code
   - redirect_uri=http://localhost:5173
   - code_challenge=<hash>  (PKCE)
   ↓
3. User enters credentials
   ↓
4. Keycloak redirects back
   URL: http://localhost:5173?code=ABC123
   ↓
5. Frontend exchanges code for tokens
   POST http://localhost:8181/realms/fitness-app/protocol/openid-connect/token
   Body:
   - code=ABC123
   - code_verifier=<original>  (PKCE)
   ↓
6. Keycloak returns tokens
   {
     "access_token": "eyJhbG...",  // Short-lived (15 min)
     "refresh_token": "aBc123...", // Long-lived (30 days)
     "id_token": "eyJhbG...",      // User info
     "expires_in": 900
   }
   ↓
7. Frontend stores tokens
   localStorage.setItem('token', access_token)
   ↓
8. Frontend makes API calls
   Authorization: Bearer eyJhbG...
```

**Why PKCE?**
```
Problem without PKCE:
Authorization code can be intercepted and used by attacker

PKCE Solution:
1. Client generates random 'code_verifier'
2. Client sends hash of it as 'code_challenge'
3. Server stores code_challenge
4. Client exchanges code + original code_verifier
5. Server verifies hash matches
   → Attacker without code_verifier cannot get token!
```

---

## 🎨 Design Patterns Used

### 1. Service Discovery Pattern

**Problem**:
In cloud environments, service instances are dynamic:
- IP addresses change
- Instances scale up/down
- Services restart with new IPs

Hardcoding IPs doesn't work!

**Solution**: Service Registry (Eureka)

**How it Works**:
```
Service Startup Flow:
┌──────────────────┐
│  User Service    │
│  Starts on       │
│  192.168.1.5:9091│
└────────┬─────────┘
         │
         │ 1. Register myself
         ▼
┌──────────────────┐
│  Eureka Server   │
│                  │
│  Registry:       │
│  USER-SERVICE:   │
│  - 192.168.1.5:  │
│    9091 (UP)     │
└────────┬─────────┘
         │
         │ 2. Heartbeat every 30s
         │    (I'm alive!)
         │
         │ 3. Discovery request
         ▼
┌──────────────────┐
│ Activity Service │
│ Needs to call    │
│ USER-SERVICE     │
└──────────────────┘

Activity Service:
"Give me instances of USER-SERVICE"
→ Eureka: "Here: [192.168.1.5:9091]"
→ Activity calls: http://192.168.1.5:9091/api/users/123/validate
```

**Code Example**:
```java
// No manual IP configuration needed!

// Old Way (Hardcoded):
String url = "http://192.168.1.5:9091/api/users/" + userId + "/validate";
❌ IP changes? Code breaks!

// New Way (Eureka Discovery):
String url = "http://USER-SERVICE/api/users/" + userId + "/validate";
restTemplate.getForObject(url, Boolean.class);
✅ Eureka resolves USER-SERVICE to current IP!
```

**Benefits**:
- ✅ Dynamic service discovery
- ✅ Automatic load balancing
- ✅ Health checking
- ✅ Fault tolerance

### 2. API Gateway Pattern

**Problem**:
Without gateway:
```
Mobile App needs to call:
- http://192.168.1.5:9091/api/users/profile
- http://192.168.1.6:8081/api/activities
- http://192.168.1.7:8087/api/recommendations

Problems:
❌ Client knows about all services
❌ CORS configuration in every service
❌ Authentication in every service
❌ Different protocols/formats
❌ Multiple network calls
```

**Solution**: Single Entry Point (API Gateway)

```
With Gateway:
Mobile App → http://localhost:9901/api/*

Gateway routes:
/api/users/** → USER-SERVICE
/api/activities/** → ACTIVITY-SERVICE
/api/recommendations/** → AI-SERVICE

Benefits:
✅ Single entry point
✅ Centralized security
✅ Protocol translation
✅ Request aggregation
✅ Rate limiting
```

**Gateway Configuration**:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://USER-SERVICE          # Load balanced via Eureka
          predicates:
            - Path=/api/users/**          # Match this path
          filters:
            - RewritePath=/api/(?<segment>.*), /$\{segment}  # Remove /api
```

**Security Filter**:
```java
// Gateway extracts user context from JWT
@Component
public class KeycloakUserSyncFilter implements GlobalFilter {
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 1. Extract JWT token
        String token = exchange.getRequest()
            .getHeaders()
            .getFirst(HttpHeaders.AUTHORIZATION);
        
        // 2. Parse JWT (already validated by OAuth2 Resource Server)
        Jwt jwt = jwtDecoder.decode(token.replace("Bearer ", ""));
        
        // 3. Extract user ID from claims
        String userId = jwt.getClaimAsString("sub");
        
        // 4. Add to downstream request
        ServerHttpRequest modifiedRequest = exchange.getRequest()
            .mutate()
            .header("X-User-ID", userId)  // Downstream services use this
            .build();
        
        // 5. Continue filter chain
        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }
}
```

### 3. Externalized Configuration Pattern

**Problem**:
```
Each environment has different config:
Development: localhost databases
Staging: test.example.com databases
Production: prod.example.com databases

Hardcoded in application.yml?
❌ Rebuild for each environment
❌ Secrets in source control
❌ Configuration drift
```

**Solution**: Config Server (Centralized Configuration)

```
┌──────────────────────────────────┐
│     Config Server :8808          │
│                                  │
│  config/                         │
│  ├── user-service.yml            │
│  ├── activity-service.yml        │
│  └── ai-service.yml              │
└──────────────────────────────────┘
         │
         │ HTTP GET /user-service/default
         │
    ┌────┴────┐
    │         │
┌───▼────┐ ┌──▼────────┐
│  User  │ │ Activity  │
│Service │ │  Service  │
└────────┘ └───────────┘
```

**Usage**:
```yaml
# User Service bootstrap.yml (loads BEFORE application.yml)
spring:
  application:
    name: user-service
  config:
    import: optional:configserver:http://localhost:8808

# Config Server serves: config/user-service.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fitness-userservice
    username: postgres
    password: ${DB_PASSWORD}  # From environment variable
```

**Benefits**:
- ✅ Centralized configuration
- ✅ Environment-specific configs
- ✅ Secrets externalized
- ✅ Runtime configuration updates (with Spring Cloud Bus)

### 4. Event-Driven Architecture Pattern

**Problem**: Tight Coupling
```
Synchronous (Traditional):
Activity Service                AI Service
      │                            │
      │  POST /generate-ai         │
      ├───────────────────────────>│
      │                            │ (10 seconds processing)
      │        AI Response         │
      │<───────────────────────────┤
      │                            │
   Return to user (slow!)
```

**Solution**: Asynchronous Events (Kafka)

```
Event-Driven:
Activity Service         Kafka            AI Service
      │                    │                  │
      │ Publish event      │                  │
      ├──────────────────> │                  │
      │                    │                  │
   Return (fast!)          │                  │
                           │  Consume event   │
                           ├─────────────────>│
                           │                  │
                           │              Process
                           │            (background)
```

**Benefits**:
- ✅ **Decoupling**: Services don't know about each other
- ✅ **Scalability**: Add more AI service instances
- ✅ **Resilience**: If AI is down, events are queued
- ✅ **Async Processing**: Fast response to users

**Real Example**:
```java
// Activity Service (Producer)
public ActivityResponse trackActivity(ActivityRequest request) {
    // Save activity
    Activity activity = activityRepository.save(buildActivity(request));
    
    // Publish event (fire-and-forget)
    kafkaTemplate.send("activity-event", activity);
    
    // Return immediately
    return mapToResponse(activity);  // User gets response in 100ms
}

// AI Service (Consumer)
@KafkaListener(topics = "activity-event")
public void processActivity(Activity activity) {
    // This runs in background (maybe 10 seconds later)
    String aiRecommendation = geminiService.generateRecommendation(activity);
    
    Recommendation rec = Recommendation.builder()
        .activityId(activity.getId())
        .userId(activity.getUserId())
        .recommendation(aiRecommendation)
        .build();
    
    recommendationRepository.save(rec);
}
```

---

## 📚 Core Concepts Explained

### Service Discovery Pattern (Eureka)

**Eureka Dashboard** (http://localhost:8761):
```
Application             Status    Instances
USER-SERVICE            UP        1
ACTIVITY-SERVICE        UP        1
AI-SERVICE              UP        1
GATEWAY-SERVICE         UP        1
```

**Eureka Server Configuration**:
```yaml
# eureka/eureka/src/main/resources/application.yml
spring:
  application:
    name: eureka

server:
  port: 8761

eureka:
  client:
    register-with-eureka: false  # Don't register itself
    fetch-registry: false        # Don't fetch registry
```

```java
@EnableEurekaServer
@SpringBootApplication
public class EurekaApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaApplication.class, args);
    }
}
```

**Client Configuration** (User Service):
```yaml
spring:
  application:
    name: USER-SERVICE  # This name used for discovery

eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/
  instance:
    hostname: localhost
    prefer-ip-address: true
    instance-id: ${spring.application.name}:${server.port}
```

```java
@EnableEurekaClient
@SpringBootApplication
public class UserServiceApplication {
    // Auto-registers with Eureka on startup
}
```

**Service-to-Service Call**:
```java
// Activity Service calling User Service

// 1. WebClient with Load Balancing
@Configuration
public class WebClientConfig {
    
    @Bean
    @LoadBalanced  // Enables Eureka-based load balancing
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}

// 2. Service Layer
@Service
@AllArgsConstructor
public class ValidateUserService {
    private final WebClient.Builder webClientBuilder;
    
    public Boolean validateUser(String userId) {
        return webClientBuilder.build()
            .get()
            .uri("http://USER-SERVICE/api/users/{userId}/validate", userId)
            //    ↑ Service name, not IP!
            .retrieve()
            .bodyToMono(Boolean.class)
            .block();  // Synchronous call
    }
}
```

### API Gateway Pattern (Spring Cloud Gateway)

**Gateway Routes**:
```yaml
spring:
  cloud:
    gateway:
      routes:
        # User Service Routes
        - id: user-service
          uri: lb://USER-SERVICE
          predicates:
            - Path=/api/users/**
        
        # Activity Service Routes
        - id: activity-service
          uri: lb://ACTIVITY-SERVICE
          predicates:
            - Path=/api/activities/**
        
        # AI Service Routes
        - id: ai-service
          uri: lb://AI-SERVICE
          predicates:
            - Path=/api/recommendations/**
```

**Request Flow**:
```
1. Frontend: GET http://localhost:9901/api/activities
   ↓
2. Gateway: Matches predicate /api/activities/**
   ↓
3. Gateway: Looks up ACTIVITY-SERVICE in Eureka
   ↓
4. Eureka: Returns [192.168.1.6:8081]
   ↓
5. Gateway: Validates JWT token
   ↓
6. Gateway: Extracts user ID from JWT → X-User-ID header
   ↓
7. Gateway: Forwards to http://192.168.1.6:8081/api/activities
   Headers: {
     "Authorization": "Bearer eyJhbG...",
     "X-User-ID": "user-123"
   }
   ↓
8. Activity Service: Receives request, uses X-User-ID
   ↓
9. Gateway: Returns response to frontend
```

**Security Configuration**:
```java
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers("/api/users/register").permitAll()  // Public endpoint
                .anyExchange().authenticated()                     // All others need auth
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwkSetUri("http://localhost:8181/realms/fitness-app/protocol/openid-connect/certs")
                )
            )
            .csrf().disable()  // Disabled for REST API
            .build();
    }
}
```

### Externalized Configuration (Config Server)

**Config Server Setup**:
```yaml
# configserver/src/main/resources/application.yml
spring:
  application:
    name: configserver
  profiles:
    active: native  # Use file system (not Git)
  cloud:
    config:
      server:
        native:
          search-location: classpath:/config  # Load from config/ folder

server:
  port: 8808
```

**Configuration Files**:
```
configserver/src/main/resources/config/
├── user-service.yml
├── activity-service.yml
├── ai-service.yml
└── gateway-service.yml
```

**Example: user-service.yml**:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fitness-userservice
    username: postgres
    password: 123Common@
  jpa:
    hibernate:
      ddl-auto: update
    database-platform: org.hibernate.dialect.PostgreSQLDialect

eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/

server:
  port: 9091
```

**Client Configuration**:
```yaml
# User Service application.yml
spring:
  application:
    name: user-service
  config:
    import: optional:configserver:http://localhost:8808
```

**How it Works**:
```
1. User Service starts
   ↓
2. Reads spring.application.name = user-service
   ↓
3. Contacts Config Server: GET /user-service/default
   ↓
4. Config Server returns user-service.yml content
   ↓
5. User Service merges with local application.yml
   ↓
6. Service starts with combined configuration
```

### Event-Driven Architecture (Kafka)

**Kafka Topic Configuration**:
```yaml
# Activity Service (Producer)
spring:
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer

kafka:
  topic:
    name: activity-event
```

**Producer Code**:
```java
@Service
@AllArgsConstructor
public class ActivityService {
    
    private final ActivityRepository activityRepository;
    private final KafkaTemplate<String, Activity> kafkaTemplate;
    
    @Value("${kafka.topic.name}")
    private String topicName;
    
    public ActivityResponse trackRequest(ActivityRequest request) {
        // 1. Validate user (synchronous)
        validateUserService.validateUser(request.getUserId());
        
        // 2. Build and save activity
        Activity activity = Activity.builder()
            .userId(request.getUserId())
            .type(request.getType())
            .duration(request.getDuration())
            .caloriesBurn(request.getCaloriesBurn())
            .startTime(LocalDateTime.now())
            .build();
        
        Activity saved = activityRepository.save(activity);
        
        // 3. Publish event to Kafka (asynchronous)
        kafkaTemplate.send(topicName, saved.getId(), saved);
        log.info("Published activity event: {}", saved.getId());
        
        // 4. Return immediately (don't wait for AI processing)
        return ActivityResponse.builder()
            .id(saved.getId())
            .type(saved.getType())
            .duration(saved.getDuration())
            .caloriesBurn(saved.getCaloriesBurn())
            .build();
    }
}
```

**Consumer Configuration**:
```yaml
# AI Service (Consumer)
spring:
  kafka:
    consumer:
      group-id: activity-processor-group
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      properties:
        spring.json.use.type.headers: false
        spring.json.value.default.type: com.fitness.aiservice.models.Activity
        spring.json.trusted.packages: "*"
```

**Consumer Code**:
```java
@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {
    
    private final ActivityAIService aiService;
    
    @KafkaListener(
        topics = "${kafka.topic.name}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void processActivity(Activity activity) {
        log.info("Received activity event: {}", activity.getId());
        
        try {
            // Generate AI recommendation
            aiService.generateAndSaveRecommendation(activity);
            log.info("Successfully processed activity: {}", activity.getId());
        } catch (Exception e) {
            log.error("Error processing activity: {}", activity.getId(), e);
            // Kafka will retry based on configuration
        }
    }
}
```

**AI Service Implementation**:
```java
@Service
@RequiredArgsConstructor
public class ActivityAIService {
    
    private final GeminiService geminiService;
    private final RecommendationRepository recommendationRepository;
    
    public void generateAndSaveRecommendation(Activity activity) {
        // 1. Call Gemini AI
        String aiResponse = geminiService.generateRecommendation(activity);
        
        // 2. Save recommendation
        Recommendation recommendation = Recommendation.builder()
            .userId(activity.getUserId())
            .activityId(activity.getId())
            .recommendation(aiResponse)
            .generatedAt(LocalDateTime.now())
            .build();
        
        recommendationRepository.save(recommendation);
    }
}
```

### OAuth2 & JWT Security

**What is OAuth2?**
Authorization framework that enables applications to obtain limited access to user accounts.

**What is JWT?**
JSON Web Token - compact, URL-safe means of representing claims between two parties.

**OAuth2 + PKCE Flow** (used in our app):

```
┌──────────┐                                  ┌──────────┐
│ Frontend │                                  │ Keycloak │
│  (React) │                                  │  (Auth   │
│          │                                  │  Server) │
└────┬─────┘                                  └────┬─────┘
     │                                             │
     │ 1. Generate code_verifier (random)          │
     │    code_challenge = SHA256(code_verifier)   │
     │                                             │
     │ 2. Redirect to login                        │
     │    /auth?client_id=...&                     │
     │          code_challenge=...                 │
     ├────────────────────────────────────────────>│
     │                                             │
     │                          3. User enters     │
     │                             credentials     │
     │                                             │
     │ 4. Redirect with authorization code         │
     │    http://localhost:5173?code=ABC123        │
     │<────────────────────────────────────────────┤
     │                                             │
     │ 5. Exchange code for tokens                 │
     │    POST /token                              │
     │    code=ABC123&                             │
     │    code_verifier=<original>                 │
     ├────────────────────────────────────────────>│
     │                                             │
     │                        6. Validate verifier │
     │                           matches challenge │
     │                                             │
     │ 7. Return tokens                            │
     │    { access_token, refresh_token, ... }     │
     │<────────────────────────────────────────────┤
     │                                             │
     │ 8. Store tokens                             │
     │    localStorage.setItem('token', ...)       │
     │                                             │
     │                                             │
     ▼                                             ▼
```

**JWT Structure**:
```
eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyLTEyMyIsImVtYWlsIjoiam9obkBleGFtcGxlLmNvbSIsInJvbGVzIjpbIlVTRVIiXSwiZXhwIjoxNjQwMDAwMDAwfQ.signature

Decoded:
{
  "alg": "RS256",  // Algorithm
  "typ": "JWT"
}
.
{
  "sub": "user-123",           // Subject (User ID)
  "email": "john@example.com",
  "roles": ["USER"],
  "iss": "http://localhost:8181/realms/fitness-app",  // Issuer
  "aud": "oauth2-pkce-client",                         // Audience
  "exp": 1640000000,                                   // Expiration
  "iat": 1639999000                                    // Issued At
}
.
<signature>  // Verifies token wasn't tampered with
```

**Frontend Auth Configuration**:
```javascript
// src/authConfig.js
export const authConfig = {
  clientId: 'oauth2-pkce-client',
  authorizationEndpoint: 'http://localhost:8181/realms/fitness-app/protocol/openid-connect/auth',
  tokenEndpoint: 'http://localhost:8181/realms/fitness-app/protocol/openid-connect/token',
  redirectUri: 'http://localhost:5173',
  scope: 'openid profile email offline_access',
  onRefreshTokenExpire: (event) => event.logIn(),
}
```

**Gateway JWT Validation**:
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: http://localhost:8181/realms/fitness-app/protocol/openid-connect/certs
          # Gateway fetches public keys to verify JWT signatures
```

---

## 🔧 Backend Services Implementation

### 1. Eureka Service Discovery (Port: 8761)

**Purpose**: Central registry where all microservices register themselves and discover other services.

**Project Structure**:
```
eureka/eureka/
├── src/main/java/com/fitness/eureka/
│   └── EurekaApplication.java
├── src/main/resources/
│   └── application.yml
└── pom.xml
```

**Main Application**:
```java
package com.fitness.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@EnableEurekaServer  // This annotation does all the magic!
@SpringBootApplication
public class EurekaApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaApplication.class, args);
    }
}
```

**Configuration**:
```yaml
spring:
  application:
    name: eureka

server:
  port: 8761

eureka:
  client:
    register-with-eureka: false  # Server doesn't register with itself
    fetch-registry: false        # Server doesn't fetch registry from itself
```

**Key Dependencies** (pom.xml):
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
</dependency>
```

**What Happens When It Starts?**
1. Server starts on port 8761
2. Creates empty service registry
3. Waits for services to register
4. Provides web dashboard at http://localhost:8761

**Eureka Dashboard Features**:
- **Instances currently registered**: Shows all services
- **General Info**: Uptime, environment
- **System Status**: Renewal threshold, renewals
- **DS Replicas**: Available replicas (for HA)

**Learning Points**:
- ✅ **Self-Preservation Mode**: If < 85% heartbeats received, Eureka assumes network issue (not service failure)
- ✅ **Heartbeat**: Services send heartbeat every 30 seconds
- ✅ **Eviction**: If no heartbeat for 90 seconds, service removed from registry
- ✅ **Registry Cache**: Clients cache registry locally, refresh every 30 seconds

---

### 2. Config Server (Port: 8808)

**Purpose**: Centralized external configuration management for all microservices.

**Project Structure**:
```
configserver/configserver/
├── src/main/java/com/fitness/configserver/
│   └── ConfigserverApplication.java
├── src/main/resources/
│   ├── application.yml
│   └── config/
│       ├── gateway-service.yml
│       ├── user-service.yml
│       ├── activity-service.yml
│       └── ai-service.yml
└── pom.xml
```

**Main Application**:
```java
package com.fitness.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@EnableConfigServer  // Enables Config Server functionality
@SpringBootApplication
public class ConfigserverApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigserverApplication.class, args);
    }
}
```

**Server Configuration**:
```yaml
spring:
  application:
    name: configserver
  profiles:
    active: native  # Use native file system (alternative: Git repository)
  cloud:
    config:
      server:
        native:
          search-location: classpath:/config  # Look in src/main/resources/config/

server:
  port: 8808
```

**Service-Specific Configurations**:

**gateway-service.yml**:
```yaml
eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/
  instance:
    hostname: localhost
    prefer-ip-address: true

spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://USER-SERVICE
          predicates:
            - Path=/api/users/**
        
        - id: activity-service
          uri: lb://ACTIVITY-SERVICE
          predicates:
            - Path=/api/activities/**
        
        - id: ai-service
          uri: lb://AI-SERVICE
          predicates:
            - Path=/api/recommendations/**
  
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: http://localhost:8181/realms/fitness-app/protocol/openid-connect/certs

server:
  port: 9901
```

**user-service.yml**:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fitness-userservice
    username: postgres
    password: 123Common@
  jpa:
    hibernate:
      ddl-auto: update  # Auto-create/update tables
    database-platform: org.hibernate.dialect.PostgreSQLDialect

eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/
  instance:
    hostname: localhost
    prefer-ip-address: true

server:
  port: 9091
```

**activity-service.yml**:
```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017
      database: ActivityService
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer

kafka:
  topic:
    name: activity-event

eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/

server:
  port: 8081
```

**ai-service.yml**:
```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/aiservice-db
      database: aiservice-db
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: activity-processor-group
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      properties:
        spring.json.use.type.headers: false
        spring.json.value.default.type: com.fitness.aiservice.models.Activity
        spring.json.trusted.packages: "*"

kafka:
  topic:
    name: activity-event

eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/

gemini:
  api:
    key: ${GEMINI_KEY}      # From environment variable
    url: ${GEMINI_URL}

server:
  port: 8087
```

**How Services Consume Config**:
```yaml
# Each service's application.yml
spring:
  application:
    name: user-service  # This name must match config file (user-service.yml)
  config:
    import: optional:configserver:http://localhost:8808
```

**Learning Points**:
- ✅ **Native vs Git**: Native uses local files, Git uses repository (better for teams)
- ✅ **Profiles**: Can have user-service-dev.yml, user-service-prod.yml
- ✅ **Environment Variables**: Use ${VAR_NAME} for secrets
- ✅ **Refresh Scope**: Use @RefreshScope to update config without restart

---

### 3. API Gateway (Port: 9901)

**Purpose**: Single entry point for all client requests, handles routing, security, and cross-cutting concerns.

**Project Structure**:
```
gateway/gateway/
├── src/main/java/com/fitness/gateway/
│   ├── GatewayApplication.java
│   ├── SecurityConfig.java
│   ├── KeycloakUserSyncFilter.java
│   └── user/
│       ├── UserService.java
│       ├── WebClientConfig.java
│       ├── RegisterRequest.java
│       └── UserResponse.java
├── src/main/resources/
│   └── application.yml
└── pom.xml
```

**Main Application**:
```java
package com.fitness.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient  // Registers with Eureka
@SpringBootApplication
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
```

**Security Configuration**:
```java
package com.fitness.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity  // WebFlux = Reactive (non-blocking)
public class SecurityConfig {
    
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers("/api/users/register").permitAll()  // Allow registration
                .anyExchange().authenticated()  // All other endpoints need authentication
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt()  // Validate JWT tokens
            )
            .csrf().disable()  // Disabled for REST API
            .build();
    }
}
```

**User Context Filter**:
```java
package com.fitness.gateway;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class KeycloakUserSyncFilter implements GlobalFilter {
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
            .map(securityContext -> {
                // Extract JWT from security context
                Jwt jwt = (Jwt) securityContext.getAuthentication().getPrincipal();
                
                // Get user ID from JWT claims
                String userId = jwt.getClaimAsString("sub");
                
                // Add X-User-ID header to downstream request
                ServerHttpRequest modifiedRequest = exchange.getRequest()
                    .mutate()
                    .header("X-User-ID", userId)
                    .build();
                
                return exchange.mutate().request(modifiedRequest).build();
            })
            .flatMap(chain::filter)
            .contextWrite(ReactiveSecurityContextHolder.clearContext());
    }
}
```

**User Service Integration** (for registration):
```java
package com.fitness.gateway.user;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@AllArgsConstructor
public class UserService {
    
    private final WebClient.Builder webClientBuilder;
    
    public Mono<UserResponse> registerUser(RegisterRequest request) {
        return webClientBuilder.build()
            .post()
            .uri("http://USER-SERVICE/api/users/register")  // Via Eureka
            .bodyValue(request)
            .retrieve()
            .bodyToMono(UserResponse.class);
    }
}
```

**Key Dependencies**:
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

**Learning Points**:
- ✅ **Reactive Programming**: Uses WebFlux (non-blocking, high concurrency)
- ✅ **Predicates**: Path, Header, Query, Method matching
- ✅ **Filters**: Modify requests/responses (add headers, rate limiting, etc.)
- ✅ **Load Balancing**: `lb://SERVICE-NAME` uses Eureka + LoadBalancer
- ✅ **Security**: JWT validation happens here, downstream services trust X-User-ID

---

### 4. User Service (Port: 9091)

**Purpose**: Manages user registration, profiles, and authentication integration with Keycloak.

**Project Structure**:
```
userservice/userservice/
├── src/main/java/com/fitness/userservice/
│   ├── UserserviceApplication.java
│   ├── UserRepository.java
│   ├── controllers/
│   │   └── UserController.java
│   ├── services/
│   │   └── UserService.java
│   ├── models/
│   │   ├── User.java
│   │   └── UserRole.java
│   └── dto/
│       ├── RegisterRequest.java
│       └── UserResponse.java
├── src/main/resources/
│   └── application.yml
└── pom.xml
```

**Main Application**:
```java
package com.fitness.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class UserserviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserserviceApplication.class, args);
    }
}
```

**User Entity**:
```java
package com.fitness.userservice.models;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    private String keycloakId;  // ID from Keycloak
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String password;  // Hashed password
    
    private String firstName;
    private String lastName;
    
    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.USER;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
```

**User Role Enum**:
```java
package com.fitness.userservice.models;

public enum UserRole {
    USER,
    ADMIN
}
```

**User Repository**:
```java
package com.fitness.userservice;

import com.fitness.userservice.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    
    Optional<User> findByEmail(String email);
    
    Boolean existsByEmail(String email);
    
    Boolean existsById(String id);
}
```

**DTOs**:
```java
// RegisterRequest.java
package com.fitness.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    
    @Email
    @NotBlank
    private String email;
    
    @NotBlank
    private String password;
    
    private String firstName;
    private String lastName;
}

// UserResponse.java
package com.fitness.userservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
}
```

**User Service**:
```java
package com.fitness.userservice.services;

import com.fitness.userservice.UserRepository;
import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.models.User;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        
        // Create user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        
        // Save to database
        User saved = userRepository.save(user);
        
        // TODO: Create user in Keycloak
        
        return mapToResponse(saved);
    }
    
    public UserResponse getUserProfile(String userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        return mapToResponse(user);
    }
    
    public Boolean validateUser(String userId) {
        return userRepository.existsById(userId);
    }
    
    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .role(user.getRole().name())
            .build();
    }
}
```

**User Controller**:
```java
package com.fitness.userservice.controllers;

import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.services.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {
    
    private UserService userService;
    
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(userService.register(request));
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable String userId) {
        return ResponseEntity.ok(userService.getUserProfile(userId));
    }
    
    @GetMapping("/{userId}/validate")
    public ResponseEntity<Boolean> validateUser(@PathVariable String userId) {
        return ResponseEntity.ok(userService.validateUser(userId));
    }
}
```

**Key Dependencies**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

**Database Schema** (Auto-generated by Hibernate):
```sql
CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    keycloak_id VARCHAR(255),
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    role VARCHAR(20) DEFAULT 'USER',
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

**Learning Points**:
- ✅ **JPA Annotations**: @Entity, @Table, @Id, @GeneratedValue, @Column
- ✅ **Validation**: @Valid triggers validation on @Email, @NotBlank
- ✅ **Password Encoding**: Never store plain text passwords!
- ✅ **UUID Generation**: GenerationType.UUID for distributed systems
- ✅ **Timestamps**: @CreationTimestamp, @UpdateTimestamp auto-populate
- ✅ **DTO Pattern**: Separate request/response objects from entities

---

### 5. Activity Service (Port: 8081)

**Purpose**: Tracks user fitness activities, validates users, and publishes events to Kafka for AI processing.

**Project Structure**:
```
activityservice/activityservice/
├── src/main/java/com/fitness/activityservice/
│   ├── ActivityserviceApplication.java
│   ├── ActivityRepository.java
│   ├── controllers/
│   │   └── ActivityController.java
│   ├── services/
│   │   ├── ActivityService.java
│   │   └── ValidateUserService.java
│   ├── models/
│   │   ├── Activity.java
│   │   └── ActivityType.java
│   ├── dto/
│   │   ├── ActivityRequest.java
│   │   └── ActivityResponse.java
│   └── config/
│       ├── MongoConfig.java
│       └── WebClientConfig.java
├── src/main/resources/
│   └── application.yml
└── pom.xml
```

**Main Application**:
```java
package com.fitness.activityservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@EnableDiscoveryClient
@EnableMongoAuditing  // Enables @CreatedDate, @LastModifiedDate
@SpringBootApplication
public class ActivityserviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ActivityserviceApplication.class, args);
    }
}
```

**Activity Entity**:
```java
package com.fitness.activityservice.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "Activities")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Activity {
    
    private String id;  // MongoDB ObjectId
    
    private String userId;
    
    private ActivityType type;
    
    private Integer duration;  // in minutes
    
    private Integer caloriesBurn;
    
    private LocalDateTime startTime;
    
    @Field("metrics")
    private Map<String, Object> additionalMetrics;  // Flexible schema
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

**Activity Type Enum**:
```java
package com.fitness.activityservice.models;

public enum ActivityType {
    RUNNING,
    WALKING,
    CYCLING,
    SWIMMING,
    WEIGHTLIFTING,
    YOGA
}
```

**Activity Repository**:
```java
package com.fitness.activityservice;

import com.fitness.activityservice.models.Activity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends MongoRepository<Activity, String> {
    
    List<Activity> findByUserId(String userId);
    
    List<Activity> findByUserIdOrderByCreatedAtDesc(String userId);
}
```

**DTOs**:
```java
// ActivityRequest.java
package com.fitness.activityservice.dto;

import com.fitness.activityservice.models.ActivityType;
import lombok.Data;

import java.util.Map;

@Data
public class ActivityRequest {
    private String userId;  // Set by gateway from X-User-ID header
    private ActivityType type;
    private Integer duration;
    private Integer caloriesBurn;
    private Map<String, Object> additionalMetrics;
}

// ActivityResponse.java
package com.fitness.activityservice.dto;

import com.fitness.activityservice.models.ActivityType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ActivityResponse {
    private String id;
    private String userId;
    private ActivityType type;
    private Integer duration;
    private Integer caloriesBurn;
    private LocalDateTime createdAt;
}
```

**Validate User Service** (Inter-service communication):
```java
package com.fitness.activityservice.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@AllArgsConstructor
public class ValidateUserService {
    
    private final WebClient.Builder webClientBuilder;
    
    public Boolean validateUser(String userId) {
        return webClientBuilder.build()
            .get()
            .uri("http://USER-SERVICE/api/users/{userId}/validate", userId)
            .retrieve()
            .bodyToMono(Boolean.class)
            .block();  // Synchronous call (blocks until response)
    }
}
```

**Activity Service** (Business Logic + Kafka):
```java
package com.fitness.activityservice.services;

import com.fitness.activityservice.ActivityRepository;
import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import com.fitness.activityservice.models.Activity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class ActivityService {
    
    private final ActivityRepository activityRepository;
    private final ValidateUserService validateUserService;
    private final KafkaTemplate<String, Activity> kafkaTemplate;
    
    @Value("${kafka.topic.name}")
    private String topicName;
    
    public ActivityResponse trackRequest(ActivityRequest request) {
        // 1. Validate user exists
        Boolean userExists = validateUserService.validateUser(request.getUserId());
        if (!userExists) {
            throw new RuntimeException("User not found");
        }
        
        // 2. Build activity entity
        Activity activity = Activity.builder()
            .userId(request.getUserId())
            .type(request.getType())
            .duration(request.getDuration())
            .caloriesBurn(request.getCaloriesBurn())
            .startTime(LocalDateTime.now())
            .additionalMetrics(request.getAdditionalMetrics())
            .build();
        
        // 3. Save to MongoDB
        Activity saved = activityRepository.save(activity);
        log.info("Activity saved: {}", saved.getId());
        
        // 4. Publish event to Kafka (asynchronous)
        kafkaTemplate.send(topicName, saved.getId(), saved);
        log.info("Published activity event to Kafka: {}", saved.getId());
        
        // 5. Return response (don't wait for AI processing)
        return mapToResponse(saved);
    }
    
    public List<ActivityResponse> getUserActivities(String userId) {
        return activityRepository.findByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    private ActivityResponse mapToResponse(Activity activity) {
        return ActivityResponse.builder()
            .id(activity.getId())
            .userId(activity.getUserId())
            .type(activity.getType())
            .duration(activity.getDuration())
            .caloriesBurn(activity.getCaloriesBurn())
            .createdAt(activity.getCreatedAt())
            .build();
    }
}
```

**Activity Controller**:
```java
package com.fitness.activityservice.controllers;

import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import com.fitness.activityservice.services.ActivityService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("api/activities")
public class ActivityController {
    
    private ActivityService activityService;
    
    @PostMapping
    public ResponseEntity<ActivityResponse> activityTrack(
        @RequestBody ActivityRequest request,
        @RequestHeader("X-User-ID") String userId  // From Gateway
    ) {
        request.setUserId(userId);
        return ResponseEntity.ok(activityService.trackRequest(request));
    }
    
    @GetMapping
    public ResponseEntity<List<ActivityResponse>> getUserActivities(
        @RequestHeader("X-User-ID") String userId
    ) {
        return ResponseEntity.ok(activityService.getUserActivities(userId));
    }
}
```

**WebClient Configuration**:
```java
package com.fitness.activityservice.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    
    @Bean
    @LoadBalanced  // Enables Eureka service discovery
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}
```

**Key Dependencies**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-mongodb</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

**Learning Points**:
- ✅ **MongoDB Document**: Flexible schema with Map<String, Object>
- ✅ **Kafka Producer**: KafkaTemplate.send() is asynchronous
- ✅ **WebClient**: Non-blocking HTTP client (better than RestTemplate)
- ✅ **@LoadBalanced**: Enables client-side load balancing via Eureka
- ✅ **Header Extraction**: @RequestHeader gets value from HTTP header
- ✅ **Stream API**: Functional programming for list transformation

---

### 6. AI Service (Port: 8087)

**Purpose**: Consumes activity events from Kafka, generates AI-powered recommendations using Google Gemini, and stores them in MongoDB.

**Project Structure**:
```
aiservice/aiservice/
├── src/main/java/com/fitness/aiservice/
│   ├── AiserviceApplication.java
│   ├── RecommendationRepository.java
│   ├── controllers/
│   │   └── RecommendationController.java
│   ├── services/
│   │   ├── ActivityAIService.java
│   │   ├── ActivityMessageListener.java
│   │   ├── GeminiService.java
│   │   └── RecommendationService.java
│   ├── models/
│   │   ├── Activity.java
│   │   ├── ActivityType.java
│   │   └── Recommendation.java
│   └── config/
│       └── MongoConfig.java
├── src/main/resources/
│   └── application.yml
└── pom.xml
```

**Main Application**:
```java
package com.fitness.aiservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@EnableDiscoveryClient
@EnableMongoAuditing
@SpringBootApplication
public class AiserviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiserviceApplication.class, args);
    }
}
```

**Recommendation Entity**:
```java
package com.fitness.aiservice.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "Recommendations")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Recommendation {
    
    private String id;
    
    private String userId;
    
    private String activityId;
    
    private String recommendation;  // AI-generated text
    
    @CreatedDate
    private LocalDateTime generatedAt;
    
    private Map<String, Object> metrics;  // Additional AI insights
}
```

**Activity Model** (Mirror of Activity Service):
```java
package com.fitness.aiservice.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Activity {
    private String id;
    private String userId;
    private ActivityType type;
    private Integer duration;
    private Integer caloriesBurn;
    private LocalDateTime startTime;
    private Map<String, Object> additionalMetrics;
    private LocalDateTime createdAt;
}
```

**Recommendation Repository**:
```java
package com.fitness.aiservice;

import com.fitness.aiservice.models.Recommendation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecommendationRepository extends MongoRepository<Recommendation, String> {
    
    List<Recommendation> findByUserId(String userId);
    
    Optional<Recommendation> findByActivityId(String activityId);
}
```

**Kafka Consumer** (Message Listener):
```java
package com.fitness.aiservice.services;

import com.fitness.aiservice.models.Activity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {
    
    private final ActivityAIService aiService;
    
    @KafkaListener(
        topics = "${kafka.topic.name}",  // activity-event
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void processActivity(Activity activity) {
        log.info("Received activity event from Kafka: {}", activity.getId());
        
        try {
            // Process activity asynchronously
            aiService.generateAndSaveRecommendation(activity);
            log.info("Successfully processed activity: {}", activity.getId());
        } catch (Exception e) {
            log.error("Error processing activity {}: {}", activity.getId(), e.getMessage());
            // Kafka will retry based on configuration
            throw e;
        }
    }
}
```

**Gemini AI Service** (External API Integration):
```java
package com.fitness.aiservice.services;

import com.fitness.aiservice.models.Activity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class GeminiService {
    
    private final WebClient webClient;
    
    @Value("${gemini.api.key}")
    private String apiKey;
    
    public GeminiService(@Value("${gemini.api.url}") String apiUrl) {
        this.webClient = WebClient.builder()
            .baseUrl(apiUrl)
            .build();
    }
    
    public String generateRecommendation(Activity activity) {
        // Build prompt for Gemini
        String prompt = buildPrompt(activity);
        
        // Prepare request body
        Map<String, Object> requestBody = new HashMap<>();
        Map<String, String> part = new HashMap<>();
        part.put("text", prompt);
        
        Map<String, Object> content = new HashMap<>();
        content.put("parts", List.of(part));
        
        requestBody.put("contents", List.of(content));
        
        // Call Gemini API
        Mono<Map> response = webClient.post()
            .uri(uriBuilder -> uriBuilder
                .queryParam("key", apiKey)
                .build())
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(Map.class);
        
        // Extract recommendation from response
        Map<String, Object> result = response.block();
        return extractRecommendation(result);
    }
    
    private String buildPrompt(Activity activity) {
        return String.format(
            "As a fitness coach, provide a personalized recommendation for this activity:\n" +
            "Type: %s\n" +
            "Duration: %d minutes\n" +
            "Calories Burned: %d\n\n" +
            "Provide specific advice on:\n" +
            "1. What they did well\n" +
            "2. Areas for improvement\n" +
            "3. Next steps to reach their fitness goals\n" +
            "Keep it under 150 words and motivating.",
            activity.getType(),
            activity.getDuration(),
            activity.getCaloriesBurn()
        );
    }
    
    private String extractRecommendation(Map<String, Object> response) {
        try {
            List<Map<String, Object>> candidates = 
                (List<Map<String, Object>>) response.get("candidates");
            Map<String, Object> content = 
                (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, String>> parts = 
                (List<Map<String, String>>) content.get("parts");
            return parts.get(0).get("text");
        } catch (Exception e) {
            log.error("Error extracting recommendation: {}", e.getMessage());
            return "Great job on your workout! Keep up the good work!";
        }
    }
}
```

**Activity AI Service** (Business Logic):
```java
package com.fitness.aiservice.services;

import com.fitness.aiservice.RecommendationRepository;
import com.fitness.aiservice.models.Activity;
import com.fitness.aiservice.models.Recommendation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityAIService {
    
    private final GeminiService geminiService;
    private final RecommendationRepository recommendationRepository;
    
    public void generateAndSaveRecommendation(Activity activity) {
        log.info("Generating AI recommendation for activity: {}", activity.getId());
        
        // 1. Call Gemini AI
        String aiRecommendation = geminiService.generateRecommendation(activity);
        
        // 2. Build recommendation entity
        Recommendation recommendation = Recommendation.builder()
            .userId(activity.getUserId())
            .activityId(activity.getId())
            .recommendation(aiRecommendation)
            .generatedAt(LocalDateTime.now())
            .build();
        
        // 3. Save to MongoDB
        Recommendation saved = recommendationRepository.save(recommendation);
        log.info("Saved recommendation: {}", saved.getId());
    }
}
```

**Recommendation Service** (Query Layer):
```java
package com.fitness.aiservice.services;

import com.fitness.aiservice.RecommendationRepository;
import com.fitness.aiservice.models.Recommendation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    
    private final RecommendationRepository recommendationRepository;
    
    public List<Recommendation> getUserRecommendation(String userId) {
        return recommendationRepository.findByUserId(userId);
    }
    
    public Recommendation getActivityRecommendation(String activityId) {
        return recommendationRepository.findByActivityId(activityId)
            .orElseThrow(() -> new RuntimeException("Recommendation not found"));
    }
}
```

**Recommendation Controller**:
```java
package com.fitness.aiservice.controllers;

import com.fitness.aiservice.models.Recommendation;
import com.fitness.aiservice.services.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
    
    private final RecommendationService recommendationService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Recommendation>> getUserRecommendation(
        @PathVariable String userId
    ) {
        return ResponseEntity.ok(recommendationService.getUserRecommendation(userId));
    }
    
    @GetMapping("/activity/{activityId}")
    public ResponseEntity<Recommendation> getActivityRecommendation(
        @PathVariable String activityId
    ) {
        return ResponseEntity.ok(recommendationService.getActivityRecommendation(activityId));
    }
}
```

**Key Dependencies**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-mongodb</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

**Learning Points**:
- ✅ **Kafka Consumer**: @KafkaListener automatically deserializes JSON to Activity
- ✅ **Consumer Group**: Multiple instances share workload
- ✅ **External API**: WebClient for non-blocking HTTP calls
- ✅ **Error Handling**: Kafka retry on exception
- ✅ **Async Processing**: Event-driven architecture decouples services
- ✅ **AI Integration**: Gemini API for natural language recommendations

**Flow Diagram**:
```
Activity Service                Kafka                AI Service
      │                          │                       │
      │ 1. Save activity         │                       │
      │                          │                       │
      │ 2. Publish event         │                       │
      ├─────────────────────────>│                       │
      │                          │                       │
      │                          │ 3. Consume event      │
      │                          ├──────────────────────>│
      │                          │                       │
      │                          │           4. Call Gemini AI
      │                          │                       ├──────┐
      │                          │                       │      │
      │                          │                       │<─────┘
      │                          │                       │
      │                          │           5. Save recommendation
      │                          │                       │
```

---

## 🎨 Frontend Application

### 7. Frontend Application (Port: 5173)

**Purpose**: React-based single-page application for fitness tracking with OAuth2 authentication.

**Project Structure**:
```
fitness-frontend/
├── public/
│   └── vite.svg
├── src/
│   ├── main.jsx              # Entry point
│   ├── App.jsx               # Main component
│   ├── authConfig.js         # Keycloak OAuth2 config
│   ├── components/
│   │   ├── ActivityForm.jsx
│   │   ├── ActivityList.jsx
│   │   └── ActivityDetail.jsx
│   ├── services/
│   │   └── api.js            # HTTP client
│   ├── store/
│   │   ├── store.js          # Redux store
│   │   └── authSlice.js      # Auth state
│   └── assets/
├── index.html
├── vite.config.js
├── package.json
└── eslint.config.js
```

**Technology Stack**:
```json
{
  "dependencies": {
    "react": "^19.2.0",                    // UI library
    "react-dom": "^19.2.0",                // DOM rendering
    "react-router": "^7.10.0",             // Routing
    "@reduxjs/toolkit": "^2.11.0",         // State management
    "react-redux": "^9.2.0",               // React-Redux bindings
    "@mui/material": "^7.3.5",             // UI components
    "@mui/icons-material": "^7.3.5",       // Material icons
    "@emotion/react": "^11.14.0",          // CSS-in-JS
    "@emotion/styled": "^11.14.1",         // Styled components
    "axios": "^1.13.2",                    // HTTP client
    "react-oauth2-code-pkce": "^1.23.4"    // OAuth2 PKCE
  },
  "devDependencies": {
    "vite": "^7.2.4",                      // Build tool
    "@vitejs/plugin-react": "^5.1.1",      // React plugin
    "eslint": "^9.39.1"                    // Linter
  }
}
```

**Main Entry Point** (main.jsx):
```jsx
import React from 'react'
import ReactDOM from 'react-dom/client'
import { Provider } from 'react-redux'
import { store } from './store/store'
import App from './App'

// React 18+ rendering
const root = ReactDOM.createRoot(document.getElementById('root'))
root.render(
  <Provider store={store}>
    <App />
  </Provider>
)
```

**Redux Store Configuration** (store/store.js):
```javascript
import { configureStore } from "@reduxjs/toolkit";
import authReducer from "./authSlice";

export const store = configureStore({
    reducer: {
        auth: authReducer,  // Auth state slice
    },
})
```

**Auth Slice** (store/authSlice.js):
```javascript
import { createSlice } from '@reduxjs/toolkit'

const authSlice = createSlice({
  name: 'auth',
  initialState: {
    user: JSON.parse(localStorage.getItem('user')) || null,
    token: localStorage.getItem('token') || null,
    userId: localStorage.getItem('userId') || null,
  },
  reducers: {
    setCredentials: (state, action) => {
      const { user, token, userId } = action.payload;
      state.user = user;
      state.token = token;
      state.userId = userId;
      
      // Persist to localStorage
      localStorage.setItem('user', JSON.stringify(user));
      localStorage.setItem('token', token);
      localStorage.setItem('userId', userId);
    },
    logout: (state) => {
      state.user = null;
      state.token = null;
      state.userId = null;
      
      // Clear localStorage
      localStorage.removeItem('user');
      localStorage.removeItem('token');
      localStorage.removeItem('userId');
    },
  },
})

export const { setCredentials, logout } = authSlice.actions;
export default authSlice.reducer;
```

**OAuth2 Configuration** (authConfig.js):
```javascript
export const authConfig = {
  clientId: 'oauth2-pkce-client',
  authorizationEndpoint: 'http://localhost:8181/realms/fitness-app/protocol/openid-connect/auth',
  tokenEndpoint: 'http://localhost:8181/realms/fitness-app/protocol/openid-connect/token',
  redirectUri: 'http://localhost:5173',
  scope: 'openid profile email offline_access',
  onRefreshTokenExpire: (event) => event.logIn(),  // Auto re-login on token expiry
}
```

**HTTP Client Configuration** (services/api.js):
```javascript
import axios from "axios"

const API_URL = 'http://localhost:9901/api'  // Gateway URL

const api = axios.create({
    baseURL: API_URL
});

// Request Interceptor - Add auth headers to every request
api.interceptors.request.use((config) => {
    const userId = localStorage.getItem('userId');
    const token = localStorage.getItem('token');
    
    if (token) {
        config.headers['Authorization'] = `Bearer ${token}`;
    }
    
    if (userId) {
        config.headers['X-User-ID'] = userId;
    }
    
    return config;
});

// Response Interceptor - Handle errors globally
api.interceptors.response.use(
    response => response,
    error => {
        if (error.response?.status === 401) {
            // Unauthorized - redirect to login
            localStorage.clear();
            window.location.href = '/login';
        }
        return Promise.reject(error);
    }
);

// API functions
export const getActivities = () => api.get('/activities');
export const addActivity = (activity) => api.post('/activities', activity);
export const getActivityDetail = (id) => api.get(`/recommendations/activity/${id}`);
```

**Activity Form Component** (components/ActivityForm.jsx):
```jsx
import { Box, Button, FormControl, InputLabel, MenuItem, Select, TextField } from '@mui/material'
import React, { useState } from 'react'
import { addActivity } from '../services/api';

const ActivityForm = ({ onActivityAdded }) => {
  
  const [activity, setActivity] = useState({
    type: "RUNNING",
    duration: '',
    caloriesBurn: '',
    additionalMetrics: {}
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    try {
      await addActivity(activity);
      onActivityAdded();  // Callback to refresh list
      
      // Reset form
      setActivity({
        type: "RUNNING",
        duration: '',
        caloriesBurn: '',
        additionalMetrics: {}
      });
    } catch (error) {
      console.error('Error adding activity:', error);
      alert('Failed to add activity');
    }
  }

  return (
    <Box component="form" sx={{ mb: 2 }} onSubmit={handleSubmit}>
      <FormControl fullWidth sx={{ mb: 2 }}>
        <InputLabel>Activity Type</InputLabel>
        <Select
          value={activity.type}
          onChange={(e) => setActivity({...activity, type: e.target.value})}
        >
          <MenuItem value="RUNNING">Running</MenuItem>
          <MenuItem value="WALKING">Walking</MenuItem>
          <MenuItem value="CYCLING">Cycling</MenuItem>
          <MenuItem value="SWIMMING">Swimming</MenuItem>
          <MenuItem value="WEIGHTLIFTING">Weightlifting</MenuItem>
          <MenuItem value="YOGA">Yoga</MenuItem>
        </Select>
      </FormControl>
      
      <TextField
        fullWidth
        label="Duration (Minutes)"
        type='number'
        sx={{ mb: 2 }}
        value={activity.duration}
        onChange={(e) => setActivity({...activity, duration: e.target.value})}
        required
      />

      <TextField
        fullWidth
        label="Calories Burned"
        type='number'
        sx={{ mb: 2 }}
        value={activity.caloriesBurn}
        onChange={(e) => setActivity({...activity, caloriesBurn: e.target.value})}
        required
      />

      <Button type='submit' variant='contained' color='primary'>
        Add Activity
      </Button>
    </Box>
  )
}

export default ActivityForm
```

**Activity List Component** (components/ActivityList.jsx):
```jsx
import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router';
import { Card, CardContent, Grid, Typography } from '@mui/material';
import { getActivities } from '../services/api';

const ActivityList = () => {
  
  const [activities, setActivities] = useState([]);
  const navigate = useNavigate();

  const fetchActivities = async () => {
    try {
      const response = await getActivities();
      setActivities(response.data);
    } catch (error) {
      console.error('Error fetching activities:', error);
    }
  }

  useEffect(() => {
    fetchActivities();
  }, []);

  return (
    <Grid container spacing={2}>
      {activities.map((activity) => (
        <Grid item xs={12} sm={6} md={4} key={activity.id}>
          <Card
            sx={{ cursor: 'pointer', '&:hover': { boxShadow: 6 } }}
            onClick={() => navigate(`/activities/${activity.id}`)}
          >
            <CardContent>
              <Typography variant='h6' gutterBottom>
                {activity.type}
              </Typography>
              <Typography color="text.secondary">
                Duration: {activity.duration} minutes
              </Typography>
              <Typography color="text.secondary">
                Calories: {activity.caloriesBurn}
              </Typography>
              <Typography variant='caption' display='block' sx={{ mt: 1 }}>
                {new Date(activity.createdAt).toLocaleDateString()}
              </Typography>
            </CardContent>
          </Card>
        </Grid>
      ))}
    </Grid>
  )
}

export default ActivityList
```

**Activity Detail Component** (components/ActivityDetail.jsx):
```jsx
import React, { useEffect, useState } from 'react'
import { useParams } from 'react-router'
import { Box, Card, CardContent, CircularProgress, Typography } from '@mui/material'
import { getActivityDetail } from '../services/api'

const ActivityDetail = () => {
  
  const { id } = useParams();
  const [recommendation, setRecommendation] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchRecommendation = async () => {
      try {
        const response = await getActivityDetail(id);
        setRecommendation(response.data);
      } catch (error) {
        console.error('Error fetching recommendation:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchRecommendation();
  }, [id]);

  if (loading) {
    return (
      <Box display='flex' justifyContent='center' mt={4}>
        <CircularProgress />
      </Box>
    );
  }

  if (!recommendation) {
    return (
      <Typography variant='h6' align='center' mt={4}>
        Recommendation not found. AI is still processing...
      </Typography>
    );
  }

  return (
    <Box sx={{ maxWidth: 800, mx: 'auto', mt: 4 }}>
      <Card>
        <CardContent>
          <Typography variant='h5' gutterBottom color='primary'>
            AI Recommendation
          </Typography>
          
          <Typography variant='body1' paragraph>
            {recommendation.recommendation}
          </Typography>
          
          <Typography variant='caption' color='text.secondary'>
            Generated: {new Date(recommendation.generatedAt).toLocaleString()}
          </Typography>
        </CardContent>
      </Card>
    </Box>
  )
}

export default ActivityDetail
```

**Main App Component** (App.jsx):
```jsx
import { useState } from 'react'
import { BrowserRouter as Router, Navigate, Route, Routes } from 'react-router'
import { Container, AppBar, Toolbar, Typography, Button } from '@mui/material'
import { FitnessCenter } from '@mui/icons-material'
import ActivityForm from './components/ActivityForm'
import ActivityList from './components/ActivityList'
import ActivityDetail from './components/ActivityDetail'
import './App.css'

function App() {
  const [refreshList, setRefreshList] = useState(0);

  const handleActivityAdded = () => {
    setRefreshList(prev => prev + 1);  // Trigger list refresh
  };

  return (
    <Router>
      <AppBar position="static">
        <Toolbar>
          <FitnessCenter sx={{ mr: 2 }} />
          <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
            Fitness Tracker
          </Typography>
          <Button color="inherit">Logout</Button>
        </Toolbar>
      </AppBar>

      <Container maxWidth="lg" sx={{ mt: 4 }}>
        <Routes>
          <Route path="/" element={
            <>
              <Typography variant="h4" gutterBottom>
                Track Your Activity
              </Typography>
              <ActivityForm onActivityAdded={handleActivityAdded} />
              <Typography variant="h5" sx={{ mt: 4, mb: 2 }}>
                Your Activities
              </Typography>
              <ActivityList key={refreshList} />
            </>
          } />
          
          <Route path="/activities/:id" element={<ActivityDetail />} />
          
          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </Container>
    </Router>
  )
}

export default App
```

**Vite Configuration** (vite.config.js):
```javascript
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:9901',
        changeOrigin: true,
      }
    }
  }
})
```

**Learning Points - Frontend**:

**React Concepts**:
- ✅ **Functional Components**: Modern React (no classes)
- ✅ **Hooks**: useState, useEffect, useNavigate, useParams
- ✅ **Props**: Parent-child communication
- ✅ **State Management**: Redux for global state, local state for UI

**Redux Toolkit**:
- ✅ **Slices**: Combine reducer + actions
- ✅ **configureStore**: Setup with good defaults
- ✅ **Immer Integration**: "Mutate" state directly in reducers

**Material-UI**:
- ✅ **Components**: Card, TextField, Button, Grid, Typography
- ✅ **sx prop**: Inline styling with theme access
- ✅ **Responsive**: Grid system for mobile/tablet/desktop

**Axios**:
- ✅ **Interceptors**: Add auth headers automatically
- ✅ **Base URL**: Centralized API configuration
- ✅ **Error Handling**: Global error interceptor

**React Router**:
- ✅ **Routes**: Define application routes
- ✅ **useNavigate**: Programmatic navigation
- ✅ **useParams**: Extract URL parameters

**OAuth2 PKCE Flow**:
```
1. User clicks "Login"
   ↓
2. Redirect to Keycloak with code_challenge
   ↓
3. User authenticates
   ↓
4. Redirect back with authorization code
   ↓
5. Exchange code + code_verifier for tokens
   ↓
6. Store access_token and refresh_token
   ↓
7. Include Bearer token in all API requests
```

---

## 💾 Database Design & Schemas

### PostgreSQL Schema (User Service)

**Database**: `fitness-userservice`

**Users Table**:
```sql
CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,              -- UUID
    keycloak_id VARCHAR(255),                -- Keycloak user ID
    email VARCHAR(255) UNIQUE NOT NULL,      -- Login email
    password VARCHAR(255) NOT NULL,          -- BCrypt hashed password
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    role VARCHAR(20) DEFAULT 'USER',         -- USER or ADMIN
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_keycloak_id ON users(keycloak_id);
```

**Sample Data**:
```sql
INSERT INTO users (id, email, password, first_name, last_name, role)
VALUES 
    ('550e8400-e29b-41d4-a716-446655440000',
     'john@example.com',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',  -- hashed
     'John',
     'Doe',
     'USER');
```

**Why PostgreSQL for Users?**
- ✅ ACID compliance (transactions)
- ✅ Referential integrity
- ✅ Complex queries (joins, aggregations)
- ✅ Strong consistency
- ✅ Mature ecosystem

---

### MongoDB Collections (Activity & AI Services)

**Database**: `ActivityService`

**Activities Collection**:
```javascript
{
  "_id": ObjectId("674fc8e1f123456789abcdef"),
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "type": "RUNNING",
  "duration": 30,                    // minutes
  "caloriesBurn": 250,
  "startTime": ISODate("2023-12-04T10:30:00Z"),
  "additionalMetrics": {
    "distance": 5.2,                 // km
    "avgPace": 5.77,                 // min/km
    "maxHeartRate": 165,             // bpm
    "route": {
      "start": { "lat": 40.7128, "lng": -74.0060 },
      "end": { "lat": 40.7489, "lng": -73.9680 }
    },
    "weather": {
      "temp": 22,                    // celsius
      "condition": "Sunny"
    }
  },
  "createdAt": ISODate("2023-12-04T11:00:00Z"),
  "updatedAt": ISODate("2023-12-04T11:00:00Z")
}
```

**Indexes**:
```javascript
db.Activities.createIndex({ "userId": 1, "createdAt": -1 })  // User's recent activities
db.Activities.createIndex({ "type": 1 })                      // Activity type filtering
db.Activities.createIndex({ "createdAt": -1 })                // Recent activities
```

**Database**: `aiservice-db`

**Recommendations Collection**:
```javascript
{
  "_id": ObjectId("674fc8e2a123456789abcdef"),
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "activityId": "674fc8e1f123456789abcdef",
  "recommendation": "Excellent running session! You maintained a steady pace of 5:46 min/km, which is great for endurance building. To improve further:\n\n1. What you did well: Consistent pacing throughout the 30-minute run shows good endurance.\n\n2. Areas for improvement: Try incorporating interval training once a week to boost your speed.\n\n3. Next steps: Aim for a 35-minute run next time, maintaining the same pace. Consider adding a 5-minute cool-down walk.\n\nKeep up the fantastic work! Your dedication is paying off.",
  "generatedAt": ISODate("2023-12-04T11:01:30Z"),
  "metrics": {
    "paceQuality": "good",
    "durationQuality": "moderate",
    "consistencyScore": 8.5
  }
}
```

**Indexes**:
```javascript
db.Recommendations.createIndex({ "userId": 1 })
db.Recommendations.createIndex({ "activityId": 1 }, { unique: true })
```

**Why MongoDB for Activities & Recommendations?**
- ✅ Flexible schema (different activity types have different metrics)
- ✅ High write throughput (frequent activity logging)
- ✅ Embedded documents (nested data without joins)
- ✅ Horizontal scaling (sharding)
- ✅ Natural fit for JSON REST API

**Schema Comparison**:
```
PostgreSQL (Users):
- Fixed schema
- Strong relationships
- ACID transactions
- Complex queries

MongoDB (Activities):
- Flexible schema
- Document-oriented
- High performance writes
- Easy to evolve
```

---

## 📡 Complete API Reference

### Gateway Base URL
```
http://localhost:9901
```

All requests go through the API Gateway, which handles:
- ✅ JWT validation
- ✅ Service routing
- ✅ Load balancing
- ✅ Adding X-User-ID header

---

### User Service APIs

#### 1. Register User
```http
POST /api/users/register
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "SecurePassword123",
  "firstName": "John",
  "lastName": "Doe"
}

Response: 200 OK
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER"
}
```

#### 2. Get User Profile
```http
GET /api/users/{userId}
Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER"
}
```

#### 3. Validate User (Internal)
```http
GET /api/users/{userId}/validate
Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
true
```

---

### Activity Service APIs

#### 1. Track Activity
```http
POST /api/activities
Authorization: Bearer <JWT_TOKEN>
X-User-ID: 550e8400-e29b-41d4-a716-446655440000
Content-Type: application/json

{
  "type": "RUNNING",
  "duration": 30,
  "caloriesBurn": 250,
  "additionalMetrics": {
    "distance": 5.2,
    "avgPace": 5.77
  }
}

Response: 200 OK
{
  "id": "674fc8e1f123456789abcdef",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "type": "RUNNING",
  "duration": 30,
  "caloriesBurn": 250,
  "createdAt": "2023-12-04T11:00:00Z"
}
```

#### 2. Get User Activities
```http
GET /api/activities
Authorization: Bearer <JWT_TOKEN>
X-User-ID: 550e8400-e29b-41d4-a716-446655440000

Response: 200 OK
[
  {
    "id": "674fc8e1f123456789abcdef",
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "type": "RUNNING",
    "duration": 30,
    "caloriesBurn": 250,
    "createdAt": "2023-12-04T11:00:00Z"
  },
  {
    "id": "674fc8e1f123456789abcd00",
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "type": "CYCLING",
    "duration": 45,
    "caloriesBurn": 320,
    "createdAt": "2023-12-03T10:30:00Z"
  }
]
```

---

### AI Service APIs

#### 1. Get User Recommendations
```http
GET /api/recommendations/user/{userId}
Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
[
  {
    "id": "674fc8e2a123456789abcdef",
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "activityId": "674fc8e1f123456789abcdef",
    "recommendation": "Excellent running session! ...",
    "generatedAt": "2023-12-04T11:01:30Z"
  }
]
```

#### 2. Get Activity Recommendation
```http
GET /api/recommendations/activity/{activityId}
Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
{
  "id": "674fc8e2a123456789abcdef",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "activityId": "674fc8e1f123456789abcdef",
  "recommendation": "Excellent running session! You maintained a steady pace...",
  "generatedAt": "2023-12-04T11:01:30Z",
  "metrics": {
    "paceQuality": "good",
    "durationQuality": "moderate",
    "consistencyScore": 8.5
  }
}
```

---

### Error Responses

**400 Bad Request**:
```json
{
  "timestamp": "2023-12-04T11:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed: email is required"
}
```

**401 Unauthorized**:
```json
{
  "timestamp": "2023-12-04T11:00:00Z",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid or expired JWT token"
}
```

**404 Not Found**:
```json
{
  "timestamp": "2023-12-04T11:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "User not found"
}
```

**500 Internal Server Error**:
```json
{
  "timestamp": "2023-12-04T11:00:00Z",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred"
}
```

---

## 🚀 Local Environment Setup

### Prerequisites Installation

#### 1. **Java Development Kit (JDK) 17+**
```bash
# Check installation
java -version

# Download from:
# https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html
# or use OpenJDK:
# https://adoptium.net/
```

#### 2. **Maven 3.8+**
```bash
# Check installation
mvn -version

# Download from:
# https://maven.apache.org/download.cgi
```

#### 3. **Node.js 18+ and npm**
```bash
# Check installation
node -version
npm -version

# Download from:
# https://nodejs.org/
```

#### 4. **PostgreSQL 14+**
```bash
# Windows: Download installer
# https://www.postgresql.org/download/windows/

# macOS: Using Homebrew
brew install postgresql@14
brew services start postgresql@14

# Linux: Using apt
sudo apt-get install postgresql-14

# Create database
psql -U postgres
CREATE DATABASE "fitness-userservice";
\q
```

#### 5. **MongoDB 6+**
```bash
# Windows: Download MSI installer
# https://www.mongodb.com/try/download/community

# macOS: Using Homebrew
brew tap mongodb/brew
brew install mongodb-community@6.0
brew services start mongodb-community@6.0

# Linux: Using apt
wget -qO - https://www.mongodb.org/static/pgp/server-6.0.asc | sudo apt-key add -
echo "deb [ arch=amd64,arm64 ] https://repo.mongodb.org/apt/ubuntu focal/mongodb-org/6.0 multiverse" | sudo tee /etc/apt/sources.list.d/mongodb-org-6.0.list
sudo apt-get update
sudo apt-get install -y mongodb-org
sudo systemctl start mongod

# Verify MongoDB
mongosh
show dbs
exit
```

#### 6. **Apache Kafka**

**Option A: Docker (Recommended)**
```bash
# Create docker-compose.yml
version: '3'
services:
  zookeeper:
    image: confluentinc/cp-zookeeper:latest
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
    ports:
      - "2181:2181"

  kafka:
    image: confluentinc/cp-kafka:latest
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1

# Start Kafka
docker-compose up -d
```

**Option B: Manual Installation**
```bash
# Download Kafka
# https://kafka.apache.org/downloads

# Extract
tar -xzf kafka_2.13-3.6.0.tgz
cd kafka_2.13-3.6.0

# Start Zookeeper (Terminal 1)
bin/zookeeper-server-start.sh config/zookeeper.properties
# Windows: bin\windows\zookeeper-server-start.bat config\zookeeper.properties

# Start Kafka (Terminal 2)
bin/kafka-server-start.sh config/server.properties
# Windows: bin\windows\kafka-server-start.bat config\server.properties

# Create topic (Terminal 3)
bin/kafka-topics.sh --create --topic activity-event --bootstrap-server localhost:9092
# Windows: bin\windows\kafka-topics.bat --create --topic activity-event --bootstrap-server localhost:9092
```

#### 7. **Keycloak**

**Option A: Docker (Recommended)**
```bash
docker run -d \
  --name keycloak \
  -p 8181:8080 \
  -e KEYCLOAK_ADMIN=admin \
  -e KEYCLOAK_ADMIN_PASSWORD=admin \
  quay.io/keycloak/keycloak:latest \
  start-dev
```

**Option B: Standalone**
```bash
# Download from:
# https://www.keycloak.org/downloads

# Extract and run
bin/kc.sh start-dev --http-port=8181
# Windows: bin\kc.bat start-dev --http-port=8181
```

**Keycloak Configuration**:
1. Open http://localhost:8181
2. Login with admin/admin
3. Create Realm: `fitness-app`
4. Create Client:
   - Client ID: `oauth2-pkce-client`
   - Client Protocol: `openid-connect`
   - Access Type: `public`
   - Valid Redirect URIs: `http://localhost:5173/*`
   - Web Origins: `http://localhost:5173`
   - Standard Flow Enabled: ON
   - Direct Access Grants Enabled: ON

#### 8. **Google Gemini API Key**
```bash
# Get API key from:
# https://ai.google.dev/

# Set environment variable
# Windows PowerShell:
$env:GEMINI_KEY="your-api-key-here"
$env:GEMINI_URL="https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent"

# Linux/Mac:
export GEMINI_KEY="your-api-key-here"
export GEMINI_URL="https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent"
```

---

## ▶️ Running the Application

### Step-by-Step Startup

**⚠️ IMPORTANT: Start services in this exact order!**

#### 1. **Start Infrastructure Services**

```bash
# Terminal 1: PostgreSQL (if not running as service)
# Should already be running

# Terminal 2: MongoDB (if not running as service)
mongod

# Terminal 3: Zookeeper (if using manual Kafka)
cd kafka_2.13-3.6.0
bin/zookeeper-server-start.sh config/zookeeper.properties

# Terminal 4: Kafka (if using manual Kafka)
bin/kafka-server-start.sh config/server.properties

# Terminal 5: Keycloak (if using standalone)
cd keycloak
bin/kc.sh start-dev --http-port=8181
```

#### 2. **Start Config Server** (MUST BE FIRST!)

```bash
cd configserver/configserver
mvn clean install
mvn spring-boot:run

# Wait for: "Started ConfigserverApplication"
# Verify: http://localhost:8808/actuator/health
```

#### 3. **Start Eureka Server**

```bash
cd eureka/eureka
mvn clean install
mvn spring-boot:run

# Wait for: "Started EurekaApplication"
# Verify: http://localhost:8761
```

#### 4. **Start User Service**

```bash
cd userservice/userservice
mvn clean install
mvn spring-boot:run

# Wait for: "Started UserserviceApplication"
# Check Eureka: http://localhost:8761 → Should see USER-SERVICE
```

#### 5. **Start Activity Service**

```bash
cd activityservice/activityservice
mvn clean install
mvn spring-boot:run

# Wait for: "Started ActivityserviceApplication"
# Check Eureka: Should see ACTIVITY-SERVICE
```

#### 6. **Start AI Service**

```bash
cd aiservice/aiservice

# Set environment variables first!
export GEMINI_KEY="your-api-key"
export GEMINI_URL="https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent"

mvn clean install
mvn spring-boot:run

# Wait for: "Started AiserviceApplication"
# Check Eureka: Should see AI-SERVICE
```

#### 7. **Start API Gateway**

```bash
cd gateway/gateway
mvn clean install
mvn spring-boot:run

# Wait for: "Started GatewayApplication"
# Check Eureka: Should see GATEWAY-SERVICE
# Verify: http://localhost:9901/actuator/health
```

#### 8. **Start Frontend**

```bash
cd fitness-frontend

# Install dependencies (first time only)
npm install

# Start dev server
npm run dev

# Access: http://localhost:5173
```

---

## ✅ Testing & Verification

### 1. Check All Services Running

**Eureka Dashboard**: http://localhost:8761
```
Should show:
✓ USER-SERVICE
✓ ACTIVITY-SERVICE
✓ AI-SERVICE
✓ GATEWAY-SERVICE
```

### 2. Test User Registration

```bash
curl -X POST http://localhost:9901/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }'

# Should return:
{
  "id": "some-uuid",
  "email": "test@example.com",
  "firstName": "Test",
  "lastName": "User",
  "role": "USER"
}
```

### 3. Test Activity Tracking

```bash
# First, get JWT token from Keycloak
# Then:

curl -X POST http://localhost:9901/api/activities \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "X-User-ID: your-user-id" \
  -d '{
    "type": "RUNNING",
    "duration": 30,
    "caloriesBurn": 250
  }'
```

### 4. Check Kafka Message Flow

```bash
# Terminal 1: Kafka consumer
kafka-console-consumer.sh --topic activity-event --from-beginning --bootstrap-server localhost:9092

# Terminal 2: Track an activity
# You should see the activity message in consumer
```

### 5. Verify AI Recommendation

```bash
# Wait 5-10 seconds after tracking activity

curl http://localhost:9901/api/recommendations/activity/{activityId} \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Should return AI-generated recommendation
```

### 6. Check Database Data

**PostgreSQL**:
```sql
psql -U postgres -d fitness-userservice
SELECT * FROM users;
```

**MongoDB**:
```bash
mongosh
use ActivityService
db.Activities.find().pretty()

use aiservice-db
db.Recommendations.find().pretty()
```

---

## 🔧 Service Ports Reference

| Service | Port | URL | Dashboard |
|---------|------|-----|-----------|
| **Eureka Server** | 8761 | http://localhost:8761 | ✅ Web UI |
| **Config Server** | 8808 | http://localhost:8808 | ❌ |
| **API Gateway** | 9901 | http://localhost:9901 | ❌ |
| **User Service** | 9091 | http://localhost:9091 | ❌ |
| **Activity Service** | 8081 | http://localhost:8081 | ❌ |
| **AI Service** | 8087 | http://localhost:8087 | ❌ |
| **Frontend** | 5173 | http://localhost:5173 | ✅ Web UI |
| **Keycloak** | 8181 | http://localhost:8181 | ✅ Admin Console |
| **PostgreSQL** | 5432 | localhost:5432 | ❌ |
| **MongoDB** | 27017 | localhost:27017 | ❌ |
| **Kafka** | 9092 | localhost:9092 | ❌ |
| **Zookeeper** | 2181 | localhost:2181 | ❌ |

---

## 🐛 Troubleshooting Guide

### Common Issues & Solutions

#### 1. **Service Not Registering with Eureka**

**Symptoms**: Service starts but doesn't appear in Eureka dashboard

**Solutions**:
```bash
# Check Eureka is running
curl http://localhost:8761/actuator/health

# Check service configuration
# Verify application.yml has:
eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/

# Check network connectivity
ping localhost

# Restart service after Eureka is fully up
```

#### 2. **Config Server Connection Failed**

**Symptoms**: Service fails with "Could not resolve placeholder"

**Solutions**:
```bash
# Ensure Config Server started FIRST
# Check Config Server is running:
curl http://localhost:8808/actuator/health

# Verify service has:
spring:
  config:
    import: optional:configserver:http://localhost:8808

# Check config file exists:
ls configserver/src/main/resources/config/user-service.yml
```

#### 3. **Database Connection Error**

**PostgreSQL**:
```bash
# Check PostgreSQL is running
sudo systemctl status postgresql  # Linux
brew services list  # macOS

# Test connection
psql -U postgres -d fitness-userservice

# Check credentials in config/user-service.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fitness-userservice
    username: postgres
    password: YOUR_PASSWORD  # Update this!
```

**MongoDB**:
```bash
# Check MongoDB is running
sudo systemctl status mongod  # Linux
brew services list  # macOS

# Test connection
mongosh

# Check MongoDB URI in config
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017
      database: ActivityService
```

#### 4. **Kafka Connection Issues**

**Symptoms**: "Connection to node -1 could not be established"

**Solutions**:
```bash
# Check Zookeeper is running
netstat -an | grep 2181

# Check Kafka is running
netstat -an | grep 9092

# Verify Kafka logs
tail -f kafka/logs/server.log

# Create topic manually
kafka-topics.sh --create --topic activity-event --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

#### 5. **Keycloak Authentication Errors**

**Symptoms**: "401 Unauthorized" or "Invalid token"

**Solutions**:
```bash
# Check Keycloak is running
curl http://localhost:8181

# Verify realm exists
# Login to http://localhost:8181 → Check "fitness-app" realm

# Check client configuration
# Client ID: oauth2-pkce-client
# Valid Redirect URIs: http://localhost:5173/*
# Web Origins: http://localhost:5173

# Check JWT configuration in gateway
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: http://localhost:8181/realms/fitness-app/protocol/openid-connect/certs
```

#### 6. **Frontend CORS Errors**

**Symptoms**: "CORS policy: No 'Access-Control-Allow-Origin' header"

**Solutions**:
```javascript
// Gateway handles CORS automatically
// Ensure frontend calls Gateway, not services directly
const API_URL = 'http://localhost:9901/api'  // ✅ Correct

// NOT this:
const API_URL = 'http://localhost:9091/api'  // ❌ Wrong
```

#### 7. **Gemini AI API Errors**

**Symptoms**: "API key not valid" or "403 Forbidden"

**Solutions**:
```bash
# Verify API key is set
echo $GEMINI_KEY  # Linux/Mac
echo $env:GEMINI_KEY  # Windows PowerShell

# Get new API key from:
# https://ai.google.dev/

# Check AI Service logs
tail -f aiservice/logs/spring.log

# Test Gemini API directly
curl -X POST \
  "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=YOUR_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{"contents":[{"parts":[{"text":"Hello"}]}]}'
```

#### 8. **Port Already in Use**

**Symptoms**: "Port 8761 is already in use"

**Solutions**:
```bash
# Find process using port (Linux/Mac)
lsof -i :8761
kill -9 <PID>

# Windows
netstat -ano | findstr :8761
taskkill /PID <PID> /F

# Change port in application.yml
server:
  port: 8762  # Use different port
```

---

## 🎓 Key Takeaways & Best Practices

### Microservices Architecture Lessons

**1. Service Independence**
```
✅ DO: Each service has its own database
✅ DO: Services communicate via APIs/events
✅ DO: Deploy services independently

❌ DON'T: Share databases between services
❌ DON'T: Tight coupling between services
❌ DON'T: Synchronous chains (A→B→C→D)
```

**2. Data Management**
```
✅ DO: Use appropriate database for each service
   - PostgreSQL for transactional data
   - MongoDB for flexible schemas
   
✅ DO: Accept eventual consistency
✅ DO: Use events for data synchronization

❌ DON'T: Distributed transactions (2PC)
❌ DON'T: Direct database access across services
```

**3. Communication Patterns**
```
Synchronous (REST):
- Use for: Read operations, critical updates
- Pros: Simple, immediate response
- Cons: Coupling, cascading failures

Asynchronous (Kafka):
- Use for: Events, notifications, analytics
- Pros: Decoupled, scalable, resilient
- Cons: Eventual consistency, complexity
```

**4. Security**
```
✅ DO: Centralize authentication (Gateway + Keycloak)
✅ DO: Use JWT for stateless auth
✅ DO: Validate tokens at gateway
✅ DO: Use HTTPS in production

❌ DON'T: Store passwords in plaintext
❌ DON'T: Implement auth in each service
❌ DON'T: Share secrets in code
```

**5. Configuration Management**
```
✅ DO: Externalize configuration (Config Server)
✅ DO: Use environment variables for secrets
✅ DO: Have environment-specific configs

❌ DON'T: Hardcode values
❌ DON'T: Commit secrets to Git
❌ DON'T: Different code for different envs
```

**6. Service Discovery**
```
✅ DO: Use service names, not IPs
✅ DO: Implement health checks
✅ DO: Handle service failures gracefully

❌ DON'T: Hardcode service URLs
❌ DON'T: Assume services are always available
```

### Spring Boot Best Practices

**1. Dependency Injection**
```java
// ✅ Constructor Injection (Recommended)
@Service
@RequiredArgsConstructor  // Lombok
public class UserService {
    private final UserRepository repository;
}

// ❌ Field Injection (Avoid)
@Autowired
private UserRepository repository;
```

**2. Exception Handling**
```java
// ✅ Global Exception Handler
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(404).body(new ErrorResponse(ex.getMessage()));
    }
}
```

**3. DTO Pattern**
```java
// ✅ Separate DTOs from Entities
public record UserRequest(String email, String password) {}
public record UserResponse(String id, String email) {}

// ❌ Don't expose entities directly
@GetMapping
public User getUser() { return user; }  // Exposes password!
```

**4. Validation**
```java
// ✅ Use Bean Validation
public record RegisterRequest(
    @Email @NotBlank String email,
    @Size(min = 8) String password
) {}

@PostMapping
public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request)
```

### Frontend Best Practices

**1. State Management**
```javascript
// ✅ Redux for global state
const { user, token } = useSelector(state => state.auth);

// ✅ useState for local state
const [activities, setActivities] = useState([]);
```

**2. API Calls**
```javascript
// ✅ Centralized API client
import { getActivities } from '../services/api';

// ✅ Handle loading and errors
const [loading, setLoading] = useState(true);
const [error, setError] = useState(null);
```

**3. Component Structure**
```jsx
// ✅ Small, focused components
<ActivityForm onSubmit={handleSubmit} />
<ActivityList activities={activities} />

// ❌ Avoid god components with 1000 lines
```

### Performance Optimization

**1. Database Indexing**
```javascript
// ✅ Index frequently queried fields
db.Activities.createIndex({ "userId": 1, "createdAt": -1 })
```

**2. Caching**
```java
// ✅ Cache frequently accessed data
@Cacheable("users")
public User findById(String id) { ... }
```

**3. Async Processing**
```java
// ✅ Use Kafka for heavy operations
kafkaTemplate.send("activity-event", activity);  // Non-blocking
```

### Production Considerations

**1. Monitoring**
```
- Spring Boot Actuator (health, metrics)
- ELK Stack (logs aggregation)
- Prometheus + Grafana (metrics)
- Distributed tracing (Sleuth + Zipkin)
```

**2. Resilience**
```
- Circuit Breaker (Resilience4j)
- Retry logic
- Timeouts
- Fallbacks
```

**3. Deployment**
```
- Docker containers
- Kubernetes orchestration
- CI/CD pipeline
- Blue-green deployments
```

---

## 🎯 What You've Learned

### Core Concepts
✅ Microservices architecture principles
✅ Service discovery with Eureka
✅ API Gateway pattern
✅ Externalized configuration
✅ Event-driven architecture with Kafka
✅ OAuth2 + JWT security
✅ Database per service pattern
✅ Inter-service communication

### Technologies Mastered
✅ Spring Boot 3.x
✅ Spring Cloud (Eureka, Gateway, Config)
✅ Spring Data (JPA, MongoDB)
✅ Spring Security (OAuth2)
✅ Apache Kafka
✅ Keycloak
✅ React 19
✅ Redux Toolkit
✅ Material-UI

### Skills Acquired
✅ Building RESTful APIs
✅ Microservices design and implementation
✅ Database design (SQL + NoSQL)
✅ Event-driven programming
✅ OAuth2 authentication
✅ Frontend development with React
✅ State management with Redux
✅ Docker containerization
✅ Troubleshooting distributed systems

---

## 🚀 Next Steps

### Immediate Enhancements
1. **Add Circuit Breaker**: Use Resilience4j for fault tolerance
2. **Implement Pagination**: Large activity lists need pagination
3. **Add Caching**: Redis for frequently accessed data
4. **API Rate Limiting**: Protect services from abuse
5. **Request Validation**: More robust input validation

### Advanced Topics
1. **Distributed Tracing**: Sleuth + Zipkin for request tracing
2. **Centralized Logging**: ELK Stack (Elasticsearch, Logstash, Kibana)
3. **Service Mesh**: Istio for advanced networking
4. **API Documentation**: Swagger/OpenAPI
5. **GraphQL**: Alternative to REST

### Production Readiness
1. **Containerization**: Create Dockerfiles for all services
2. **Kubernetes Deployment**: K8s manifests for orchestration
3. **CI/CD Pipeline**: Jenkins/GitHub Actions
4. **Monitoring**: Prometheus + Grafana
5. **Load Testing**: JMeter or Gatling

---

## 📚 Additional Resources

### Documentation
- [Spring Boot Docs](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Cloud Docs](https://spring.io/projects/spring-cloud)
- [React Docs](https://react.dev/)
- [Kafka Docs](https://kafka.apache.org/documentation/)
- [Keycloak Docs](https://www.keycloak.org/documentation)

### Books
- "Microservices Patterns" by Chris Richardson
- "Building Microservices" by Sam Newman
- "Spring Microservices in Action" by John Carnell

### Online Courses
- Udemy: "Microservices with Spring Boot and Spring Cloud"
- Pluralsight: "Getting Started with Spring Cloud"
- LinkedIn Learning: "React Essential Training"

---

## 🎉 Congratulations!

You've built a complete production-grade microservices application from scratch! 

This project demonstrates:
- ✅ Modern microservices architecture
- ✅ Industry-standard technologies
- ✅ Real-world design patterns
- ✅ Scalable and maintainable code
- ✅ Security best practices

**You're now ready to build enterprise-level distributed systems!**

---

**Happy Coding! 🚀**
