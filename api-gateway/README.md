API Gateway
Overview

The API Gateway is the single entry point for clients to communicate with our Microservices system.

Instead of calling each microservice directly, the client sends all requests to the API Gateway, which forwards each request to the correct service.

Why Do We Need an API Gateway?

Without an API Gateway:

The client needs to know the address and port of every microservice.
Any change in a service endpoint may require changes on the client side.
Common features like authentication and rate limiting need to be handled separately by different services.

With an API Gateway:

The client communicates with one entry point.
The Gateway handles routing requests to the correct microservice.
Changes to internal services can be handled without changing the client.
We have one central place to add features like authentication and rate limiting.
How Does It Work?
The client sends a request to the API Gateway.
The API Gateway checks the request path.
It forwards the request to the corresponding microservice.
The microservice processes the request and returns a response.
The API Gateway sends the response back to the client.
Project Configuration

We use Spring Cloud Gateway to implement the API Gateway.

The Gateway runs on port 9000 and forwards requests to the following services:

Microservice	Port
User Service	8080
Device Service	8081
Ingestion Service	8082
Insight Service	8085
Example

When the client wants to get a device:

Instead of calling the Device Service directly:

http://localhost:8081/api/v1/device/1

The client calls the API Gateway:

http://localhost:9000/api/v1/device/1

The API Gateway forwards the request to the Device Service and returns the response to the client.

Technologies Used
Java 21
Spring Boot 4
Spring Cloud Gateway (Server Web MVC)
Important Note

Currently, the API Gateway works mainly as a Proxy and Router.

In future implementations, we can use it to handle common concerns such as authentication, rate limiting, and circuit breakers.