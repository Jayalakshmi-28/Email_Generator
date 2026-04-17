// ================= MODE SWITCHING =================

function showForm() {
    document.getElementById("formSection").classList.remove("hidden");
    document.getElementById("resumeSection").classList.add("hidden");
    document.getElementById("scheduleSection").classList.add("hidden");
    document.getElementById("result").textContent = "";
}

function showResume() {
    document.getElementById("formSection").classList.add("hidden");
    document.getElementById("resumeSection").classList.remove("hidden");
    document.getElementById("scheduleSection").classList.add("hidden");
    document.getElementById("result").textContent = "";
}

function showSchedule() {
    document.getElementById("formSection").classList.add("hidden");
    document.getElementById("resumeSection").classList.add("hidden");
    document.getElementById("scheduleSection").classList.remove("hidden");
}



// ================= NAVBAR + SLIDING INDICATOR + OVERLAY =================

const indicator = document.getElementById("navIndicator");
const overlay = document.getElementById("pageOverlay");

// Auto highlight on page load
window.addEventListener("DOMContentLoaded", () => {
    const activeLink = document.querySelector(".nav-link.active");
    if (activeLink) {
        moveIndicator(activeLink);
    }
});

function setActiveLink(clickedLink) {
    const links = document.querySelectorAll(".nav-link");
    links.forEach(link => link.classList.remove("active"));
    clickedLink.classList.add("active");
    moveIndicator(clickedLink);
}

function moveIndicator(link) {
    if (!indicator) return;
    indicator.style.width = link.offsetWidth + "px";
    indicator.style.left = link.offsetLeft + "px";
}

function showSection(sectionId) {

    if (overlay) overlay.classList.add("active");

    setTimeout(() => {

        const sections = document.querySelectorAll(".section-content");

        sections.forEach(section => {
            section.classList.add("hidden");
        });

        document.getElementById(sectionId).classList.remove("hidden");

        if (overlay) overlay.classList.remove("active");

    }, 200);
}

function showHome(link) {
    setActiveLink(link);
    showSection("homeSection");
}

function showHistory(link) {
    setActiveLink(link);
    showSection("historySection");
    loadHistory(); // 🔥 THIS LINE IS IMPORTANT
}
function showAbout(link) {
    setActiveLink(link);
    showSection("aboutSection");
}

function viewFullEmail(body) {

    const resultBox = document.getElementById("result");

    resultBox.textContent = body;

    showHome(document.querySelector(".nav-link"));
}

async function loadHistory() {

    try {

        const response = await fetch("http://localhost:8081/api/history");
        const emails = await response.json();

        console.log("Emails received:", emails);

        const container = document.getElementById("historyContainer");
        const emptyState = document.getElementById("emptyHistory");

        container.innerHTML = "";

        // ⭐ Show empty image if no emails
        if (emails.length === 0) {

            container.style.display = "none";
            emptyState.classList.remove("hidden");

            return;
        }

        // ⭐ Hide empty image if emails exist
        container.style.display = "block";
        emptyState.classList.add("hidden");

        emails.forEach(email => {

            const card = document.createElement("div");

            card.className =
            "bg-white border rounded-xl p-5 shadow hover:shadow-lg transition duration-300";

            card.innerHTML = `
            <div class="flex justify-between items-start">

                <div class="flex-1">

                    <h3 class="font-semibold text-lg text-indigo-600">
                        ${email.subject || "No Subject"}
                    </h3>

                    <p class="text-sm text-gray-500 mt-1">
                        To: ${email.recipientName || "N/A"}
                    </p>

                    <p class="text-gray-700 mt-2 text-sm">
                        ${email.body ? email.body.substring(0,120) : ""}...
                    </p>

                    <button class="view-btn text-indigo-600 text-sm mt-3 hover:underline">
                        View Full Email
                    </button>

                </div>

                <div class="text-right ml-4">

                    <span class="text-xs text-gray-400 block mb-3">
                        ${email.createdAt ? new Date(email.createdAt).toLocaleString() : ""}
                    </span>

                    <button class="delete-btn bg-red-500 text-white px-3 py-1 rounded-md text-xs hover:bg-red-600">
                        Delete
                    </button>

                </div>

            </div>
            `;

            // Delete button
            card.querySelector(".delete-btn").addEventListener("click", () => {

                if (confirm("Are you sure you want to delete this email?")) {
                    deleteEmail(email.id);
                }

            });

            // View full email
            card.querySelector(".view-btn").addEventListener("click", () => {
                viewFullEmail(email.body);
            });

            container.appendChild(card);
        });

    } 
    catch (error) {

        console.error("Error loading history:", error);

    }
}
// ⭐ ADD DELETE FUNCTION HERE
async function deleteEmail(id) {

    await fetch(`http://localhost:8081/api/email/${id}`, {
        method: "DELETE"
    });

    loadHistory();
}
async function generateFormEmail() {

    const data = {
        emailType: document.getElementById("formEmailType").value,
        tone: document.getElementById("formTone").value,
        recipientName: document.getElementById("formRecipientName").value,
        senderName: document.getElementById("formSenderName").value,
        subject: document.getElementById("formSubject").value,
        purpose: document.getElementById("formPurpose").value,
        additionalDetails: document.getElementById("formAdditionalDetails").value
    };

    try {
        const response = await fetch("http://localhost:8081/api/generate-form-email", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(data)
        });

        const result = await response.text();
        document.getElementById("result").textContent = result;

    } catch (error) {
        console.error("Error generating email:", error);
    }
}



// ================= RESUME EMAIL GENERATION =================

async function generateResumeEmail() {

    const fileInput = document.getElementById("resumeFile");

    if (fileInput.files.length === 0) {
        alert("Please upload a resume first.");
        return;
    }

    const file = fileInput.files[0];

    const formData = new FormData();

    formData.append("file", file);
    formData.append("emailType", document.getElementById("resumeEmailType").value);
    formData.append("tone", document.getElementById("resumeTone").value);
    formData.append("recipientName", document.getElementById("resumeRecipientName").value);
    formData.append("senderName", document.getElementById("resumeSenderName").value);
    formData.append("subject", document.getElementById("resumeSubject").value);
    formData.append("purpose", document.getElementById("resumePurpose").value);

    try {

        const response = await fetch("http://localhost:8081/api/generate-resume-email", {
            method: "POST",
            body: formData
        });

        const result = await response.text();

        document.getElementById("result").textContent = result;

    } catch (error) {
        console.error("Error generating resume email:", error);
    }
}
// ================= SCHEDULE EMAIL =================



async function scheduleEmail() {

    const toEmail = document.getElementById("scheduleTo").value;
    const subject = document.getElementById("scheduleSubject").value;
    const sendAt = document.getElementById("scheduleTime").value;

    const body = document.getElementById("result").textContent;

    if (!toEmail || !subject || !sendAt || !body) {
        alert("Please generate an email first and fill all fields.");
        return;
    }

    const data = {
        toEmail: toEmail,
        subject: subject,
        body: body,
        sendAt: sendAt
    };

    try {

        const response = await fetch("http://localhost:8081/api/schedule-email", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(data)
        });

        const result = await response.text();

        alert(result);

    } catch (error) {
        console.error("Error scheduling email:", error);
    }
}
function copyEmail() {

    const emailText = document.getElementById("result").textContent;

    if(!emailText){
        alert("No email to copy!");
        return;
    }

    navigator.clipboard.writeText(emailText);

    alert("Email copied to clipboard!");
}


function showContact(link) {

    setActiveLink(link);

    showSection("contactSection");

}

function sendMessage() {

let valid = true;

const name = document.getElementById("contactName");
const email = document.getElementById("contactEmail");
const subject = document.getElementById("contactSubject");
const message = document.getElementById("contactMessage");

const nameError = document.getElementById("nameError");
const emailError = document.getElementById("emailError");
const subjectError = document.getElementById("subjectError");
const messageError = document.getElementById("messageError");


// Reset errors
[nameError,emailError,subjectError,messageError].forEach(e => e.classList.add("hidden"));
[name,email,subject,message].forEach(i => i.classList.remove("border-red-500"));


// Name validation
if(name.value.trim() === ""){
nameError.classList.remove("hidden");
name.classList.add("border-red-500");
valid = false;
}

// Email validation
if(email.value.trim() === ""){
emailError.classList.remove("hidden");
email.classList.add("border-red-500");
valid = false;
}

// Subject validation
if(subject.value.trim() === ""){
subjectError.classList.remove("hidden");
subject.classList.add("border-red-500");
valid = false;
}

// Message validation
if(message.value.trim() === ""){
messageError.classList.remove("hidden");
message.classList.add("border-red-500");
valid = false;
}


if(valid){
alert("✅ Message sent successfully!");
}

}