# FarmConnect-Complete-LivePrice
# 🌿 FarmConnect – Direct Farmer–Buyer Communication Platform

**FarmConnect: A Digital Platform for Direct Farmer–Buyer Communication and Crop Trading with AI-Based Crop Price Prediction**

FarmConnect is a web-based agricultural platform designed to connect farmers directly with buyers. It helps farmers list their crops, communicate with buyers, manage orders, and understand estimated crop prices using machine learning.

The platform aims to reduce communication barriers between farmers and buyers and provide useful market price insights.

## 🎯 Project Objectives

- Connect farmers and buyers through a common digital platform.
- Allow farmers to list and manage their available crops.
- Enable buyers to browse crops and place orders.
- Provide direct communication between farmers and buyers.
- Predict estimated crop prices using historical market data and Linear Regression.
- Display market price information through available data sources.

## ✨ Key Features

### 👨‍🌾 Farmer Module
- Farmer registration and login.
- Manage personal profile.
- Add and manage crop listings.
- View and manage incoming orders.
- Accept or reject buyer orders.

### 🛒 Buyer Module
- Buyer registration and login.
- Browse available crops.
- View crop details and prices.
- Place crop orders.
- Track order status.
- View farmer contact information when an order is accepted.

### 🤖 AI-Based Crop Price Prediction
- Uses historical crop price data.
- Uses Python and Pandas for data processing.
- Applies Linear Regression for price prediction.
- Provides estimated future crop prices.
- Integrates market price information through the available API configuration.

**Note:** Prediction results are estimates and may differ from actual market prices.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| HTML5 | Frontend structure |
| CSS3 | Frontend styling |
| JavaScript | Frontend functionality |
| Java 17 | Backend programming |
| Spring Boot 3 | REST API development |
| Spring Data JPA | Database operations |
| Spring Security | Authentication and authorization |
| MySQL 8 | Database |
| Python | AI service |
| FastAPI | AI service API |
| Pandas | Data processing |
| NumPy | Numerical operations |
| Scikit-learn | Linear Regression model |
| JWT | Authentication tokens |

## 🏗️ Project Architecture

```text
FarmConnect
│
├── frontend/
│   ├── index.html
│   ├── farmer-dashboard.html
│   ├── buyer-dashboard.html
│   ├── style.css
│   └── JavaScript files
│
├── backend/
│   ├── src/main/java/
│   │   └── com/farmconnect/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── entity/
│   │       ├── dto/
│   │       ├── security/
│   │       └── exception/
│   │
│   ├── src/main/resources/
│   └── pom.xml
│
├── ai-service/
│   ├── app.py
│   └── requirements.txt
│
├── .gitignore
└── README.md
```

## ⚙️ Installation and Setup

### Prerequisites

Install the following software:

- Java JDK 17
- Maven
- MySQL 8
- Python 3.12
- Git
- Web browser

### 1. Clone the Repository

```bash
git clone https://github.com/SantoshMunavalli/FarmConnect-Complete-LivePrice.git
```

### 2. Set Up the Database

1. Start MySQL Server.
2. Create a database for FarmConnect.
3. Configure your database connection using environment variables or your local application configuration.
4. Execute the database schema if required.

### 3. Run the Backend

Navigate to the backend folder:

```bash
cd FarmConnect-Complete/backend
```

Run:

```bash
mvn spring-boot:run
```

### 4. Run the AI Service

Navigate to the AI service folder:

```bash
cd FarmConnect-Complete/ai-service
```

Create a virtual environment and install dependencies:

```bash
python -m venv .venv
```

Activate it on Windows:

```powershell
.venv\Scripts\activate
```

Install requirements:

```bash
pip install -r requirements.txt
```

Start the AI service:

```bash
uvicorn app:app --reload --port 8000
```

### 5. Run the Frontend

Open the frontend `index.html` file in your browser or use a local development server.

Ensure the backend and AI service are running and their configured URLs are correct.

## 📊 AI Crop Price Prediction

FarmConnect uses Linear Regression to estimate crop prices based on available historical market price records.

**Basic workflow:**

1. Collect historical crop price data.
2. Process and clean the dataset using Pandas.
3. Train a Linear Regression model.
4. Provide relevant crop information to the model.
5. Generate an estimated crop price.
6. Display the prediction on the frontend.

The quality of predictions depends on the availability and accuracy of the dataset.

## 📂 Dataset

The AI service uses a CSV dataset containing crop market price records.

The dataset may include:
- Crop name
- Market name
- Market location
- Price per kilogram
- Observation date
- Data source

The bundled sample dataset is for demonstration. Replace it with verified historical market data for meaningful model training and evaluation.

## 🔐 Security

- Password-based user authentication.
- JWT-based authentication.
- Role-based access for farmers and buyers.
- Database credentials and API keys should be configured locally and must not be committed to GitHub.

## 🚀 Future Enhancements

- AI-based plant disease detection.
- Improved crop price prediction models.
- Additional agricultural market data sources.
- Transportation and delivery coordination.
- Support for additional buyer categories such as retailers and restaurants.

## 👨‍💻 Developer

**Santosh Munavalli**

GitHub: [SantoshMunavalli](https://github.com/SantoshMunavalli)

## 📌 Project Information

**Project Name:** FarmConnect

**Project Type:** Academic Mini Project

**Domain:** Smart Agriculture / Web Development / Machine Learning

**Purpose:** Direct Farmer–Buyer Communication and AI-Based Crop Price Prediction

---

*FarmConnect – Connecting Farmers and Buyers Through Technology.* 🌱
