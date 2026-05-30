# 🚀 Smart Interview Scheduling and Evaluation System

A full-stack web application designed to streamline and automate the interview process after candidates are shortlisted. The platform enables HR teams to schedule interviews, assign interviewers, evaluate candidates, and make hiring decisions with the support of AI-assisted analysis and scoring.

---

## 📌 Project Overview

The **Smart Interview Scheduling and Evaluation System** is not a job portal. It is designed specifically for managing the interview lifecycle of shortlisted candidates.

The system provides role-based access for **Admin, HR, Interviewers, and Applicants**, ensuring smooth coordination throughout the recruitment process.

---

## 🎯 Key Objectives

* Automate interview scheduling
* Reduce manual coordination between HR and interviewers
* Centralize interview management
* Improve evaluation consistency
* Support decision-making using AI-assisted analysis
* Provide transparency and real-time updates

---

## 👥 User Roles

### 🧑‍💼 Admin

The Admin oversees the entire system and monitors platform activities.

#### Features

* View total candidates
* View scheduled interviews
* View completed interviews
* View active HRs and Interviewers
* Selection vs Rejection statistics
* Candidate status distribution
* Dashboard analytics
* Activity logs
* User feedback monitoring
* System notifications

---

### 👨‍💻 HR

HR is responsible for managing candidates and coordinating interviews.

#### Features

* Add shortlisted candidates
* Create candidate login credentials
* Assign interviewers based on job roles
* Schedule interviews
* Add meeting links
* Send interview notifications via email
* View interview evaluations
* View AI-generated scores
* Make final hiring decisions
* Publish candidate results

---

### 🎤 Interviewer

Interviewers conduct interviews and evaluate candidates.

#### Features

* View assigned interviews
* Access candidate information
* Join interview meetings
* Conduct interviews
* Submit evaluations

#### Evaluation Criteria

* Technical Skills
* Communication Skills
* Problem Solving Ability
* Comments and Feedback

---

### 👩‍🎓 Applicant

Applicants attend interviews and track their progress.

#### Features

* Login using provided credentials
* View interview schedule
* Join interview through meeting link
* Track interview status
* View final result

---

## 🔄 System Workflow

1. HR adds shortlisted candidate.
2. HR creates login credentials.
3. HR assigns an interviewer.
4. HR schedules interview date and time.
5. Meeting link is attached to the interview.
6. System sends email notification to candidate.
7. Candidate logs into the platform.
8. Candidate views interview details.
9. Candidate joins interview.
10. Interviewer conducts interview.
11. Interviewer submits evaluation.
12. AI generates additional analysis and score.
13. HR reviews evaluations and AI score.
14. HR makes final hiring decision.
15. Candidate views final result.

---

## 📧 Email Notification System

When an interview is scheduled, the system automatically sends an email containing:

* Username
* Password
* Interview Date
* Interview Time
* Meeting Link

---

## 🤖 AI-Assisted Evaluation

The platform integrates **Google Gemini API** to assist the evaluation process.

### AI Features

* Analyze candidate responses
* Generate AI score
* Generate evaluation summary
* Assist HR in decision-making

### Hybrid Evaluation Model

```text
Final Score = Interviewer Score + AI Score
```

This approach combines human judgment with AI insights.

---

## 🛠️ Technology Stack

### Frontend

* React.js
* Vite
* Tailwind CSS
* Framer Motion
* React Router DOM
* Axios
* React Hook Form
* React Toastify

### Backend

* Java
* Spring Boot
* Spring Security
* Spring Data JPA
* JWT Authentication

### Database

* PostgreSQL

### AI Integration

* Google Gemini API

### Development Tools

* VS Code
* Maven
* Postman / Thunder Client
* Git & GitHub

---

## 📊 Core Features

* Role-Based Authentication
* JWT Security
* Candidate Management
* Interview Scheduling
* Interviewer Assignment
* Email Notifications
* Meeting Link Integration
* AI Evaluation
* Activity Tracking
* Analytics Dashboard
* Feedback System
* Responsive UI

---

## 🏗️ Project Architecture

```text
Applicant / Interviewer / HR / Admin
                 │
                 ▼
          React Frontend
                 │
             REST APIs
                 │
                 ▼
        Spring Boot Backend
                 │
       ┌─────────┴─────────┐
       ▼                   ▼
 PostgreSQL DB      Gemini AI API
```

---

## 🚀 Future Enhancements

* Built-in video interview platform
* AI-based interview question generation
* Resume parsing and analysis
* Advanced reporting dashboard
* Interview recording and playback
* Real-time notifications

---

## 👨‍💻 Team Members

| Name          | Roll Number |
| ------------- | ----------- |
| B. Charan     | 23B81A05CF  |
| Md. Jahangeer | 23B81A05CQ  |
| G. Jahnavi    | 23B81A05CR  |

---

## 📜 License

This project is developed for academic and learning purposes as part of the Bachelor of Technology (Computer Science and Engineering) curriculum at **CVR College of Engineering**.

---

⭐ If you like this project, don't forget to star the repository!
