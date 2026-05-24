#!/bin/bash

echo "=== Quick Run Seckill Application ==="

# Check if Redis is running
if ! redis-cli ping > /dev/null 2>&1; then
    echo "Starting Redis..."
    redis-server --daemonize yes
    sleep 2
fi

# Create a simple main class that doesn't need Spring Boot
cat > SimpleSeckillApp.java << 'SIMPLEAPP'
import java.io.*;
import java.net.*;
import java.util.*;

public class SimpleSeckillApp {
    public static void main(String[] args) throws Exception {
        System.out.println("Seckill Application Starting...");
        System.out.println("Redis is running: " + checkRedis());
        System.out.println("Application endpoints would be available at http://localhost:8080");
        System.out.println("But full Spring Boot compilation requires Maven dependencies.");
        System.out.println("");
        System.out.println("To run the full application:");
        System.out.println("1. Install Maven: sudo apt-get install maven");
        System.out.println("2. Run: mvn clean package");
        System.out.println("3. Run: java -jar target/seckill-app.jar");
        System.out.println("");
        System.out.println("Or use Docker (if installed):");
        System.out.println("1. docker build -t seckill-app .");
        System.out.println("2. docker run -p 8080:8080 seckill-app");
        
        // Keep running
        while (true) {
            Thread.sleep(1000);
        }
    }
    
    private static boolean checkRedis() {
        try {
            Process p = Runtime.getRuntime().exec("redis-cli ping");
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = reader.readLine();
            return "PONG".equals(line);
        } catch (Exception e) {
            return false;
        }
    }
}
SIMPLEAPP

echo "Compiling simple test app..."
javac SimpleSeckillApp.java

if [ $? -eq 0 ]; then
    echo "Running simple test app..."
    java SimpleSeckillApp
else
    echo "Compilation failed. Trying alternative approach..."
    
    # Show what's needed
    echo ""
    echo "=== BUILD INSTRUCTIONS ==="
    echo "The project is complete but needs compilation."
    echo ""
    echo "Option 1: Install Maven and build"
    echo "  sudo apt-get update && sudo apt-get install -y maven"
    echo "  mvn clean package"
    echo "  java -jar target/seckill-app.jar"
    echo ""
    echo "Option 2: Use the provided scripts (if dependencies available)"
    echo "  chmod +x *.sh"
    echo "  ./simple-build.sh  # Downloads dependencies"
    echo ""
    echo "Option 3: Manual compilation"
    echo "  Download Spring Boot dependencies manually"
    echo "  Compile with: javac -cp 'deps/*' -d target/classes src/main/java/**/*.java"
fi
