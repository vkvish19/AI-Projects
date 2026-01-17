# ✅ JAR is Now Fixed and Working!

## What Was the Problem?

The Spring Boot Maven Plugin was not configured with the main class, resulting in:
```
no main manifest attribute, in target/my-todo-list-1.0.0.jar
```

## What Was Fixed?

Updated `pom.xml` to configure the Spring Boot Maven plugin:

```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <mainClass>io.github.vkvish19.TodoListApplication</mainClass>
    </configuration>
    <executions>
        <execution>
            <goals>
                <goal>repackage</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

## How to Build and Run

### 1. Build the JAR
```bash
cd /d/Learn/AI/my-todo-list
mvn clean package -DskipTests
```

### 2. Run the Application
```bash
java -jar target/my-todo-list-1.0.0.jar
```

### 3. Access the Application
Open your browser to: **http://localhost:8080**

## Verify the Manifest

You can verify the JAR has the correct manifest:

```bash
unzip -p target/my-todo-list-1.0.0.jar META-INF/MANIFEST.MF
```

Should show:
```
Main-Class: org.springframework.boot.loader.launch.JarLauncher
Start-Class: io.github.vkvish19.TodoListApplication
```

## ✅ Status: FIXED and WORKING!

The application now starts successfully as an executable JAR! 🎉

