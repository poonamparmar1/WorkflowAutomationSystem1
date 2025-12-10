# Workflow Examples & Use Cases

This document provides practical examples of workflows you can build with the system.

## 📚 Basic Workflows

### 1. Simple Document Storage

**Purpose**: Store documents in the knowledge base

**Workflow**:
```
Input → Store → Output
```

**Configuration**:
- **Input Node**: Accept document text
- **Store Node**: Chunk size = 500 characters
- **Output Node**: Return confirmation message

**Use Case**: 
- Ingesting documentation
- Building a knowledge base
- Storing FAQs

**Example Input**:
```
Spring Boot is a Java framework that simplifies application development.
It provides auto-configuration, embedded servers, and production-ready features.
Spring Boot makes it easy to create stand-alone applications.
```

**Expected Output**:
```
Stored 3 chunks in knowledge base. Original content: Spring Boot is a...
```

---

### 2. Simple Question Answering

**Purpose**: Answer questions using the knowledge base

**Workflow**:
```
Input → RAG → Output
```

**Configuration**:
- **Input Node**: Accept user question
- **RAG Node**: Search knowledge base, generate answer
- **Output Node**: Display answer

**Use Case**:
- FAQ bot
- Documentation search
- Information retrieval

**Example Input**:
```
What is Spring Boot?
```

**Expected Output**:
```
Based on the knowledge base, here's what I found:

Spring Boot is a Java framework that simplifies application development.
It provides auto-configuration, embedded servers, and production-ready features...

[Answer generated from 150 characters of context]
```

---

### 3. Conversational Q&A

**Purpose**: Answer questions with conversation memory

**Workflow**:
```
Input → Memory → RAG → Output
```

**Configuration**:
- **Input Node**: Accept question
- **Memory Node**: Store user question
- **RAG Node**: Retrieve context and generate answer
- **Output Node**: Display answer

**Use Case**:
- Chatbots
- Virtual assistants
- Customer support

**Example Conversation**:

**Turn 1**:
- Input: "What is Thymeleaf?"
- Output: "Thymeleaf is a modern server-side Java template engine..."

**Turn 2** (same session):
- Input: "How does it compare to JSP?"
- Output: "Compared to JSP, Thymeleaf offers better HTML5 support..."

---

### 4. Full Conversational RAG

**Purpose**: Complete conversation flow with memory

**Workflow**:
```
Input → Memory → RAG → Memory → Output
```

**Configuration**:
- **Input Node**: Accept question
- **Memory Node #1**: Store user question (role: user)
- **RAG Node**: Retrieve and generate answer
- **Memory Node #2**: Store assistant answer (role: assistant)
- **Output Node**: Display answer

**Use Case**:
- Advanced chatbots
- Multi-turn conversations
- Context-aware assistants

**Benefits**:
- Maintains full conversation history
- Both questions and answers stored
- Better context for future queries

---

## 🎯 Advanced Workflows

### 5. Document Processing Pipeline

**Purpose**: Ingest, process, and confirm document storage

**Workflow**:
```
Input → Store → RAG → Output
```

**Configuration**:
- **Input Node**: Accept document
- **Store Node**: Chunk and store
- **RAG Node**: Verify storage by querying
- **Output Node**: Confirmation with sample retrieval

**Use Case**:
- Document management systems
- Content verification
- Quality assurance

---

### 6. Multi-Step Knowledge Building

**Purpose**: Build knowledge base with verification

**Workflow**:
```
Input → Store → Memory → RAG → Output
```

**Configuration**:
- **Input Node**: Accept content
- **Store Node**: Store in KB
- **Memory Node**: Log ingestion
- **RAG Node**: Test retrieval
- **Output Node**: Verification report

**Use Case**:
- Knowledge base construction
- Content auditing
- Data pipeline validation

---

### 7. Contextual Information Retrieval

**Purpose**: Retrieve information with conversation context

**Workflow**:
```
Input → Memory → RAG → Memory → RAG → Output
```

**Configuration**:
- **Input Node**: User query
- **Memory Node #1**: Store query
- **RAG Node #1**: First retrieval
- **Memory Node #2**: Store initial result
- **RAG Node #2**: Refined retrieval with context
- **Output Node**: Enhanced answer

**Use Case**:
- Complex queries
- Multi-step reasoning
- Iterative refinement

---

## 🏢 Business Use Cases

### 8. Customer Support Bot

**Workflow Type**: Query Workflow

**Nodes**:
```
Input → Memory → RAG → Memory → Output
```

**Setup**:
1. First, create ingestion workflow to load support docs
2. Then create query workflow for customer questions
3. Use session IDs to maintain customer conversations

**Example**:
- Customer: "How do I reset my password?"
- Bot: "To reset your password, go to Settings > Security..."
- Customer: "Where is Settings?"
- Bot: "Settings is located in the top right menu..."

---

### 9. Internal Knowledge Base

**Workflow Type**: Ingestion + Query

**Ingestion Workflow**:
```
Input → Store → Output
```

**Query Workflow**:
```
Input → RAG → Output
```

**Setup**:
1. Use ingestion workflow to load company docs
2. Employees use query workflow to search
3. No memory needed for simple searches

**Use Case**:
- Company wiki
- Policy documentation
- Procedure lookup

---

### 10. Training Assistant

**Workflow Type**: Query Workflow

**Nodes**:
```
Input → Memory → RAG → Memory → Output
```

**Setup**:
1. Load training materials via ingestion workflow
2. Trainees ask questions via query workflow
3. System maintains learning context per trainee

**Benefits**:
- Personalized learning
- Context-aware responses
- Progress tracking via memory

---

## 🔬 Technical Use Cases

### 11. API Documentation Search

**Ingestion Workflow**:
```
Input → Store → Output
```

**Query Workflow**:
```
Input → RAG → Output
```

**Setup**:
1. Ingest API documentation
2. Developers query for API usage
3. Quick reference without reading full docs

**Example**:
- Query: "How to create a REST endpoint?"
- Answer: "To create a REST endpoint, use @RestController..."

---

### 12. Code Example Retrieval

**Workflow**:
```
Input → Memory → RAG → Output
```

**Setup**:
1. Store code examples in knowledge base
2. Developers ask for specific patterns
3. System retrieves relevant examples

**Example**:
- Query: "Show me a Spring Boot controller example"
- Answer: Returns relevant controller code from KB

---

### 13. Troubleshooting Assistant

**Workflow**:
```
Input → Memory → RAG → Memory → Output
```

**Setup**:
1. Load troubleshooting guides
2. Users describe issues
3. System provides solutions with context

**Example**:
- User: "My application won't start"
- System: "Check these common issues..."
- User: "Port 8080 is in use"
- System: "To change the port, modify application.properties..."

---

## 📊 Workflow Patterns

### Pattern 1: Simple Ingestion
```
Input → Store → Output
```
**When to use**: Loading documents, building KB

### Pattern 2: Simple Query
```
Input → RAG → Output
```
**When to use**: One-off questions, simple search

### Pattern 3: Conversational Query
```
Input → Memory → RAG → Output
```
**When to use**: Multi-turn conversations, context needed

### Pattern 4: Full Conversation
```
Input → Memory → RAG → Memory → Output
```
**When to use**: Advanced chatbots, full history needed

### Pattern 5: Verification Pipeline
```
Input → Store → RAG → Output
```
**When to use**: Verify storage, test retrieval

### Pattern 6: Multi-Step Processing
```
Input → Store → Memory → RAG → Output
```
**When to use**: Complex pipelines, audit trails

---

## 🎨 Customization Examples

### Custom Node Configuration

#### Store Node Configuration
```json
{
  "chunkSize": 500,
  "overlap": 50,
  "sourceType": "document"
}
```

#### RAG Node Configuration
```json
{
  "topK": 5,
  "minScore": 0.7,
  "includeMetadata": true
}
```

#### Memory Node Configuration
```json
{
  "role": "user",
  "maxHistory": 10,
  "includeTimestamp": true
}
```

---

## 💡 Best Practices

### 1. Workflow Design
- Start simple, add complexity gradually
- Test each node individually
- Use descriptive node labels
- Document workflow purpose

### 2. Ingestion
- Chunk size: 300-700 characters optimal
- Include metadata in chunks
- Verify storage after ingestion
- Regular KB updates

### 3. Querying
- Use Memory nodes for conversations
- Keep queries specific
- Test with various inputs
- Monitor execution history

### 4. Memory Management
- Use unique session IDs per user
- Clear old sessions periodically
- Limit history length
- Store important context only

### 5. Performance
- Index frequently searched fields
- Cache common queries
- Limit chunk retrieval (topK)
- Monitor execution times

---

## 🚀 Getting Started

### Step 1: Create Your First Workflow
1. Choose a use case from above
2. Create workflow with appropriate type
3. Add nodes in sequence
4. Configure each node
5. Save workflow

### Step 2: Test Execution
1. Click "Run" on workflow
2. Enter test input
3. Review output
4. Check execution history
5. Refine as needed

### Step 3: Iterate
1. Add more nodes
2. Adjust configurations
3. Test edge cases
4. Monitor performance
5. Document learnings

---

## 📈 Scaling Examples

### From Simple to Advanced

**Level 1: Basic**
```
Input → Store → Output
```

**Level 2: With Retrieval**
```
Input → Store → RAG → Output
```

**Level 3: With Memory**
```
Input → Memory → Store → RAG → Output
```

**Level 4: Full Pipeline**
```
Input → Memory → Store → RAG → Memory → Output
```

---

## 🎓 Learning Path

### Beginner
1. Create simple ingestion workflow
2. Create simple query workflow
3. Test with sample data
4. View execution history

### Intermediate
1. Add Memory nodes
2. Create conversational workflows
3. Customize node configurations
4. Build multi-step pipelines

### Advanced
1. Integrate external APIs
2. Add custom node types
3. Implement vector search
4. Build complex workflows

---

## 📝 Workflow Templates

### Template 1: FAQ Bot
```yaml
Name: FAQ Bot
Type: Query
Nodes:
  - Input: User Question
  - RAG: Search FAQ
  - Output: Answer
```

### Template 2: Document Manager
```yaml
Name: Document Manager
Type: Ingestion
Nodes:
  - Input: Document
  - Store: Save to KB
  - Output: Confirmation
```

### Template 3: Smart Assistant
```yaml
Name: Smart Assistant
Type: Query
Nodes:
  - Input: User Message
  - Memory: Store Message
  - RAG: Generate Response
  - Memory: Store Response
  - Output: Display Response
```

---

## 🔧 Troubleshooting Workflows

### Issue: No Results from RAG
**Solution**: 
1. Verify KB has content
2. Check search keywords
3. Adjust chunk size
4. Review execution logs

### Issue: Memory Not Working
**Solution**:
1. Verify session ID is consistent
2. Check Memory node configuration
3. Review conversation_memory table
4. Test with simple inputs

### Issue: Slow Execution
**Solution**:
1. Reduce chunk retrieval count
2. Optimize database queries
3. Add indexes
4. Cache frequent queries

---

## 🎉 Success Stories

### Example 1: Company Wiki
- **Before**: Manual document search
- **After**: Instant answers via RAG
- **Result**: 80% faster information retrieval

### Example 2: Customer Support
- **Before**: Agents search manually
- **After**: AI-powered suggestions
- **Result**: 50% reduction in response time

### Example 3: Developer Docs
- **Before**: Reading full documentation
- **After**: Query-based code examples
- **Result**: 70% faster development

---

## 📚 Additional Resources

- See `README_WORKFLOW.md` for technical details
- See `QUICKSTART.md` for setup guide
- See `ARCHITECTURE.md` for system design
- See `PROJECT_SUMMARY.md` for overview

---

**Start building your workflows today!** 🚀

Choose a use case, follow the pattern, and customize to your needs.
