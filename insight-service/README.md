Home Energy Tracker
📌 About The Project
Home Energy Tracker is a Spring Boot microservices project that helps users monitor their home energy consumption.

The system collects energy usage data from different devices and provides useful insights and tips to help users save energy.

🛠️ Technologies Used
Java 21
Spring Boot
Spring AI
Ollama (Local LLM)
MySQL
InfluxDB
Docker
Maven
Lombok
REST APIs
🏗️ Microservices
The project consists of the following microservices:

User Service: Manages users.
Device Service: Manages devices and their information.
Ingestion Service: Collects and stores energy usage data.
Usage Service: Retrieves and aggregates energy consumption data.
Insight Service: Uses AI to analyze energy consumption and provide useful insights and energy-saving tips.
🤖 AI Integration
The Insight Service uses Spring AI with Ollama to communicate with a locally running LLM.

It provides two main features:

Energy Overview: Analyzes the user's energy consumption over the last 3 days and provides useful insights.
Saving Tips: Generates practical tips to help users reduce their energy consumption.
⚙️ How It Works
Users and their devices are managed through the User and Device Services.
The Ingestion Service collects energy consumption data.
The Usage Service retrieves and aggregates data for the user's devices.
The Insight Service sends the collected data to the local AI model.
The AI model returns useful insights and energy-saving tips.
🚀 Getting Started
Clone the repository.
Make sure Java 21, Maven, Docker, and Ollama are installed.
Start the required Docker containers.
Pull and run your desired Ollama model.
Run the microservices.
Use Postman to test the available REST APIs.
🎯 Project Goal
The main goal of this project is to practice building a real-world Spring Boot microservices application and understand how different services communicate with each other, work with databases, and integrate with AI models.