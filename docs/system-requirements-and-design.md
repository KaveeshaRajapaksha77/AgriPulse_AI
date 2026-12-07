# AgriPulse AI – System Requirements & Design

**Project Name:** AgriPulse AI  
**Project Type:** AI-powered Agriculture Equipment Monitoring & Predictive Maintenance Platform  
**Architecture:** Microservices  
**Document Status:** Initial System Design

---

# 1. Project Overview

AgriPulse AI is an intelligent agriculture equipment monitoring and predictive maintenance platform designed to help farmers monitor their agricultural equipment and identify potential failures before they occur.

The system uses simulated sensor data, machine learning techniques, and microservices architecture to monitor equipment conditions, detect abnormal behaviour, predict potential failures, and recommend maintenance activities.

The initial implementation will use software-based sensor simulation without requiring physical IoT hardware.

# 2. Problem Statement

Agricultural equipment such as irrigation pumps can experience unexpected failures due to continuous usage, abnormal operating conditions, and a lack of regular maintenance.

Traditional maintenance practices often depend on manual inspections or repairs after equipment failures occur. These approaches can lead to unexpected downtime, increased maintenance costs, and interruptions to agricultural activities.

Therefore, an intelligent monitoring solution is needed to analyse equipment conditions, identify abnormal behaviour, predict possible failures, and support timely maintenance decisions.

# 3. Proposed Solution

AgriPulse AI provides a centralized platform for monitoring agricultural equipment using simulated sensor readings.

The system analyses sensor data using machine learning models to identify abnormal equipment behaviour and estimate potential failure risks.

Based on the analysis, the platform provides equipment health information, maintenance recommendations, alerts, and work order management facilities.

# 4. Project Objectives

- Develop a platform to monitor agricultural equipment conditions.
- Generate and analyse simulated sensor data.
- Detect abnormal equipment behaviour using anomaly detection techniques.
- Predict potential equipment failures using machine learning.
- Classify equipment failure risks as Low, Medium, or High.
- Generate maintenance recommendations.
- Manage maintenance work orders and technician assignments.
- Provide dashboards and historical analytics.
- Implement secure role-based access control.
- Apply microservices architecture to improve modularity and scalability.

# 5. User Roles

The system will support three main user roles.

## 5.1 System Administrator

The System Administrator manages the overall platform.

Responsibilities:
- Manage system users.
- Assign user roles and permissions.
- Monitor system operations.

## 5.2 Farm Manager

The Farm Manager manages farms and agricultural equipment.

Responsibilities:
- Manage farms.
- Register and manage equipment.
- View the equipment monitoring dashboard.
- Monitor sensor readings.
- View AI predictions and anomaly events.
- Create maintenance work orders.
- Assign technicians.
- View reports and historical information.

## 5.3 Maintenance Technician

The Maintenance Technician handles assigned maintenance activities.

Responsibilities:
- View assigned maintenance tasks.
- Update work order statuses.
- Record maintenance activities.
- View maintenance history.

# 6. Functional Requirements

| ID | Requirement |
|---|---|
| FR-01 | The system shall allow users to register and log in. |
| FR-02 | The system shall support role-based access control. |
| FR-03 | The administrator shall be able to manage users and roles. |
| FR-04 | The farm manager shall be able to create and manage farms. |
| FR-05 | The farm manager shall be able to register and manage agricultural equipment. |
| FR-06 | The system shall generate simulated sensor readings for registered equipment. |
| FR-07 | The system shall validate and store incoming sensor readings. |
| FR-08 | The system shall display current and historical sensor information. |
| FR-09 | The system shall monitor equipment operating conditions. |
| FR-10 | The AI service shall detect abnormal equipment behaviour. |
| FR-11 | The AI service shall predict potential equipment failures. |
| FR-12 | The system shall classify equipment failure risks as Low, Medium, or High. |
| FR-13 | The system shall display equipment health information and prediction results. |
| FR-14 | The system shall provide maintenance recommendations. |
| FR-15 | The farm manager shall be able to create and assign maintenance work orders. |
| FR-16 | Technicians shall be able to update work order statuses and record maintenance activities. |
| FR-17 | The system shall generate alerts and maintain notification history. |
| FR-18 | The system shall provide historical data, analytics, and reports. |
| FR-19 | The administrator shall be able to monitor overall system operations. |

# 7. Non-Functional Requirements

## 7.1 Performance
- Normal API requests should target a response time below 500 ms under the defined test load, excluding external dependencies and ML processing.
- The system should process sensor readings efficiently.

## 7.2 Scalability
- Individual microservices should be independently scalable.
- The system should support increasing numbers of farms, equipment, and sensor readings.

## 7.3 Security
- The system shall use secure authentication and authorization.
- JWT-based authentication shall be implemented.
- Role-based permissions shall restrict access to protected resources.
- Sensitive information shall be protected.

## 7.4 Reliability
- The system should handle service failures gracefully.
- Communication failures between services should not unnecessarily interrupt the entire platform.

## 7.5 Maintainability
- Each microservice should have a clearly defined responsibility.
- The codebase should follow consistent coding standards.
- Services should be independently maintainable.

## 7.6 Testability
- Unit testing and integration testing should be implemented.
- APIs and AI/ML components should be tested independently.

## 7.7 Usability
- The frontend should provide a clear and user-friendly interface.
- Dashboards should present equipment information in an understandable way.

## 7.8 Observability
- The system should maintain application logs.
- Service health and performance should be monitored.

# 8. Use Case Specifications

## 8.1 Main Actors

- System Administrator
- Farm Manager
- Maintenance Technician

## 8.2 System Administrator Use Cases

- Manage Users
- Assign Roles
- Monitor System

## 8.3 Farm Manager Use Cases

- Manage Farms
- Manage Equipment
- View Dashboard
- Monitor Sensor Data
- View AI Predictions
- Create Work Orders
- Assign Technicians
- View Reports

## 8.4 Maintenance Technician Use Cases

- View Assigned Tasks
- Update Work Order Status
- Record Maintenance Activities

## 8.5 Example Use Case – Predict Equipment Failure

**Use Case ID:** UC-01  
**Use Case Name:** Predict Equipment Failure  
**Primary Actor:** Farm Manager

**Preconditions:**
- The user is authenticated.
- Equipment is registered in the system.
- Sensor readings are available.

**Main Flow:**
1. The farm manager opens the equipment monitoring dashboard.
2. The system retrieves available sensor readings.
3. The system sends relevant data to the AI/ML service.
4. The AI/ML service analyses the sensor data.
5. The AI/ML service returns a prediction result.
6. The system displays the predicted failure risk and equipment health information.
7. The farm manager reviews the result.

**Alternative Flow:**
- If insufficient sensor data is available, the system displays an appropriate message.
- If the AI/ML service is unavailable, the system displays a prediction service error and allows the user to retry.

**Postconditions:**
- The prediction result is stored.
- The farm manager can review the prediction history.

# 9. Proposed System Architecture

AgriPulse AI will follow a microservices architecture.

Each microservice will handle a specific business responsibility and communicate with other services through REST APIs or asynchronous messaging.

## 9.1 Frontend

**Technology:** React.js

Responsibilities:
- User interface.
- Authentication screens.
- Equipment monitoring dashboard.
- Sensor data visualization.
- Prediction results.
- Maintenance management.

## 9.2 API Gateway

**Technology:** Spring Cloud Gateway

Responsibilities:
- Provide a single entry point for frontend requests.
- Route requests to appropriate microservices.
- Apply gateway-level security and request handling.

## 9.3 Microservices

### Identity Service
- User registration and login.
- JWT authentication.
- User roles and permissions.

### Farm & Asset Service
- Farm management.
- Equipment registration and management.
- Equipment information.

### Telemetry Service
- Receive simulated sensor readings.
- Validate and store sensor data.
- Retrieve historical readings.

### Prediction Service
- Handle prediction requests.
- Communicate with the Python AI/ML service.
- Store prediction results and anomaly events.

### Maintenance Service
- Generate maintenance recommendations.
- Create and manage work orders.
- Assign technicians.
- Maintain maintenance records.

### Notification Service
- Generate equipment alerts.
- Manage notification history.
- Notify relevant users.

## 9.4 AI/ML Service

**Technology:** Python, Scikit-learn

Responsibilities:
- Analyse equipment sensor data.
- Detect abnormal operating conditions.
- Predict potential equipment failures.
- Return prediction results and risk classifications.

## 9.5 Infrastructure Components

- Eureka Service Discovery
- RabbitMQ Message Broker
- PostgreSQL Databases
- Docker and Docker Compose
- Prometheus and Grafana for monitoring

# 10. Database Design Strategy

AgriPulse AI will follow the **Database-per-Service** pattern.

Each microservice will manage its own database. Services should not directly access another service's database.

## 10.1 Identity Database

Main tables:
- users
- roles
- user_roles

## 10.2 Farm & Asset Database

Main tables:
- farms
- equipment
- sensor_configurations

## 10.3 Telemetry Database

Main tables:
- sensor_readings
- simulation_sessions

## 10.4 Prediction Database

Main tables:
- predictions
- anomaly_events

## 10.5 Maintenance Database

Main tables:
- maintenance_work_orders
- maintenance_records
- maintenance_recommendations

## 10.6 Notification Database

Main tables:
- notifications

**Database Design Consideration:**

Each service owns its data. When another service needs information, it should communicate through the relevant API or messaging mechanism.

Cross-service database foreign keys will not be used. Related entity identifiers will be stored as external IDs.

# 11. AI/ML Strategy

The project will use machine learning techniques to analyse equipment sensor readings.

## 11.1 Sensor Parameters

The initial simulation will consider:

- Temperature
- Vibration
- Pressure
- Motor Current
- Water Flow Rate

## 11.2 Planned Machine Learning Techniques

| Technique | Purpose |
|---|---|
| Random Forest | Equipment failure classification |
| XGBoost | Alternative failure prediction model |
| Isolation Forest | Anomaly detection |

The final models will be selected after evaluating the available data and model performance.

## 11.3 Risk Classification

Prediction results will be presented using three categories:

- Low Risk
- Medium Risk
- High Risk

## 11.4 Model Evaluation

The following evaluation metrics will be considered:

- Accuracy
- Precision
- Recall
- F1-Score
- ROC-AUC
- Confusion Matrix

**Dataset Note:** The UCI AI4I 2020 dataset may be used as an initial industrial predictive-maintenance learning benchmark. Since it is not specifically an agricultural irrigation pump dataset, the project will also develop documented simulated irrigation-pump sensor data and evaluate its performance separately.

# 12. Technology Stack

| Component | Technology |
|---|---|
| Frontend | React.js |
| Backend | Java 21, Spring Boot |
| Microservices | Spring Cloud |
| API Gateway | Spring Cloud Gateway |
| Service Discovery | Netflix Eureka |
| Security | Spring Security, JWT |
| AI/ML | Python, Scikit-learn |
| Database | PostgreSQL |
| Messaging | RabbitMQ |
| Containerization | Docker, Docker Compose |
| Testing | JUnit 5, Mockito, Testcontainers |
| API Documentation | OpenAPI / Swagger |
| CI/CD | GitHub Actions |
| Monitoring | Prometheus, Grafana |

# 13. Development Phases

## Phase 01 – Requirements & System Design
- Define project requirements.
- Identify system actors and use cases.
- Design system architecture.
- Prepare UML diagrams.
- Design initial database structure.

## Phase 02 – Project Setup & Infrastructure
- Set up the GitHub repository.
- Create the frontend and backend project structures.
- Configure Spring Boot microservices.
- Configure API Gateway and Eureka.
- Set up PostgreSQL and RabbitMQ.
- Configure Docker.

## Phase 03 – Core Backend Development
- Implement Identity Service.
- Implement Farm & Asset Service.
- Implement Telemetry Service.
- Develop REST APIs.
- Implement security and validation.

## Phase 04 – AI/ML Development
- Prepare sensor datasets.
- Develop data preprocessing pipelines.
- Train and evaluate machine learning models.
- Implement anomaly detection.
- Develop the Python AI/ML API.

## Phase 05 – Maintenance & Notification Services
- Implement Prediction Service.
- Implement Maintenance Service.
- Implement Notification Service.
- Integrate asynchronous messaging.

## Phase 06 – Frontend Development
- Develop authentication screens.
- Develop farm and equipment management.
- Develop monitoring dashboards.
- Display AI predictions and analytics.
- Develop maintenance management screens.

## Phase 07 – Testing & Quality Assurance
- Perform unit testing.
- Perform integration testing.
- Perform API testing.
- Perform security testing.
- Evaluate AI/ML model performance.

## Phase 08 – Deployment & Monitoring
- Containerize the application.
- Configure deployment workflows.
- Implement application monitoring.
- Prepare project documentation.

# 14. Project Status

The project is currently in the initial requirements and system design phase.

Implementation will proceed incrementally, following the defined development phases.