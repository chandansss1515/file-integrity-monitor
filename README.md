# 🛡️ File Integrity Monitor — Web Dashboard

A servlet-based File Integrity Monitoring dashboard built with **Java Spring Boot**.  
Deployed live on the web using **Render.com** (free tier).

---

## 🌐 What This Does

| Route | Description |
|-------|-------------|
| `/` | Dashboard with stats cards |
| `/scan` | Simulate a new file integrity scan |
| `/all` | View all logged records in a table |
| `/filter?status=MODIFIED` | Filter by status (MODIFIED / DELETED / CORRUPTED / UNAUTHORISED) |
| `/sort` | Sort all records by ID |
| `/clear` | Clear all records |
| `/count` | Plain-text record count |

---

## 🚀 How to Deploy on Render.com (Free)

### Step 1 — Push to GitHub
1. Create a new GitHub repository (e.g. `file-integrity-monitor`)
2. Upload all the files from this zip into it
3. Make sure `pom.xml` is at the **root** of the repository

### Step 2 — Sign up on Render.com
1. Go to [https://render.com](https://render.com)
2. Sign up / log in with your GitHub account

### Step 3 — Create a New Web Service
1. Click **"New +"** → **"Web Service"**
2. Connect your GitHub repo
3. Fill in the settings:

| Setting | Value |
|---------|-------|
| **Name** | `file-integrity-monitor` |
| **Environment** | `Java` |
| **Build Command** | `mvn clean package -DskipTests` |
| **Start Command** | `java -jar target/file-integrity-monitor-1.0.0.jar` |
| **Instance Type** | Free |

4. Click **"Create Web Service"**

### Step 4 — Wait for Deploy
- Render will build and deploy your app automatically (~2-3 minutes)
- You'll get a live URL like: `https://file-integrity-monitor.onrender.com`

---

## 🛠️ Running Locally

```bash
mvn clean package -DskipTests
java -jar target/file-integrity-monitor-1.0.0.jar
```
Then open: [http://localhost:8080](http://localhost:8080)

---

## 📁 Project Structure

```
FileIntegrityMonitor/
├── pom.xml                          ← Maven build file
├── README.md
└── src/main/java/com/fileintegrity/
    ├── FileIntegrityApplication.java  ← Spring Boot entry point
    ├── model/
    │   └── FileRecord.java            ← Data model (same logic as original)
    └── controller/
        └── FileServlet.java           ← Servlet logic (all routes)
```

---

*File Integrity Monitor — Java Servlet Web Dashboard*
