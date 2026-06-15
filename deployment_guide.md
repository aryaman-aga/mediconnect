# MediConnect Deployment Guide

This guide provides step-by-step instructions to deploy the MediConnect full-stack application. The codebase has been fully validated and optimized (including updating [Dockerfile](file:///Users/aryamanagarwal/Desktop/vs_code_Aryaman/Projects/mediconnect/backend/Dockerfile) to align with Java 21 compilation standards).

```mermaid
graph TD
    A[GitHub Repository] -->|Automatic Deploy| B(Render Backend)
    A -->|Automatic Deploy| C(Netlify Frontend)
    B -->|Connects| D[(MongoDB Atlas)]
    C -->|API Requests| B
```

---

## 🛠️ Step 1: Database Setup (MongoDB Atlas)

Before deploying the application, ensure your MongoDB Atlas database is ready:
1. Create a free-tier cluster on [MongoDB Atlas](https://www.mongodb.com/cloud/atlas).
2. Create a database named `mediconnect`.
3. In **Database Access**, create a user with read/write access.
4. In **Network Access**, whitelist `0.0.0.0/0` (allow access from anywhere) so that Render servers can connect.
5. Copy your connection string (URI). It will look similar to:
   ```text
   mongodb+srv://<username>:<password>@cluster0.x9lwwc1.mongodb.net/mediconnect?retryWrites=true&w=majority
   ```

---

## 🚀 Step 2: Deploying the Backend to Render

Render will automatically deploy the Java Spring Boot service using the root [render.yaml](file:///Users/aryamanagarwal/Desktop/vs_code_Aryaman/Projects/mediconnect/render.yaml) blueprint configured as a **Docker service** (to run Java 21 seamlessly).

### Deployment Steps:
1. Push your code to a GitHub/GitLab repository.
2. Sign in to [Render](https://render.com/).
3. Click **New** > **Blueprint**.
4. Connect your GitHub repository.
5. Render will detect [render.yaml](file:///Users/aryamanagarwal/Desktop/vs_code_Aryaman/Projects/mediconnect/render.yaml) and prompt you to create the resources.
6. Provide values for the following environment variables:
   * `MONGODB_URI`: Your MongoDB Atlas URI.
   * `JWT_SECRET`: A secure Base64 string (e.g., `bXlTdXBlclNlY3JldEtleUZvck1lZGlDb25uZWN0QXBwbGljYXRpb24yMDI0`).
   * `ALLOWED_ORIGINS`: The URL of your deployed frontend (you will update this in Step 4 once Netlify gives you a URL, or set it to `*` temporarily).
7. Click **Apply**. Render will compile and deploy your backend automatically.

---

## 💻 Step 3: Deploying the Frontend (Netlify or Vercel)

You can choose either Netlify or Vercel to host the static React frontend.

### Option A: Deploy to Netlify
Netlify uses the preconfigured [netlify.toml](file:///Users/aryamanagarwal/Desktop/vs_code_Aryaman/Projects/mediconnect/netlify.toml).
1. Log in to [Netlify](https://www.netlify.com/).
2. Click **Add new site** > **Import an existing project** and select your GitHub repository.
3. Netlify will automatically detect the settings:
   * **Base Directory**: `frontend`
   * **Build Command**: `npm run build`
   * **Publish Directory**: `dist`
4. Under Environment Variables, add:
   * `VITE_API_URL`: `https://YOUR-RENDER-BACKEND-URL.onrender.com/api`
5. Click **Deploy site**.

### Option B: Deploy to Vercel
Vercel uses the preconfigured [vercel.json](file:///Users/aryamanagarwal/Desktop/vs_code_Aryaman/Projects/mediconnect/frontend/vercel.json) to handle routing redirects.
1. Log in to [Vercel](https://vercel.com/).
2. Click **Add New** > **Project** and select your GitHub repository.
3. Configure the Project Settings:
   * **Root Directory**: `frontend`
   * **Build Command**: `npm run build`
   * **Output Directory**: `dist`
4. Expand **Environment Variables** and add:
   * Name: `VITE_API_URL`
   * Value: `https://YOUR-RENDER-BACKEND-URL.onrender.com/api`
5. Click **Deploy**.

---

## 🔗 Step 4: Finalizing the Link (CORS Configuration)

Once your Netlify frontend is deployed, copy its URL (e.g., `https://mediconnect.netlify.app`).
1. Go to your Render Dashboard.
2. Under your `mediconnect-backend` service, go to **Environment**.
3. Update the `ALLOWED_ORIGINS` variable:
   * Value: `https://your-site-name.netlify.app`
4. Render will automatically redeploy the backend with the new CORS settings.

---

## 🔍 Verification & Health Check

You can verify that the backend is up and running by visiting:
```text
https://YOUR-RENDER-BACKEND-URL.onrender.com/api/health
```
If working correctly, it returns:
```json
{
  "success": true,
  "message": "Health check successful",
  "data": {
    "status": "UP"
  }
}
```
