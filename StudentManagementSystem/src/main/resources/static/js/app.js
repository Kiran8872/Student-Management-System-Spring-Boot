document.addEventListener("DOMContentLoaded", function () {
    const sidebar = document.getElementById("appSidebar");
    const backdrop = document.getElementById("sidebarBackdrop");
    const toggleBtn = document.getElementById("sidebarToggleBtn");

    function closeSidebar() {
        if (sidebar) sidebar.classList.remove("open");
        if (backdrop) backdrop.classList.remove("show");
    }

    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener("click", function () {
            sidebar.classList.toggle("open");
            if (backdrop) backdrop.classList.toggle("show");
        });
    }

    if (backdrop) {
        backdrop.addEventListener("click", closeSidebar);
    }

    // Dynamic delete confirmation modal handler
    const deleteModalEl = document.getElementById("deleteStudentModal");
    if (deleteModalEl) {
        deleteModalEl.addEventListener("show.bs.modal", function (event) {
            const trigger = event.relatedTarget;
            if (!trigger) return;

            const studentId = trigger.getAttribute("data-student-id");
            const studentName = trigger.getAttribute("data-student-name");
            const studentReg = trigger.getAttribute("data-student-reg");

            const nameSpan = deleteModalEl.querySelector("#deleteStudentName");
            const regSpan = deleteModalEl.querySelector("#deleteStudentReg");
            const form = deleteModalEl.querySelector("#deleteStudentForm");

            if (nameSpan) nameSpan.textContent = studentName || "this student";
            if (regSpan) regSpan.textContent = studentReg || "";
            if (form && studentId) {
                form.setAttribute("action", "/students/delete/" + studentId);
            }
        });
    }

    // Password visibility toggle on login page
    const togglePasswordBtn = document.getElementById("togglePasswordBtn");
    const passwordInput = document.getElementById("password");
    if (togglePasswordBtn && passwordInput) {
        togglePasswordBtn.addEventListener("click", function () {
            const isHidden = passwordInput.getAttribute("type") === "password";
            passwordInput.setAttribute("type", isHidden ? "text" : "password");
            const icon = togglePasswordBtn.querySelector("i");
            if (icon) {
                icon.classList.toggle("fa-eye", !isHidden);
                icon.classList.toggle("fa-eye-slash", isHidden);
            }
        });
    }
});
