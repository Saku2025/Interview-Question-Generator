
<!-- Frontend Setup -->
cd frontend
npm install
npm run dev

<!-- Frontend runs at: -->
http://localhost:5173


<!-- Backend Setup -->

mvn clean install
mvn spring-boot:run

http://localhost:8080

# Server Configuration
server.port=8080
server.servlet.context-path=/

# Database Configuration - PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/interview_db
spring.datasource.username=postgres
spring.datasource.password=1234
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate Configuration
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

# Disable Spring AI Vertex AI Auto-configuration
#spring.autoconfigure.exclude=org.springframework.ai.model.vertexai.autoconfigure.gemini.VertexAiGeminiChatAutoConfiguration

# Gemini API Configuration - YOUR ACTUAL KEY HERE (no ${} brackets!)
<!-- And Set gemini API key -->
gemini.api.key=gemini_API_KEY_HEAR

# Debug logging
logging.level.com.interview=DEBUG
logging.level.org.springframework.web=DEBUG

# Logging Configuration
logging.level.root=INFO
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n

# Jackson Configuration
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.time-zone=UTC

# Application Name
spring.application.name=interview-question-generator



<!-- Tech Stack -->

🎨 Frontend

React.js – UI development
Vite – Fast development & build tool
Tailwind CSS – Modern, responsive styling
Framer Motion – Smooth animations
Lucide React – Icons
Fetch API – API communication

⚙️ Backend

Java
Spring Boot – REST API development
Spring Web – API handling
Spring Validation – Request validation
Maven – Dependency management

🤖 AI / External Services
OpenAI API / Google Gemini API – AI-powered question generation