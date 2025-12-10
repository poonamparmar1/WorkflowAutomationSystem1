# Quick Start Guide - Workflow Automation System

Get up and running in 5 minutes!

## Option 1: Quick Start with H2 (In-Memory Database)

Perfect for testing and development - no database installation required!

### Steps:

1. **Open `src/main/resources/application.properties`**

2. **Comment out MySQL and enable H2**:
   ```properties
   # MySQL (comment these out)
   #spring.datasource.url=jdbc:mysql://localhost:3306/workflow_db?createDatabaseIfNotExist=true
   #spring.datasource.username=root
   #spring.datasource.password=root
   
   # H2 Database (uncomment these)
   spring.datasource.url=jdbc:h2:mem:workflow_db
   spring.datasource.driver-class-name=org.h2.Driver
   spring.h2.console.enabled=true
   ```

3. **Run the application**:
   ```bash
   mvnw spring-boot:run
   ```

4. **Access the application**:
   - Main App: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:mem:workflow_db`
     - Username: `sa`
     - Password: (leave empty)

## Option 2: Production Setup with MySQL

### Prerequisites:
- MySQL 8.0+ installed and running

### Steps:

1. **Create database**:
   ```sql
   CREATE DATABASE workflow_db;
   ```

2. **Update credentials in `application.properties`**:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/workflow_db?createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

3. **Run the application**:
   ```bash
   mvnw spring-boot:run
   ```

4. **Access**: http://localhost:8080

## First Workflow - 5 Minute Tutorial

### 1. Create an Ingestion Workflow

1. Go to http://localhost:8080
2. Click **"Create New Workflow"**
3. Fill in:
   - Name: `My First Ingestion`
   - Description: `Store documents in knowledge base`
   - Type: `Ingestion Workflow`
4. Click **Save**

### 2. Build the Workflow

1. You'll be redirected to the editor
2. Drag these nodes from left panel to canvas:
   - **Input** node
   - **Store** node
   - **Output** node
3. They'll automatically connect in sequence
4. Click **"Save Workflow"**

### 3. Run the Workflow

1. Click **"Run"** button (top right)
2. Enter some text:
   ```
   Spring Boot is a powerful framework for building Java applications.
   It provides auto-configuration and embedded servers for rapid development.
   ```
3. Click **"Run Workflow"**
4. See the result showing chunks stored in knowledge base!

### 4. Create a Query Workflow

1. Go back to **Workflows** page
2. Click **"Create New Workflow"**
3. Fill in:
   - Name: `Question Answering`
   - Description: `Answer questions using RAG`
   - Type: `Query Workflow`
4. Click **Save**

### 5. Build the Query Workflow

1. Drag these nodes:
   - **Input** node
   - **Memory** node
   - **RAG** node
   - **Output** node
2. Click **"Save Workflow"**

### 6. Ask a Question

1. Click **"Run"**
2. Enter a question:
   ```
   What is Spring Boot?
   ```
3. Click **"Run Workflow"**
4. See the RAG-powered answer using your knowledge base!

## Understanding the Nodes

### Input Node
- Accepts text or file input
- Starting point of every workflow

### Store Node
- Chunks text into smaller pieces (500 chars each)
- Stores in MySQL knowledge base
- Used in ingestion workflows

### RAG Node
- Searches knowledge base for relevant content
- Generates answers based on retrieved context
- Core of query workflows

### Memory Node
- Stores conversation history
- Maintains context across multiple queries
- Enables conversational AI

### Output Node
- Displays final results
- End point of every workflow

## Sample Workflows

### Simple Ingestion
```
Input → Store → Output
```

### Basic Query
```
Input → RAG → Output
```

### Conversational RAG
```
Input → Memory → RAG → Memory → Output
```

### Advanced Pipeline
```
Input → Store → RAG → Memory → Output
```

## Viewing Results

### Execution History
- Click **"History"** on any workflow
- See all past executions
- View detailed results

### Execution Details
- Status (Completed/Failed/Running)
- Input and output data
- Execution time
- Error messages (if any)

## Tips

1. **Start Simple**: Begin with 2-3 nodes, then add more
2. **Test Often**: Run workflows frequently during building
3. **Use Memory**: Add Memory nodes for conversational flows
4. **Check History**: Review past executions to debug issues
5. **Save Regularly**: Click "Save Workflow" after changes

## Troubleshooting

### "Port 8080 already in use"
Change port in `application.properties`:
```properties
server.port=8081
```

### "Cannot connect to database"
- Check MySQL is running: `mysql -u root -p`
- Or switch to H2 (see Option 1 above)

### "No nodes appearing"
- Refresh the page
- Check browser console for JavaScript errors
- Clear browser cache

## Next Steps

1. **Explore Templates**: Check `data.sql` for sample workflows
2. **Customize Nodes**: Modify node configurations
3. **Add LLM Integration**: Connect OpenAI or Claude API
4. **Build Complex Workflows**: Combine multiple node types
5. **Read Full Documentation**: See `README_WORKFLOW.md`

## Need Help?

- Check the full README: `README_WORKFLOW.md`
- Review code comments in source files
- Check execution history for error messages

Happy workflow building! 🚀
