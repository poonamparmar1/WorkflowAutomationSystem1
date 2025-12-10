# System Architecture - Workflow Automation System

## Overview

This document describes the architecture of the Mini Workflow Automation System built with Spring Boot and Thymeleaf.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                        Browser (Client)                      │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  Thymeleaf   │  │  Bootstrap   │  │  JavaScript  │      │
│  │  Templates   │  │     CSS      │  │   (jQuery)   │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
                            │
                            │ HTTP/HTTPS
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    Spring Boot Application                   │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              Presentation Layer                        │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌─────────────┐ │  │
│  │  │    Home      │  │   Workflow   │  │  Execution  │ │  │
│  │  │  Controller  │  │  Controller  │  │ Controller  │ │  │
│  │  └──────────────┘  └──────────────┘  └─────────────┘ │  │
│  └───────────────────────────────────────────────────────┘  │
│                            │                                 │
│  ┌───────────────────────────────────────────────────────┐  │
│  │               Service Layer                            │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌─────────────┐ │  │
│  │  │   Workflow   │  │   Workflow   │  │  Knowledge  │ │  │
│  │  │   Service    │  │  Execution   │  │    Base     │ │  │
│  │  │              │  │   Service    │  │   Service   │ │  │
│  │  └──────────────┘  └──────────────┘  └─────────────┘ │  │
│  │  ┌──────────────┐                                      │  │
│  │  │ Conversation │                                      │  │
│  │  │   Memory     │                                      │  │
│  │  │   Service    │                                      │  │
│  │  └──────────────┘                                      │  │
│  └───────────────────────────────────────────────────────┘  │
│                            │                                 │
│  ┌───────────────────────────────────────────────────────┐  │
│  │            Data Access Layer (Repositories)            │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌─────────────┐ │  │
│  │  │   Workflow   │  │  Workflow    │  │  Knowledge  │ │  │
│  │  │  Repository  │  │    Node      │  │    Chunk    │ │  │
│  │  │              │  │  Repository  │  │ Repository  │ │  │
│  │  └──────────────┘  └──────────────┘  └─────────────┘ │  │
│  │  ┌──────────────┐  ┌──────────────┐                  │  │
│  │  │  Execution   │  │ Conversation │                  │  │
│  │  │  Repository  │  │   Memory     │                  │  │
│  │  │              │  │  Repository  │                  │  │
│  │  └──────────────┘  └──────────────┘                  │  │
│  └───────────────────────────────────────────────────────┘  │
│                            │                                 │
│  ┌───────────────────────────────────────────────────────┐  │
│  │                  Entity Layer                          │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌─────────────┐ │  │
│  │  │   Workflow   │  │  Workflow    │  │  Knowledge  │ │  │
│  │  │    Entity    │  │    Node      │  │    Chunk    │ │  │
│  │  │              │  │   Entity     │  │   Entity    │ │  │
│  │  └──────────────┘  └──────────────┘  └─────────────┘ │  │
│  │  ┌──────────────┐  ┌──────────────┐                  │  │
│  │  │  Execution   │  │ Conversation │                  │  │
│  │  │   Entity     │  │   Memory     │                  │  │
│  │  │              │  │   Entity     │                  │  │
│  │  └──────────────┘  └──────────────┘                  │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                            │
                            │ JDBC
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                      MySQL Database                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  workflows   │  │workflow_nodes│  │ knowledge_   │      │
│  │              │  │              │  │   chunks     │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│  ┌──────────────┐  ┌──────────────┐                        │
│  │  workflow_   │  │conversation_ │                        │
│  │  executions  │  │   memory     │                        │
│  └──────────────┘  └──────────────┘                        │
└─────────────────────────────────────────────────────────────┘
```

## Component Details

### 1. Presentation Layer (Controllers)

#### HomeController
- **Purpose**: Landing page and redirects
- **Endpoints**: `/`
- **Responsibilities**: Redirect to workflows list

#### WorkflowController
- **Purpose**: Workflow CRUD operations
- **Endpoints**:
  - `GET /workflows` - List all workflows
  - `GET /workflows/new` - New workflow form
  - `POST /workflows` - Create workflow
  - `GET /workflows/{id}/editor` - Workflow editor
  - `POST /workflows/{id}` - Update workflow
  - `POST /workflows/{id}/delete` - Delete workflow
  - `POST /workflows/{workflowId}/nodes` - Add node
  - `DELETE /workflows/nodes/{nodeId}` - Delete node

#### ExecutionController
- **Purpose**: Workflow execution management
- **Endpoints**:
  - `GET /executions/{workflowId}/run` - Execution page
  - `POST /executions/run` - Execute workflow
  - `GET /executions/{executionId}` - View result
  - `GET /executions/workflow/{workflowId}/history` - History

### 2. Service Layer

#### WorkflowService
- **Purpose**: Business logic for workflows and nodes
- **Methods**:
  - `getAllWorkflows()` - Retrieve all workflows
  - `getWorkflowById(id)` - Get single workflow
  - `createWorkflow(workflow)` - Create new workflow
  - `updateWorkflow(id, workflow)` - Update workflow
  - `deleteWorkflow(id)` - Delete workflow
  - `getWorkflowNodes(workflowId)` - Get nodes
  - `addNode(workflowId, node)` - Add node
  - `deleteNode(nodeId)` - Delete node

#### WorkflowExecutionService
- **Purpose**: Execute workflows and process nodes
- **Methods**:
  - `executeWorkflow(workflowId, inputData, sessionId)` - Main execution
  - `executeNodes(workflow, inputData, sessionId)` - Process all nodes
  - `executeNode(node, inputData, sessionId)` - Process single node
  - `executeInputNode()` - Handle input
  - `executeStoreNode()` - Store in KB
  - `executeRAGNode()` - Retrieve and generate
  - `executeMemoryNode()` - Store conversation
  - `executeOutputNode()` - Return result
  - `getExecutionHistory(workflowId)` - Get history
  - `getExecution(executionId)` - Get single execution

#### KnowledgeBaseService
- **Purpose**: Manage knowledge base operations
- **Methods**:
  - `storeContent(content, sourceFile)` - Store and chunk text
  - `chunkText(text)` - Split text into chunks
  - `searchKnowledge(query)` - Keyword search
  - `getAllChunks()` - Retrieve all chunks

#### ConversationMemoryService
- **Purpose**: Manage conversation history
- **Methods**:
  - `createSession()` - Generate session ID
  - `addMessage(sessionId, message, role)` - Store message
  - `getConversationHistory(sessionId)` - Get history
  - `getContextString(sessionId)` - Format as string

### 3. Data Access Layer (Repositories)

All repositories extend `JpaRepository` for standard CRUD operations.

#### WorkflowRepository
- Custom query: `findByWorkflowType(type)`

#### WorkflowNodeRepository
- Custom queries:
  - `findByWorkflowIdOrderByPositionAsc(workflowId)`
  - `deleteByWorkflowId(workflowId)`

#### KnowledgeChunkRepository
- Custom query: `searchByKeyword(keyword)` - LIKE search

#### WorkflowExecutionRepository
- Custom queries:
  - `findByWorkflowIdOrderByStartedAtDesc(workflowId)`
  - `findBySessionIdOrderByStartedAtDesc(sessionId)`

#### ConversationMemoryRepository
- Custom query: `findBySessionIdOrderByCreatedAtAsc(sessionId)`

### 4. Entity Layer

#### Workflow
- **Fields**: id, name, description, workflowType, nodes, createdAt, updatedAt
- **Relationships**: One-to-Many with WorkflowNode

#### WorkflowNode
- **Fields**: id, workflow, nodeType, position, configuration, nodeLabel
- **Relationships**: Many-to-One with Workflow

#### WorkflowExecution
- **Fields**: id, workflow, status, currentNode, inputData, outputData, errorMessage, sessionId, startedAt, completedAt
- **Relationships**: Many-to-One with Workflow

#### KnowledgeChunk
- **Fields**: id, content, sourceFile, chunkIndex, createdAt
- **Relationships**: None

#### ConversationMemory
- **Fields**: id, sessionId, message, role, createdAt
- **Relationships**: None

## Data Flow

### Workflow Creation Flow
```
User → Browser → WorkflowController.createWorkflow()
    → WorkflowService.createWorkflow()
    → WorkflowRepository.save()
    → MySQL Database
```

### Workflow Execution Flow
```
User Input → Browser → ExecutionController.executeWorkflow()
    → WorkflowExecutionService.executeWorkflow()
    → For each node:
        → executeNode()
        → Node-specific logic (Store/RAG/Memory)
        → Update execution status
    → Return result → Browser
```

### RAG Query Flow
```
User Question → RAG Node
    → KnowledgeBaseService.searchKnowledge()
    → KnowledgeChunkRepository.searchByKeyword()
    → Retrieve relevant chunks
    → ConversationMemoryService.getContextString()
    → Generate answer (with context)
    → Return to user
```

## Technology Stack Details

### Backend
- **Spring Boot 3.3.4**: Application framework
- **Spring MVC**: Web layer
- **Spring Data JPA**: Data access
- **Hibernate**: ORM
- **Lombok**: Reduce boilerplate
- **Jackson**: JSON processing

### Frontend
- **Thymeleaf**: Server-side templating
- **Bootstrap 5**: UI framework
- **jQuery**: DOM manipulation
- **Font Awesome**: Icons
- **Custom CSS**: Styling
- **Vanilla JavaScript**: Workflow editor logic

### Database
- **MySQL 8.0**: Production database
- **H2**: Development/testing database

### Build & Deployment
- **Maven**: Build tool
- **Spring Boot Maven Plugin**: Packaging

## Design Patterns

### 1. MVC (Model-View-Controller)
- **Model**: Entity classes
- **View**: Thymeleaf templates
- **Controller**: Spring MVC controllers

### 2. Repository Pattern
- Spring Data JPA repositories
- Abstraction over data access

### 3. Service Layer Pattern
- Business logic separation
- Transaction management

### 4. DTO Pattern
- Data transfer objects for API requests
- Decoupling entities from API

### 5. Strategy Pattern
- Node execution strategies
- Different logic per node type

## Security Considerations

### Current Implementation
- No authentication (development mode)
- No authorization
- No input validation (basic)
- No CSRF protection

### Production Recommendations
1. Add Spring Security
2. Implement user authentication
3. Add role-based access control
4. Validate all inputs
5. Enable CSRF protection
6. Use HTTPS
7. Sanitize user inputs
8. Add rate limiting

## Scalability Considerations

### Current Limitations
- Single server deployment
- Synchronous execution
- In-memory session management
- No caching

### Scaling Recommendations
1. **Horizontal Scaling**:
   - Load balancer
   - Multiple application instances
   - Shared session store (Redis)

2. **Asynchronous Execution**:
   - Message queue (RabbitMQ, Kafka)
   - Background job processing
   - Webhook notifications

3. **Caching**:
   - Redis for session data
   - Cache frequently accessed workflows
   - Cache knowledge base queries

4. **Database Optimization**:
   - Connection pooling
   - Read replicas
   - Indexing on search fields

5. **Microservices**:
   - Separate execution engine
   - Dedicated knowledge base service
   - Independent scaling

## Performance Optimization

### Current Performance
- Suitable for small to medium workloads
- Sequential node execution
- Simple keyword search

### Optimization Strategies
1. **Database**:
   - Add indexes on frequently queried fields
   - Use database connection pooling
   - Implement pagination

2. **Caching**:
   - Cache workflow definitions
   - Cache knowledge chunks
   - Use HTTP caching headers

3. **Async Processing**:
   - Execute workflows asynchronously
   - Use CompletableFuture for parallel operations
   - Implement job queue

4. **Search Optimization**:
   - Full-text search (Elasticsearch)
   - Vector search for better RAG
   - Implement search result caching

## Monitoring & Logging

### Current Implementation
- Spring Boot Actuator (optional)
- SLF4J logging
- Console output

### Production Recommendations
1. **Logging**:
   - Centralized logging (ELK stack)
   - Structured logging (JSON)
   - Log levels per environment

2. **Monitoring**:
   - Application metrics (Prometheus)
   - Database metrics
   - JVM metrics

3. **Alerting**:
   - Failed executions
   - High error rates
   - Performance degradation

4. **Tracing**:
   - Distributed tracing (Jaeger)
   - Request correlation IDs

## Testing Strategy

### Recommended Tests
1. **Unit Tests**:
   - Service layer logic
   - Node execution logic
   - Utility methods

2. **Integration Tests**:
   - Repository tests
   - Controller tests
   - End-to-end workflows

3. **UI Tests**:
   - Selenium/Playwright
   - Workflow editor interactions

## Deployment

### Development
```bash
mvnw spring-boot:run
```

### Production
```bash
mvnw clean package
java -jar target/WorkflowAutomationSystem-0.0.1-SNAPSHOT.jar
```

### Docker (Recommended)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

## Future Enhancements

1. **Vector Search**: Replace keyword search with embeddings
2. **LLM Integration**: OpenAI, Claude, or local models
3. **File Upload**: Support document ingestion
4. **Conditional Logic**: Branch workflows based on conditions
5. **Parallel Execution**: Execute independent nodes in parallel
6. **Workflow Templates**: Pre-built workflow templates
7. **API Keys**: Secure external API integrations
8. **Webhooks**: Trigger workflows via HTTP
9. **Scheduling**: Cron-based workflow execution
10. **Multi-tenancy**: Support multiple organizations

## Conclusion

This architecture provides a solid foundation for a workflow automation system with RAG capabilities. It's designed to be:
- **Maintainable**: Clear separation of concerns
- **Extensible**: Easy to add new node types
- **Scalable**: Can be enhanced for production use
- **Testable**: Layered architecture supports testing

For production deployment, implement the security and scalability recommendations outlined above.
