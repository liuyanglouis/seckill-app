#!/bin/bash

# Build script for Seckill Application

echo "Cleaning previous build..."
rm -rf target/

echo "Creating target directories..."
mkdir -p target/classes

echo "Compiling Java source files..."
find src/main/java -name "*.java" > sources.txt
javac -cp "lib/*" -d target/classes @sources.txt

if [ $? -eq 0 ]; then
    echo "Compilation successful!"

    echo "Copying resources..."
    cp -r src/main/resources/* target/classes/

    echo "Creating JAR file..."
    jar cvfe target/seckill-app.jar com.example.seckill.SeckillApplication -C target/classes .

    echo "Build completed! JAR file: target/seckill-app.jar"
else
    echo "Compilation failed!"
    exit 1
fi