# Digital Evidence Chain of Custody System

## 1. Project Description

The Digital Evidence Chain of Custody System is a distributed application designed to manage digital evidence and maintain a record of its custody throughout an investigation.

The system allows investigators to register digital evidence, assign it to investigators, transfer custody, verify file integrity, and review the complete custody history.

The application uses separate Evidence and Audit services that communicate through REST APIs and RabbitMQ messaging. Each service maintains its own SQLite database.  The system also integrates with the MalwareBazaar API to perform hash-based malware lookups.

## 2. Main Features

- Register digital evidence using its file name, description, and file path.
- Automatically calculate and store the SHA-256 hash of registered evidence.
- Retrieve registered evidence.
- Assign evidence to investigators.
- Transfer evidence between investigators.
- Publish evidence custody events through RabbitMQ.
- Receive and store custody events in the Audit Service.
- Retrieve the custody history of evidence.
- Verify file integrity by recalculating and comparing SHA-256 hashes.
- Perform malware hash lookups using the MalwareBazaar API.
- Maintain separate databases for the Evidence Service and Audit Service.

## 3. Architecture

The system is divided into four Maven projects:

#### Evidence Service

- Runs on port `8081`.
- Provides REST endpoints for evidence management.
- Handles evidence registration, assignment, transfer, and integrity verification.
- Calculates SHA-256 hashes.
- Publishes custody events through RabbitMQ.
- Integrates with MalwareBazaar.

#### Audit Service

- Runs on port `8082`.
- Consumes evidence events from RabbitMQ.
- Stores custody events in its own SQLite database.
- Provides REST endpoints to retrieve evidence custody history.

#### Console Client

- Provides a console-based interface for investigators.
- Communicates with the Evidence Service and Audit Service through REST APIs.
- Allows investigators to perform evidence management operations and review custody history.

#### Acceptance Tests

- Contains automated end-to-end acceptance tests.
- Tests the complete evidence registration and verification workflow.
- Tests the custody lifecycle and RabbitMQ event delivery.
- Tests MalwareBazaar hash lookup functionality.

#### Communication Flow

The application uses two main communication mechanisms:

- **REST APIs:** The Console Client communicates with the Evidence Service and Audit Service.
- **RabbitMQ:** The Evidence Service publishes custody events, which are consumed by the Audit Service.

## 4. Technologies Used

- Java 21
- Spring Boot
- Maven
- SQLite
- JDBC / Spring JDBC
- REST APIs
- RabbitMQ
- JUnit 5
- MalwareBazaar API
- IntelliJ IDEA

## 5. Requirements

Before running the application, install:

- **JDK 21** or later compatible with the project.
- **IntelliJ IDEA** or another Java IDE.
- **Git** (if cloning the repository).
- **Maven** or IntelliJ IDEA's bundled Maven.
- **Erlang OTP**, required by RabbitMQ.
- **RabbitMQ Server**.

The MalwareBazaar API key is optional for the basic evidence management functionality, but it is required to perform authenticated MalwareBazaar lookups.

## 6. Setup Instructions
   
#### Step 1: Download the Project

Download the repository as a ZIP file from GitHub and extract it.

#### Step 2: Open the Maven Projects

The repository contains four Maven projects:

1. `evidence-service`
2. `audit-service`
3. `console-client`
4. `acceptance-tests`

Open the project directories in IntelliJ IDEA and allow Maven to import the dependencies. If the projects are contained in one parent Maven project, open the root directory instead.

#### Step 3: Configure the JDK

1. Open File → Project Structure → Project.
2. Set the Project SDK to JDK 21.
3. Apply the changes.
4. Verify that all Maven projects use the correct JDK.

#### Step 4: Install and Start RabbitMQ

RabbitMQ is required for communication between the Evidence Service and Audit Service.

First, install Erlang OTP and RabbitMQ Server.

On Windows, open PowerShell as an administrator and check the RabbitMQ service:
`Get-Service RabbitMQ`

If the service is installed, start it using:
`Start-Service RabbitMQ`

Verify that it is running:
`Get-Service RabbitMQ`


The application uses the following RabbitMQ configuration:

- Exchange: `evidence.exchange`
- Routing key: `evidence.event`

Make sure the RabbitMQ host, port, username, password, and other connection settings in the application configuration match your local RabbitMQ installation.

If the application uses a dedicated RabbitMQ user, create that user and grant it the necessary permissions.

#### Step 5: Configure the MalwareBazaar API Key

The MalwareBazaar integration requires an API key.

If you want to use this functionality:

1. Obtain an API key from MalwareBazaar.
2. Open IntelliJ IDEA.
3. Select Run → Edit Configurations.
4. Select the Evidence Service run configuration.
5. Add the following environment variable: `MALWAREBAZAAR_API_KEY=YOUR_API_KEY`

6. Save the configuration. Replace `YOUR_API_KEY` with your actual API key.

The application can run its other evidence management features without configuring this optional integration.

#### Step 6: Configure the Databases

The Evidence Service and Audit Service use separate SQLite databases.
The Evidence Service database connection is configured as:`jdbc:sqlite:./data/evidence.db`

Make sure the `data` directory exists in the appropriate working directory or that the application can create it.
The Audit Service maintains its own separate database. Its database configuration is defined in the Audit Service application configuration.
SQLite is embedded, so no separate database server installation is necessary.

#### Step 7: Run the Evidence Service

1. Open the `evidence-service` project.
2. Locate its Spring Boot main application class.
3. Run the class from IntelliJ IDEA.
4. Verify that the service starts successfully.

The Evidence Service runs on:`http://localhost:8081`

Its REST API base path is:`http://localhost:8081/api/evidence`


#### Step 8: Run the Audit Service

1. Open the `audit-service` project.
2. Locate its Spring Boot main application class.
3. Run the class from IntelliJ IDEA.
4. Verify that the service starts successfully.

The Audit Service runs on:`http://localhost:8082`

The custody history endpoint is: `http://localhost:8082/api/audit/{id}/history`

Replace `{id}` with the relevant evidence ID.

#### Step 9: Run the Console Client

1. Open the `console-client` project.
2. Locate the console application's main class.
3. Run the application from IntelliJ IDEA.
4. Follow the displayed menu instructions.

Make sure both the Evidence Service and Audit Service are running before using the Console Client.

The Console Client communicates with:

Evidence Service: `http://localhost:8081/api/evidence`

Audit Service: `http://localhost:8082/api/audit`


## 7. Running the Tests

Each Maven project contains its own tests.

To execute the tests:

1. Open the corresponding Maven project in IntelliJ IDEA.
2. Open the Maven tool window.
3. Expand Lifecycle.
4. Double-click test.

Run the acceptance tests after starting the required services and configuring RabbitMQ and the MalwareBazaar API key as needed by the tests.

The acceptance tests cover:

- Evidence registration and integrity verification.
- Evidence custody lifecycle and RabbitMQ event delivery.
- MalwareBazaar hash lookup.

## 8. Important Notes

- Start RabbitMQ before running the Evidence Service and Audit Service.
- Both backend services must be running before using the Console Client.
- Ensure that the configured RabbitMQ connection settings are correct.
- Configure the MalwareBazaar API key if you want to use the external malware lookup functionality.
- The Evidence Service and Audit Service maintain separate databases.
- SHA-256 verification detects changes to a file by comparing its current hash with its originally stored hash. A successful malware lookup indicating that a hash is not known does not guarantee that a file is safe.
