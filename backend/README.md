# NaviSense backend

1. Import `../database/navisense.sql` into MySQL Workbench.
2. Copy `.env.example` to `.env` and enter your MySQL connection values and a private `JWT_SECRET`.
3. Run `npm install`, then `npm start`.
4. Test `GET http://localhost:3000/api/health`.

Endpoints:
- `POST /api/auth/login-or-register` — create account on first valid login, authenticate existing account after that.
- `GET /api/floors`
- `GET /api/destinations?floor=Ground%20Floor`
- `POST /api/history` (Bearer token)
- `GET /api/history` (Bearer token)
- `GET /api/help`
