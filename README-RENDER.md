# Render version (free, no credit card)

Same app on Render: static site (frontend) -> Docker web service (API) -> free PostgreSQL.
`render.yaml` defines all three. The DB credentials are injected by Render from the database
into env vars, so nothing secret is in the repo.

## Steps
1. Push the repo to GitHub.
2. Sign up at render.com with your GitHub account.
3. New > Blueprint > pick the repo > Apply. When it asks for `CORS_ORIGIN`, type a placeholder
   (e.g. `https://placeholder.onrender.com`). The first build takes several minutes.
4. Open the dashboard and copy the two URLs: `notes-api` (https://notes-api-xxxx.onrender.com)
   and `notes-web`.
5. Edit `web/config.js`: set `apiUrl` to the API URL (no trailing slash), commit and push.
   The static site redeploys by itself.
6. In `notes-api` > Environment, set `CORS_ORIGIN` to the web URL (no trailing slash) and save.
7. Open the web URL and test add, edit and delete.

## Things to know
- The free API spins down after 15 minutes idle; the first request afterwards takes about a minute.
  Open the site a few minutes before recording so it is awake.
- If the API log shows an SSL error connecting to the database, set `DB_SSLMODE=prefer`.
- Clean up after the video: delete the three services/database from the dashboard.
