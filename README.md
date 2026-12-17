# DocChase 📄✨

**Document Collection Portal for Accounting Firms** — Built during the TechTalks Internship.

DocChase streamlines document collection between accountants and clients by replacing endless email threads with secure, single-click Magic Links and a centralized review dashboard.

## 👥 Team
* **Rawan**-Team lead
* **Wisal**
* **Jana**

## 🚀 Key Features
* **Accountant Dashboard:** Real-time overview of total clients, active requests, pending uploads, and documents ready for review.
* **Magic Link Generation:** One-click **Copy Link** feature allowing clients to upload requested documents securely without creating an account.
* **Client Upload Portal:** Simple drag-and-drop/file selection interface for submitting required PDFs and documents.
* **Document Review Workflow:** Built-in PDF previewer with **Accept**, **Reject**, and **Request Resubmit** actions alongside reviewer notes.

## 🛠️ Tech Stack
* **Backend:** Java, Spring Boot
* **Frontend:** Thymeleaf, HTML5, CSS3, Vanilla JavaScript, Font Awesome
* **Database:** MySQL
* **Build Tool:** Maven Wrapper (`mvnw`)

## ⚙️ How to Run Locally
1. **Clone the repository:**
   `git clone https://github.com/rawan-khalil21/techtalks-docchase.git`
   `cd techtalks-docchase`
2. **Configure MySQL:**
   Update `src/main/resources/application.properties` with your local MySQL database credentials.
3. **Run the application:**
   `./mvnw spring-boot:run`
4. **Open in browser:**
   Navigate to `http://localhost:8081/dashboard`
