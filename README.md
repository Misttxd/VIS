# VIS – Kitchen Management Information System

A semester project for the Information Systems Development course. The application is used to manage ingredients and stock, maintain recipes, and plan meals in a food service operation.

## Project Contents

| Component | Description | Folder |
| --- | --- | --- |
| **Backend** | A REST API in Java with Spring Boot, application logic, and data storage in PostgreSQL or CSV | [REST](./REST) |
| **Frontend** | A web interface in React and TypeScript for working with stock, ingredients, recipes, and plans | [UI](./UI) |
| **Documentation** | Project vision, UML diagrams, screen designs, and descriptions of the design patterns used | [Documentation](./Documentation) |

## Main Features

- Management of ingredients, categories, and minimum stock levels.
- Tracking of deliveries, expiration dates, and stock withdrawals.
- Creation of recipes with ingredients, instructions, and serving counts.
- Meal planning and calculation of available servings and missing ingredients.
- Confirmation of meal preparation with stock deduction by expiration date.
- User login with administrator or regular user roles.

## Technologies Used

- **Backend:** Java 21, Spring Boot, JDBC, Maven.
- **Data storage:** PostgreSQL or CSV, Docker Compose for the database.
- **Frontend:** React, TypeScript, Vite.
- **Documentation:** LaTeX, UML.
