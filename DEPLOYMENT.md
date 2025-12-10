# Deployment Guide

Complete guide for deploying the Workflow Automation System to various environments.

## 📋 Pre-Deployment Checklist

- [ ] Java 17+ installed
- [ ] Maven 3.6+ installed
- [ ] Database configured (MySQL or H2)
- [ ] Application properties configured
- [ ] Build successful (`mvnw clean package`)
- [ ] Tests passing (if implemented)
- [ ] Security configured (for production)

## 🚀 Deployment Options

### Option 1: Local Development

**Best for**: Testing, development

```bash
# Run with Maven
mvnw spring-boot:run

# Or run with Java
mvnw clean package
java -jar target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar
```

**Access**: http://localhost:8080

---

### Option 2: Standalone JAR

**Best for**: Simple production deployments

#### Build
```bash
mvnw clean package -DskipTests
```

#### Run
```bash
java -jar target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar
```

#### With Custom Configuration
```bash
java -jar target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar \
  --spring.datasource.url=jdbc:mysql://prod-db:3306/workflow_db \
  --spring.datasource.username=prod_user \
  --spring.datasource.password=secure_password \
  --server.port=8080
```

#### As Background Service (Linux)
```bash
nohup java -jar target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
```

---

### Option 3: Docker Container

**Best for**: Containerized deployments, cloud platforms

#### Create Dockerfile
```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### Build Image
```bash
mvnw clean package -DskipTests
docker build -t workflow-automation:latest .
```

#### Run Container
```bash
docker run -d \
  --name workflow-app \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/workflow_db \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=password \
  workflow-automation:latest
```

#### Docker Compose
Create `docker-compose.yml`:
```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: workflow_db
      MYSQL_USER: workflow_user
      MYSQL_PASSWORD: workflow_pass
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/workflow_db
      SPRING_DATASOURCE_USERNAME: workflow_user
      SPRING_DATASOURCE_PASSWORD: workflow_pass
    depends_on:
      - mysql

volumes:
  mysql_data:
```

Run with:
```bash
docker-compose up -d
```

---

### Option 4: AWS Elastic Beanstalk

**Best for**: AWS cloud deployments

#### Prerequisites
- AWS CLI installed
- EB CLI installed
- AWS account configured

#### Steps

1. **Initialize EB**:
```bash
eb init -p java-17 workflow-automation
```

2. **Create Environment**:
```bash
eb create workflow-prod
```

3. **Configure Database**:
```bash
eb setenv \
  SPRING_DATASOURCE_URL=jdbc:mysql://your-rds-endpoint:3306/workflow_db \
  SPRING_DATASOURCE_USERNAME=admin \
  SPRING_DATASOURCE_PASSWORD=your-password
```

4. **Deploy**:
```bash
mvnw clean package -DskipTests
eb deploy
```

5. **Open Application**:
```bash
eb open
```

---

### Option 5: Heroku

**Best for**: Quick cloud deployments

#### Prerequisites
- Heroku CLI installed
- Heroku account

#### Steps

1. **Create Heroku App**:
```bash
heroku create workflow-automation-app
```

2. **Add MySQL Add-on**:
```bash
heroku addons:create jawsdb:kitefin
```

3. **Configure Build**:
Create `Procfile`:
```
web: java -jar target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar --server.port=$PORT
```

Create `system.properties`:
```
java.runtime.version=17
```

4. **Deploy**:
```bash
git add .
git commit -m "Deploy to Heroku"
git push heroku main
```

5. **Open App**:
```bash
heroku open
```

---

### Option 6: Kubernetes

**Best for**: Large-scale, orchestrated deployments

#### Create Kubernetes Manifests

**deployment.yaml**:
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: workflow-automation
spec:
  replicas: 3
  selector:
    matchLabels:
      app: workflow-automation
  template:
    metadata:
      labels:
        app: workflow-automation
    spec:
      containers:
      - name: workflow-app
        image: workflow-automation:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          value: jdbc:mysql://mysql-service:3306/workflow_db
        - name: SPRING_DATASOURCE_USERNAME
          valueFrom:
            secretKeyRef:
              name: db-secret
              key: username
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: db-secret
              key: password
```

**service.yaml**:
```yaml
apiVersion: v1
kind: Service
metadata:
  name: workflow-service
spec:
  type: LoadBalancer
  ports:
  - port: 80
    targetPort: 8080
  selector:
    app: workflow-automation
```

**Deploy**:
```bash
kubectl apply -f deployment.yaml
kubectl apply -f service.yaml
```

---

## 🗄️ Database Setup

### MySQL Production Setup

#### 1. Install MySQL
```bash
# Ubuntu/Debian
sudo apt-get update
sudo apt-get install mysql-server

# CentOS/RHEL
sudo yum install mysql-server
```

#### 2. Secure Installation
```bash
sudo mysql_secure_installation
```

#### 3. Create Database and User
```sql
CREATE DATABASE workflow_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'workflow_user'@'%' IDENTIFIED BY 'secure_password_here';
GRANT ALL PRIVILEGES ON workflow_db.* TO 'workflow_user'@'%';
FLUSH PRIVILEGES;
```

#### 4. Configure Remote Access (if needed)
Edit `/etc/mysql/mysql.conf.d/mysqld.cnf`:
```ini
bind-address = 0.0.0.0
```

Restart MySQL:
```bash
sudo systemctl restart mysql
```

### PostgreSQL Alternative

If using PostgreSQL instead:

#### 1. Update pom.xml
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

#### 2. Update application.properties
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/workflow_db
spring.datasource.username=workflow_user
spring.datasource.password=secure_password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

---

## ⚙️ Configuration

### Production application.properties

Create `application-prod.properties`:
```properties
# Server
server.port=8080
server.compression.enabled=true

# Database
spring.datasource.url=jdbc:mysql://prod-db-host:3306/workflow_db
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false

# Thymeleaf
spring.thymeleaf.cache=true

# Logging
logging.level.root=INFO
logging.level.com.example.workflow=INFO
logging.file.name=logs/application.log

# Security (if implemented)
# spring.security.user.name=admin
# spring.security.user.password=${ADMIN_PASSWORD}
```

### Environment Variables

Set these in your deployment environment:
```bash
export DB_USERNAME=workflow_user
export DB_PASSWORD=secure_password_here
export SPRING_PROFILES_ACTIVE=prod
```

---

## 🔒 Security Hardening

### 1. Enable HTTPS

#### Using Let's Encrypt (Linux)
```bash
sudo apt-get install certbot
sudo certbot certonly --standalone -d yourdomain.com
```

#### Configure Spring Boot
```properties
server.port=8443
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=your-password
server.ssl.key-store-type=PKCS12
```

### 2. Add Spring Security

#### Update pom.xml
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

#### Create Security Config
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
            );
        return http.build();
    }
}
```

### 3. Input Validation

Add validation annotations to DTOs:
```java
@NotBlank(message = "Workflow name is required")
@Size(min = 3, max = 100)
private String name;
```

### 4. Rate Limiting

Add dependency:
```xml
<dependency>
    <groupId>com.github.vladimir-bukhtoyarov</groupId>
    <artifactId>bucket4j-core</artifactId>
    <version>7.6.0</version>
</dependency>
```

---

## 📊 Monitoring

### 1. Spring Boot Actuator

#### Add Dependency
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

#### Configure
```properties
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=always
```

#### Access Endpoints
- Health: http://localhost:8080/actuator/health
- Metrics: http://localhost:8080/actuator/metrics

### 2. Logging

#### Configure Logback
Create `logback-spring.xml`:
```xml
<configuration>
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/application.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/application-%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <root level="INFO">
        <appender-ref ref="FILE" />
    </root>
</configuration>
```

### 3. Application Monitoring

#### Prometheus + Grafana
```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

```properties
management.metrics.export.prometheus.enabled=true
```

---

## 🔄 CI/CD Pipeline

### GitHub Actions

Create `.github/workflows/deploy.yml`:
```yaml
name: Deploy

on:
  push:
    branches: [ main ]

jobs:
  build-and-deploy:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v2
    
    - name: Set up JDK 17
      uses: actions/setup-java@v2
      with:
        java-version: '17'
        distribution: 'adopt'
    
    - name: Build with Maven
      run: mvn clean package -DskipTests
    
    - name: Build Docker image
      run: docker build -t workflow-automation:${{ github.sha }} .
    
    - name: Push to registry
      run: |
        echo ${{ secrets.DOCKER_PASSWORD }} | docker login -u ${{ secrets.DOCKER_USERNAME }} --password-stdin
        docker push workflow-automation:${{ github.sha }}
    
    - name: Deploy to production
      run: |
        # Add your deployment commands here
```

---

## 🧪 Testing Deployment

### Health Check
```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

### Smoke Test
```bash
# Test workflow list
curl http://localhost:8080/workflows

# Test API endpoint
curl -X POST http://localhost:8080/executions/run \
  -H "Content-Type: application/json" \
  -d '{"workflowId":1,"inputData":"test"}'
```

---

## 📈 Performance Tuning

### JVM Options
```bash
java -Xms512m -Xmx2g \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -jar target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar
```

### Database Connection Pool
```properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=10
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
```

### Caching
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-cache</artifactId>
</dependency>
```

```java
@EnableCaching
@Configuration
public class CacheConfig {
    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("workflows", "nodes");
    }
}
```

---

## 🔧 Troubleshooting

### Application Won't Start
```bash
# Check logs
tail -f logs/application.log

# Check port availability
netstat -tuln | grep 8080

# Check Java version
java -version
```

### Database Connection Issues
```bash
# Test MySQL connection
mysql -h localhost -u workflow_user -p workflow_db

# Check MySQL status
sudo systemctl status mysql

# View MySQL logs
sudo tail -f /var/log/mysql/error.log
```

### Out of Memory
```bash
# Increase heap size
java -Xmx4g -jar app.jar

# Monitor memory
jstat -gc <pid> 1000
```

---

## 📝 Maintenance

### Backup Database
```bash
# MySQL backup
mysqldump -u workflow_user -p workflow_db > backup_$(date +%Y%m%d).sql

# Restore
mysql -u workflow_user -p workflow_db < backup_20241128.sql
```

### Update Application
```bash
# Stop application
kill $(cat app.pid)

# Backup current version
cp target/app.jar target/app.jar.backup

# Deploy new version
mvn clean package
java -jar target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar &
echo $! > app.pid
```

### Log Rotation
```bash
# Configure logrotate
sudo nano /etc/logrotate.d/workflow-app
```

```
/path/to/logs/*.log {
    daily
    rotate 30
    compress
    delaycompress
    notifempty
    create 0640 appuser appgroup
}
```

---

## 🎯 Production Checklist

- [ ] Database backed up
- [ ] HTTPS enabled
- [ ] Security configured
- [ ] Monitoring setup
- [ ] Logging configured
- [ ] Health checks working
- [ ] Performance tuned
- [ ] Backup strategy in place
- [ ] CI/CD pipeline configured
- [ ] Documentation updated
- [ ] Team trained
- [ ] Rollback plan ready

---

## 📞 Support

For deployment issues:
1. Check application logs
2. Verify database connectivity
3. Review configuration
4. Check system resources
5. Consult documentation

---

**Your application is now ready for production!** 🚀
