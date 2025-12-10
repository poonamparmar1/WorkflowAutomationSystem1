# Mini Workflow Automation System - Spring Boot + Thymeleaf

A visual workflow automation system inspired by n8n/Zapier, built with Spring Boot and Thymeleaf. Features RAG (Retrieval-Augmented Generation) capabilities and conversation memory.

## Features

- **Visual Workflow Builder**: Drag-and-drop interface using Thymeleaf, Bootstrap, and JavaScript
- **5 Node Types**:
  - **Input Node**: Accept text/file input
  - **Store Node**: Chunk and store text in MySQL knowledge base
  - **RAG Node**: Retrieve relevant information and generate answers
  - **Memory Node**: Maintain conversation context
  - **Output Node**: Display results
- **Execution Engine**: Server-side workflow execution with progress tracking
- **Database**: MySQL for workflows, nodes, knowledge base, and conversation memory
- **Responsive UI**: Bootstrap 5 with modern design

## Technology Stack

- **Backend**: Spring Boot 3.3.4, Java 17
- **Frontend**: Thymeleaf, Bootstrap 5, JavaScript, jQuery
- **Database**: MySQL 8.0 (H2 for development)
- **ORM**: Spring Data JPA with Hibernate
- **Build Tool**: Maven

## Project Structure

```
src/
├── main/
│   ├── java/com/example/workflow/
│   │   ├── WorkflowAutomationApplication.java
│   │   ├── controller/
│   │   │   ├── HomeController.java
│   │   │   ├── WorkflowController.java
│   │   │   └── ExecutionController.java
│   │   ├── service/
│   │   │   ├── WorkflowService.java
│   │   │   ├── WorkflowExecutionService.java
│   │   │   ├── KnowledgeBaseService.java
│   │   │   └── ConversationMemoryService.java
│   │   ├── entity/
│   │   │   ├── Workflow.java
│   │   │   ├── WorkflowNode.java
│   │   │   ├── WorkflowExecution.java
│   │   │   ├── KnowledgeChunk.java
│   │   │   └── ConversationMemory.java
│   │   ├── repository/
│   │   │   ├── WorkflowRepository.java
│   │   │   ├── WorkflowNodeRepository.java
│   │   │   ├── WorkflowExecutionRepository.java
│   │   │   ├── KnowledgeChunkRepository.java
│   │   │   └── ConversationMemoryRepository.java
│   │   └── dto/
│   │       ├── WorkflowExecutionRequest.java
│   │       └── NodeConfigDTO.java
│   └── resources/
│       ├── application.properties
│       ├── templates/
│       │   ├── workflow-list.html
│       │   ├── workflow-form.html
│       │   ├── workflow-editor.html
│       │   ├── execution-page.html
│       │   ├── execution-result.html
│       │   └── execution-history.html
│       └── static/
│           ├── css/
│           │   ├── style.css
│           │   └── workflow-editor.css
│           └── js/
│               ├── main.js
│               └── workflow-editor.js
```

## Setup Instructions

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+ (or use H2 for development)

### Database Setup

1. **MySQL Setup** (Production):
   ```sql
   CREATE DATABASE workflow_db;
   CREATE USER 'workflow_user'@'localhost' IDENTIFIED BY 'your_password';
   GRANT ALL PRIVILEGES ON workflow_db.* TO 'workflow_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. **Update application.properties**:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/workflow_db
   spring.datasource.username=workflow_user
   spring.datasource.password=your_password
   ```

3. **H2 Setup** (Development - No installation needed):
   - Uncomment H2 configuration in `application.properties`
   - Comment out MySQL configuration

### Running the Application

1. **Clone and navigate to project**:
   ```bash
   cd WorkflowAutomationSystem
   ```

2. **Build the project**:
   ```bash
   mvnw clean install
   ```

3. **Run the application**:
   ```bash
   mvnw spring-boot:run
   ```

4. **Access the application**:
   - Open browser: http://localhost:8080
   - H2 Console (if using H2): http://localhost:8080/h2-console

## Usage Guide

### Creating a Workflow

1. Navigate to **Workflows** page
2. Click **Create New Workflow**
3. Enter workflow name, description, and type:
   - **Ingestion Workflow**: For storing content in knowledge base
   - **Query Workflow**: For querying and retrieving information

### Building a Workflow

1. Open the **Workflow Editor**
2. Drag nodes from the left panel to the canvas
3. Nodes are automatically connected in sequence
4. Click on a node to configure it
5. Click **Save Workflow**

### Example Workflows

#### Ingestion Workflow
```
Input → Store → Output
```
- Accepts text input
- Chunks and stores in knowledge base
- Returns confirmation

#### Query Workflow with RAG
```
Input → Memory → RAG → Output
```
- Accepts user question
- Stores in conversation memory
- Retrieves relevant context from knowledge base
- Generates answer
- Returns result

#### Full RAG Workflow
```
Input → Memory → RAG → Memory → Output
```
- Complete conversation flow with memory

### Executing a Workflow

1. Click **Run** on a workflow
2. Enter input text or question
3. Optionally provide a session ID for conversation continuity
4. Click **Run Workflow**
5. View results and execution status

### Viewing Execution History

1. Click **History** on a workflow
2. View all past executions
3. Click **View** to see detailed results

## API Endpoints

### Workflow Management
- `GET /workflows` - List all workflows
- `GET /workflows/new` - New workflow form
- `POST /workflows` - Create workflow
- `GET /workflows/{id}/editor` - Workflow editor
- `POST /workflows/{id}` - Update workflow
- `POST /workflows/{id}/delete` - Delete workflow

### Node Management
- `POST /workflows/{workflowId}/nodes` - Add node
- `DELETE /workflows/nodes/{nodeId}` - Delete node

### Execution
- `GET /executions/{workflowId}/run` - Execution page
- `POST /executions/run` - Execute workflow
- `GET /executions/{executionId}` - View execution result
- `GET /executions/workflow/{workflowId}/history` - Execution history

## Database Schema

### Tables
- **workflows**: Workflow definitions
- **workflow_nodes**: Individual nodes in workflows
- **workflow_executions**: Execution history and results
- **knowledge_chunks**: Chunked text for RAG
- **conversation_memory**: Conversation history

## Customization

### Adding New Node Types

1. Add node type to `WorkflowExecutionService.executeNode()`
2. Implement execution logic
3. Add node to palette in `workflow-editor.html`
4. Update icons and descriptions in `workflow-editor.js`

### Integrating LLM APIs

Replace the `generateAnswer()` method in `WorkflowExecutionService` with:
- OpenAI API
- Anthropic Claude
- Google Gemini
- Local LLM (Ollama, LM Studio)

Example OpenAI integration:
```java
private String generateAnswer(String query, String context, String history) {
    // Call OpenAI API
    // Return generated response
}
```

### Adding Vector Search

1. Add vector database (Pinecone, Weaviate, Qdrant)
2. Generate embeddings for chunks
3. Replace keyword search with vector similarity search

## Troubleshooting

### Database Connection Issues
- Verify MySQL is running
- Check credentials in `application.properties`
- Use H2 for quick testing

### Port Already in Use
- Change port in `application.properties`: `server.port=8081`

### Build Errors
- Ensure Java 17+ is installed: `java -version`
- Clean and rebuild: `mvnw clean install`

## Future Enhancements

- [ ] Vector embeddings for better RAG
- [ ] LLM API integration (OpenAI, Claude)
- [ ] File upload support
- [ ] Conditional branching in workflows
- [ ] Workflow templates
- [ ] User authentication
- [ ] API key management
- [ ] Webhook triggers
- [ ] Scheduled executions

## License

MIT License

## Support

For issues and questions, please create an issue in the repository.
