# RiskPulse Frontend

Static frontend for the RiskPulse microservices project.

## Files

- `index.html` - main dashboard UI
- `style.css` - visual design and responsive layout
- `script.js` - API integration and interactivity

## Default service URLs

- Transaction service: `http://localhost:8081`
- Fraud service: `http://localhost:8082`
- Alert service: `http://localhost:8083`
- Analytics service: `http://localhost:8084`

## Notes

- The page can be opened directly in a browser or served from a simple local static server.
- The frontend stores custom endpoint overrides in `localStorage`.
- CORS support was added to the backend services for browser access from `localhost:3000`, `127.0.0.1:3000`, and `file://` style `null` origins.
