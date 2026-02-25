# AnnoHeir

**AnnoHeir** is a Java annotation processor that automatically generates generic wrapper classes for your custom types. For example, by simply annotating a class with `@ListClass`, the processor generates a corresponding `*List` class that extends `ArrayList` and implements `List`.

## Features

- 🚀 Automatic code generation at compile time
- 📦 Type-safe generic wrappers
- 🛠 Uses JavaPoet for clean code generation
- ✅ Integrates seamlessly with Maven projects

## Project Structure

```
annoheir/
├── annotation/     # Contains the @ListClass annotation definition
├── processor/      # Contains the annotation processor implementation
└── test/           # Integration tests and examples
```

## Requirements

- Java 21 or higher
- Maven 3.6+

## Usage

### 1. Add Dependencies

Add the annotation and processor modules to your `pom.xml`:

```xml
<dependencies>
    <dependency>
        <groupId>top.whitepaper233</groupId>
        <artifactId>annotation</artifactId>
        <version>1.0-SNAPSHOT</version>
    </dependency>
    <dependency>
        <groupId>top.whitepaper233</groupId>
        <artifactId>processor</artifactId>
        <version>1.0-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.13.0</version>
            <configuration>
                <annotationProcessorPaths>
                    <path>
                        <groupId>top.whitepaper233</groupId>
                        <artifactId>processor</artifactId>
                        <version>${project.version}</version>
                    </path>
                </annotationProcessorPaths>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### 2. Annotate Your Class

Simply add the `@ListClass` annotation to any class:

```java
package top.whitepaper233;

@ListClass
public class User {
    private String name;
}
```

### 3. Generated Code

After compilation, a `UserList` class will be automatically generated:

```java
package top.whitepaper233;

@Generated(value = "top.whitepaper233.processor.ListClassProcessor", date = "2026-02-25")
public class UserList extends ArrayList<User> implements List<User> {
    public UserList() {
        super();
    }
    
    public UserList(Collection<? extends User> c) {
        super(c);
    }
}
```

### 4. Use the Generated Class

```java
UserList users = new UserList();
users.add(new User("Alice"));
users.add(new User("Bob"));
```

## Building from Source

```bash
# Clone the repository
git clone https://github.com/WhitePaper233/annoheir.git
cd annoheir

# Build the project
mvn clean install
```
