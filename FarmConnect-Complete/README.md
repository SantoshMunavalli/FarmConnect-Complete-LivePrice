# FarmConnect — Full-Stack Mini Project

FarmConnect is a college mini-project prototype for direct farmer–buyer crop trading with a historical-data crop-price estimate. It uses:

- **Frontend:** HTML, CSS, vanilla JavaScript
- **Backend:** Java 17+, Spring Boot, Spring Security, JWT, Spring Data JPA
- **Database:** MySQL 8+
- **AI prediction service:** Python, FastAPI, Pandas, scikit-learn Linear Regression

> **Important:** The bundled crop-price CSV contains demonstration values so the AI flow can be tested. Replace it with trusted, sourced historical market-price data before presenting predictions as real market estimates. Predictions are not guarantees.

## Project structure

```text
FarmConnect-Complete/
├── frontend/
│   ├── index.html                 # Home, About, Contact, Login, Register
│   ├── style.css
│   ├── script.js                 # Registration/login API integration
│   ├── config.js                 # Frontend API base URL
│   ├── farmer-dashboard.html
│   ├── buyer-dashboard.html
│   ├── dashboard.css
│   ├── dashboard.js              # Authenticated crop/order/profile/prediction UI
│   └── farmconnect-bg.jpeg
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/farmconnect/
│       │   ├── FarmConnectApplication.java
│       │   ├── controller/        # Auth, crops, orders, profiles, predictions
│       │   ├── dto/               # API request/response records
│       │   ├── entity/            # JPA entities and enums
│       │   ├── exception/         # Standard API error responses
│       │   ├── repository/        # Spring Data repositories
│       │   ├── security/          # JWT filter/provider and CORS/security config
│       │   └── service/           # Authentication, crop and order business logic
│       └── resources/
│           ├── application.properties
│           └── db/schema.sql
└── ai-service/
    ├── app.py
    ├── requirements.txt
    └── data/crop_prices.csv
```

## 1. Requirements

Install and verify:

1. JDK 17 or newer (`java -version`)
2. Maven 3.9+ (`mvn -version`)
3. MySQL 8+ and MySQL Workbench or a MySQL terminal
4. Python 3.10+ (`python --version`)
5. VS Code Live Server extension (or another local static web server)

## 2. Create the database

1. Start the MySQL server.
2. Open MySQL Workbench.
3. Open `backend/src/main/resources/db/schema.sql` and execute the whole script.
4. Confirm the `farmconnect` database has tables: `users`, `farmer_profiles`, `buyer_profiles`, `crop_listings`, `orders`, and `crop_price_history`.

The backend uses `spring.jpa.hibernate.ddl-auto=validate`, so create the schema before starting Spring Boot.

## 3. Start the Java backend (Windows PowerShell)

Open a terminal at the `FarmConnect-Complete` folder, then run:

```powershell
cd backend
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
mvn spring-boot:run
```

Replace `YOUR_MYSQL_PASSWORD` with your actual local MySQL password. Keep this terminal open while testing. The generated JWT secret is for this terminal session; generate a new one when you start a new session.

Backend base URL: `http://localhost:8080`

If your database uses a different host, port, or database name, set `DB_URL` as an environment variable. Do not commit real passwords or JWT secrets to GitHub.

## 4. Start the Python AI prediction service

Open a **second** terminal at the `FarmConnect-Complete` folder:

```powershell
cd ai-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
uvicorn app:app --reload --host 127.0.0.1 --port 8000
```

If PowerShell blocks virtual-environment activation, either use a permitted Python environment or run `.venv\Scripts\python.exe -m pip install -r requirements.txt` and `.venv\Scripts\python.exe -m uvicorn app:app --reload --host 127.0.0.1 --port 8000`.

AI health endpoint: `http://127.0.0.1:8000/health`
AI docs: `http://127.0.0.1:8000/docs`

The Java backend forwards `/api/predictions/crops` and `POST /api/predictions` to this service.


### Optional: Enable Live Mandi Prices (data.gov.in / AGMARKNET)

By default, the AI prediction service works out-of-the-box using the bundled historical dataset (`ai-service/data/crop_prices.csv`) and automatically falls back to it whenever offline. To enable live daily mandi prices on the Price Prediction dashboard:

1. Create a free account at [data.gov.in](https://data.gov.in/) and generate your API key from your profile dashboard.
2. Set `DATA_GOV_API_KEY` before starting the Python AI service in PowerShell:

```powershell
$env:DATA_GOV_API_KEY = "YOUR_DATA_GOV_API_KEY"
uvicorn app:app --reload --host 127.0.0.1 --port 8000
```

Live mandi rates appear inside the **Price Prediction** dashboard, where farmers can compare the live and AI-predicted price and directly save their **Expected Price** to a new or existing crop listing.

## 5. Run the frontend

1. Open the `frontend` folder in VS Code.
2. Right-click `index.html` and select **Open with Live Server**.
3. The default frontend API URL is configured in `frontend/config.js`:

```js
window.FARMCONNECT_API_URL = "http://localhost:8080/api";
```

Use Live Server on port `5500` or `5501`; those local origins are permitted by the backend configuration. Keep the Java and Python terminals running.

## 6. Test the application

1. Open the homepage served by Live Server.
2. Select **Register** and create a test account as either **Farmer** or **Buyer**. Use a 10-digit test mobile number and a password of at least 8 characters.
3. Registration returns a JWT; the frontend stores it in browser local storage and opens the correct dashboard.
4. Log in with the same credentials in a new session if needed.
5. **Farmer:** add, edit or delete crop listings; view incoming orders; accept/reject pending orders; mark accepted orders as delivered; save profile contact details.
6. **Buyer:** search/filter crops; place an order; view or cancel pending orders; save profile contact details.
7. Open **Price Prediction**, select a crop, and click **Predict Price**. The Python service trains a simple Linear Regression model on that crop's demonstration history and estimates the next point in the series.

## API overview

All routes are under `http://localhost:8080/api`.

| Method | Endpoint | Authentication | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Register farmer or buyer |
| POST | `/auth/login` | Public | Login and receive JWT |
| GET | `/auth/me` | Bearer token | Verify current session |
| GET | `/crops?search=tomato&quality=A` | Public | Browse available crops |
| GET | `/crops/my` | Bearer token | Current farmer's listings |
| POST | `/crops` | Farmer token | Create crop listing |
| PUT | `/crops/{id}` | Farmer token | Update own listing |
| DELETE | `/crops/{id}` | Farmer token | Delete own listing |
| POST | `/orders` | Buyer token | Place order |
| GET | `/orders/my` | Bearer token | List current user's orders |
| PATCH | `/orders/{id}/status` | Bearer token | Accept/reject/deliver/cancel an authorized order |
| GET | `/profiles/me` | Bearer token | Read profile and contact fields |
| PUT | `/profiles/me` | Bearer token | Save email/location/address |
| GET | `/predictions/crops` | Bearer token | List crops in AI dataset |
| POST | `/predictions` | Bearer token | Request price estimate; JSON body `{"cropName":"Tomato"}` |

For protected requests, send `Authorization: Bearer <token>`.

## GitHub Pages and online deployment

GitHub Pages can serve only the static frontend; it cannot run Spring Boot, MySQL or the Python model. For a public live deployment:

1. Deploy the Spring Boot backend and Python AI service to hosting that supports them.
2. Use a hosted MySQL database and configure its credentials securely on the backend host.
3. Change `frontend/config.js` to the deployed backend URL, for example `https://YOUR-BACKEND-HOST/api`.
4. Set `FRONTEND_ORIGIN` on the backend to your exact GitHub Pages origin, such as `https://YOUR-GITHUB-USERNAME.github.io`. The origin does not include the repository path.
5. Deploy the frontend files through GitHub Pages.

Do not point a public GitHub Pages frontend at `localhost`; visitors' browsers interpret that as their own computer, not your server.

## Known mini-project limitations

- Bundled price history is demonstration data, not verified official market data.
- The price model is intentionally simple Linear Regression; model evaluation and more reliable data are needed for meaningful agricultural forecasting.
- Authentication uses JWT in browser local storage for a classroom prototype. Review the security model before any real-world deployment.
- Profile fields are email, location and address; changing the account name/mobile is not included.
- Add automated integration tests and further authorization review before using real accounts or market data.
