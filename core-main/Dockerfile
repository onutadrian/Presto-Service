# Use a base image with Java installed
FROM openjdk:20

ENV TZ=Europe/Bucharest
RUN rm -f /etc/localtime \
    && ln -snf /usr/share/zoneinfo/$TZ /etc/localtime \
    && echo $TZ > /etc/timezone

# Set the working directory
WORKDIR /app

# Copy the JAR file into the container
COPY target/menteno-core-0.0.1-SNAPSHOT.jar .

# Expose the port your application listens on (if applicable)
EXPOSE 8080

# Define the command to run your Java application
CMD ["java", "-jar", "menteno-core-0.0.1-SNAPSHOT.jar"]
