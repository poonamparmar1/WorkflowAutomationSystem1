-- Sample data for Workflow Automation System
-- This file will be automatically executed on startup if spring.jpa.hibernate.ddl-auto=create or create-drop

-- Sample Ingestion Workflow
INSERT INTO workflows (id, name, description, workflow_type, created_at, updated_at) 
VALUES (1, 'Document Ingestion', 'Store documents in knowledge base', 'ingestion', NOW(), NOW());

-- Nodes for Ingestion Workflow
INSERT INTO workflow_nodes (id, workflow_id, node_type, position, node_label, configuration)
VALUES 
(1, 1, 'INPUT', 0, 'Input Document', '{"description": "Provide document text"}'),
(2, 1, 'STORE', 1, 'Store in KB', '{"chunkSize": 500}'),
(3, 1, 'OUTPUT', 2, 'Confirmation', '{"format": "json"}');

-- Sample Query Workflow
INSERT INTO workflows (id, name, description, workflow_type, created_at, updated_at)
VALUES (2, 'Question Answering', 'Answer questions using RAG', 'query', NOW(), NOW());

-- Nodes for Query Workflow
INSERT INTO workflow_nodes (id, workflow_id, node_type, position, node_label, configuration)
VALUES
(4, 2, 'INPUT', 0, 'User Question', '{"type": "text"}'),
(5, 2, 'MEMORY', 1, 'Store Question', '{"role": "user"}'),
(6, 2, 'RAG', 2, 'Retrieve & Answer', '{"topK": 5}'),
(7, 2, 'MEMORY', 3, 'Store Answer', '{"role": "assistant"}'),
(8, 2, 'OUTPUT', 4, 'Display Answer', '{"format": "text"}');

-- Sample Knowledge Base Content
INSERT INTO knowledge_chunks (id, content, source_file, chunk_index, created_at)
VALUES
(1, 'Spring Boot is a Java-based framework used to create stand-alone, production-grade Spring applications. It simplifies the development process by providing default configurations and embedded servers.', 'spring-boot-intro.txt', 0, NOW()),
(2, 'Thymeleaf is a modern server-side Java template engine for web and standalone environments. It is designed to process HTML, XML, JavaScript, CSS and even plain text.', 'thymeleaf-intro.txt', 0, NOW()),
(3, 'RAG (Retrieval-Augmented Generation) is a technique that combines information retrieval with text generation. It retrieves relevant documents and uses them as context for generating responses.', 'rag-explanation.txt', 0, NOW()),
(4, 'MySQL is an open-source relational database management system. It is widely used for web applications and is a central component of the LAMP stack.', 'mysql-intro.txt', 0, NOW()),
(5, 'Bootstrap is a free and open-source CSS framework for responsive web design. It contains HTML, CSS and JavaScript-based design templates for typography, forms, buttons, navigation and other interface components.', 'bootstrap-intro.txt', 0, NOW());
