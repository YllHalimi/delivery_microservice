
## DOC.md – How to Build and Run BayzDelivery Application

### Requirements

- Java 17
- Docker 
- Git
---

### Run the Application with Docker

#### 1. Go to docker-support branch
```
git checkout docker-support
```
#### 2. Build the Docker Image

In the project root directory (where the `Dockerfile` is located), run:

```bash
docker build -t bayz-delivery .
```

This will:
- Use Gradle to build the application with `bootJar`
- Copy the build in  the /app/bayz-delivery-0.0.1-SNAPSHOT.jar
- Copy application-docker.properties in the /app/application.yml
- Set spring.config.location to point at app/application.yml
- Create docker image using `azul/zulu-openjdk-alpine:17-jre`

---

#### 3. Run the Docker Container

In the project root directory (where the `docker-compose.yml` is located), run:

```bash
docker compose up
```
This will:
- Create two containers: bayzdelivery_db & bayzdelivery_app 
- bayzdelivery_app will be dependent on bayzdelivery_db
- Communication between those containers will be possible through network bridge


---

#### 4. API DOCUMENTATION

Once the container is running, you can find API Documentation in

```
src/main/resources/postman_collection.json
```
or
```
https://testhalimi.postman.co/workspace/Test-Halimi's-Workspace~a2fe67b2-e3a0-4623-84ac-ab07279a8efa/collection/45279583-e251961e-28f1-416c-8a8a-61753177cf2f?action=share&creator=45279583
```

Use tools like Postman, cURL, or your browser to hit endpoints such as:

- `POST /deliveries/pick`
- `POST /deliveries/complete`
- `GET /deliveries/{delivery-id}`
- `GET /deliveries/commission-overview?start-time=...&end-time=...`

---

### Alternative: Build Without Docker application image

If you want to run locally using Gradle (without Docker):

```bash
git checkout main             # Checkout main
docker compose up             # Create database Container
./gradlew clean bootJar       # Linux/macOS
.\gradlew.bat clean bootJar   # Windows

java -jar .\build\libs\bayz-delivery-0.0.1-SNAPSHOT.jar
```
This will:
- Create docker database container
- Build the application
- Run the build
- Communicate with database


### Notes
- Make sure port `8081` and `5432` is free.
- main and docker-support branches have different docker-compose file.

